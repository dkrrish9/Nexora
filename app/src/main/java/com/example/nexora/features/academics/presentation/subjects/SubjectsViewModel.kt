package com.example.nexora.features.academics.presentation.subjects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.core.security.PermissionManager
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.academics.domain.model.Subject
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import com.example.nexora.features.document.domain.model.Document
import com.example.nexora.features.document.domain.model.DocumentType
import com.example.nexora.features.document.domain.model.DocumentVisibility
import com.example.nexora.features.document.domain.repository.DocumentRepository
import com.example.nexora.features.resources.data.remote.CloudinaryUploadService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class SubjectsState(
    val subjects: List<Subject> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val userRole: String = "Student",
    val selectedBranch: String = "",
    val selectedSemester: Int = 1,
    val syllabusPdfs: Map<String, Document> = emptyMap()
)

@HiltViewModel
class SubjectsViewModel @Inject constructor(
    private val academicsRepository: AcademicsRepository,
    private val documentRepository: DocumentRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val permissionManager: PermissionManager,
    private val cloudinaryUploadService: CloudinaryUploadService,
    private val widgetUpdater: com.example.nexora.core.widget.glance.WidgetUpdater
) : ViewModel() {

    private val _state = MutableStateFlow(SubjectsState())
    val state: StateFlow<SubjectsState> = _state.asStateFlow()

    init {
        loadSubjects()
    }

    private var subjectsJob: kotlinx.coroutines.Job? = null
    private var docsJob: kotlinx.coroutines.Job? = null

    fun setTargetClass(branch: String, semester: Int) {
        _state.value = _state.value.copy(selectedBranch = branch, selectedSemester = semester, isLoading = true, syllabusPdfs = emptyMap())
        observeData(branch, semester)
    }
    
    private fun observeData(branch: String, semester: Int) {
        subjectsJob?.cancel()
        docsJob?.cancel()
        
        subjectsJob = viewModelScope.launch {
            academicsRepository.observeSubjects(branch, semester).collect { list ->
                _state.value = _state.value.copy(
                    subjects = list,
                    isLoading = false
                )
            }
        }
        
        docsJob = viewModelScope.launch {
            documentRepository.observeDocuments(DocumentType.SYLLABUS, branch, semester).collect { docs ->
                val map = docs.associateBy { it.subjectId }
                _state.value = _state.value.copy(syllabusPdfs = map)
            }
        }
    }

    private fun loadSubjects() {
        viewModelScope.launch {
            try {
                val firebaseUser = authRepository.getCurrentUser()
                if (firebaseUser == null) {
                    _state.value = _state.value.copy(error = "User not logged in", isLoading = false)
                    return@launch
                }
                
                val user = userRepository.getUser(firebaseUser.uid)
                if (user == null || user.branch.isEmpty() || user.semester == 0) {
                    _state.value = _state.value.copy(error = "User class details not found", isLoading = false)
                    return@launch
                }
                
                val userRole = if (permissionManager.isDeveloper(user)) "developer" else if (permissionManager.isCR(user)) "cr" else "Student"

                _state.value = _state.value.copy(
                    userRole = userRole,
                    selectedBranch = user.branch,
                    selectedSemester = user.semester
                )

                if (userRole == "cr") {
                    setTargetClass(user.branch, user.semester)
                } else if (userRole == "developer") {
                    // Start with their own branch but they can change it
                    observeData(user.branch, user.semester)
                } else {
                    observeData(user.branch, user.semester)
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message, isLoading = false)
            }
        }
    }

    
    fun deleteSubject(subjectId: String) {
        val role = _state.value.userRole
        if (role != "cr" && role != "developer") return
        viewModelScope.launch {
            try {
                // Delete associated syllabus pdf if exists
                val doc = _state.value.syllabusPdfs[subjectId]
                if (doc != null) {
                    if (doc.externalUrl.contains("cloudinary.com")) {
                        val publicId = doc.externalUrl.substringAfterLast("/").substringBeforeLast(".")
                        cloudinaryUploadService.deleteFile(publicId, false)
                    }
                    documentRepository.deleteDocument(doc.id)
                }
                val result = academicsRepository.deleteSubject(subjectId)
                if (result.isSuccess) {
                    widgetUpdater.refreshClassesWidgets()
                    widgetUpdater.refreshAttendanceWidgets()
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }

    fun updateSubject(subject: Subject) {
        if (_state.value.userRole != "developer" && _state.value.userRole != "cr") return
        viewModelScope.launch {
            val result = academicsRepository.updateSubject(subject)
            if (result.isSuccess) {
                widgetUpdater.refreshClassesWidgets()
                widgetUpdater.refreshAttendanceWidgets()
            }
        }
    }

    fun addSubject(subject: Subject) {
        viewModelScope.launch {
            val result = academicsRepository.addSubject(subject)
            if (result.isSuccess) {
                widgetUpdater.refreshClassesWidgets()
                widgetUpdater.refreshAttendanceWidgets()
            }
        }
    }
    
    fun uploadSyllabusPdfFile(subjectId: String, title: String, uri: android.net.Uri) {
        val role = _state.value.userRole
        if (role != "cr" && role != "developer") return
        
        val targetBranch = _state.value.selectedBranch.ifEmpty { return }
        val targetSemester = _state.value.selectedSemester
        
        _state.value = _state.value.copy(isLoading = true)
        viewModelScope.launch {
            try {
                val existingDoc = _state.value.syllabusPdfs[subjectId]
                if (existingDoc != null && existingDoc.externalUrl.contains("cloudinary.com")) {
                    val publicId = existingDoc.externalUrl.substringAfterLast("/").substringBeforeLast(".")
                    cloudinaryUploadService.deleteFile(publicId, false)
                    documentRepository.deleteDocument(existingDoc.id)
                }
                
                val result = cloudinaryUploadService.uploadFile(uri)
                if (result.isSuccess) {
                    val uploadResult = result.getOrNull()
                    val firebaseUser = authRepository.getCurrentUser() ?: return@launch
                    val userProfile = userRepository.getUser(firebaseUser.uid)
                    
                    val doc = Document(
                        id = UUID.randomUUID().toString(),
                        title = title,
                        documentType = DocumentType.SYLLABUS,
                        visibility = DocumentVisibility.SUBJECT_ONLY,
                        externalUrl = uploadResult?.secureUrl ?: "",
                        branch = targetBranch,
                        semester = targetSemester,
                        subjectId = subjectId,
                        uploadedByUid = firebaseUser.uid,
                        uploadedByName = userProfile?.name ?: "Unknown",
                        uploadedAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                    documentRepository.saveDocument(doc)
                } else {
                    _state.value = _state.value.copy(error = "Upload failed: ${result.exceptionOrNull()?.message}")
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }
    
    fun deleteSyllabusPdf(documentId: String) {
        val role = _state.value.userRole
        if (role != "cr" && role != "developer") return
        viewModelScope.launch {
            documentRepository.deleteDocument(documentId)
        }
    }
}
