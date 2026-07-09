package com.example.nexora.features.academics.presentation.examschedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.document.domain.model.Document
import com.example.nexora.features.document.domain.model.DocumentType
import com.example.nexora.features.document.domain.model.DocumentVisibility
import com.example.nexora.features.document.domain.repository.DocumentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ExamScheduleState(
    val examSchedules: List<Document> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val userRole: String = "student",
    val selectedBranch: String = "",
    val selectedSemester: Int = 1
)

@HiltViewModel
class ExamScheduleViewModel @Inject constructor(
    private val documentRepository: DocumentRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ExamScheduleState())
    val state: StateFlow<ExamScheduleState> = _state.asStateFlow()

    private var docsJob: kotlinx.coroutines.Job? = null

    init {
        loadUserAndData()
    }

    private fun loadUserAndData() {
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
                
                val userRole = user.roles.firstOrNull { it.lowercase() in listOf("developer", "cr", "faculty") }?.lowercase() ?: "student"

                _state.value = _state.value.copy(
                    userRole = userRole,
                    selectedBranch = user.branch,
                    selectedSemester = user.semester
                )

                observeData(user.branch, user.semester)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message, isLoading = false)
            }
        }
    }

    fun setTargetClass(branch: String, semester: Int) {
        _state.value = _state.value.copy(selectedBranch = branch, selectedSemester = semester, isLoading = true, examSchedules = emptyList())
        observeData(branch, semester)
    }

    private fun observeData(branch: String, semester: Int) {
        docsJob?.cancel()
        docsJob = viewModelScope.launch {
            documentRepository.observeDocuments(DocumentType.EXAM_SCHEDULE, branch, semester).collect { docs ->
                _state.value = _state.value.copy(examSchedules = docs, isLoading = false)
            }
        }
    }
    
    fun uploadExamSchedulePdf(title: String, url: String) {
        val role = _state.value.userRole
        if (role != "cr" && role != "developer") return
        
        val targetBranch = _state.value.selectedBranch.ifEmpty { return }
        val targetSemester = _state.value.selectedSemester
        
        viewModelScope.launch {
            val firebaseUser = authRepository.getCurrentUser() ?: return@launch
            val userProfile = userRepository.getUser(firebaseUser.uid)
            
            val doc = Document(
                id = UUID.randomUUID().toString(),
                title = title,
                documentType = DocumentType.EXAM_SCHEDULE,
                visibility = DocumentVisibility.SEMESTER_ONLY,
                externalUrl = url,
                branch = targetBranch,
                semester = targetSemester,
                uploadedByUid = firebaseUser.uid,
                uploadedByName = userProfile?.name ?: "Unknown",
                uploadedAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            documentRepository.saveDocument(doc)
        }
    }
    
    fun deleteExamSchedulePdf(documentId: String) {
        val role = _state.value.userRole
        if (role != "cr" && role != "developer") return
        viewModelScope.launch {
            documentRepository.deleteDocument(documentId)
        }
    }
}
