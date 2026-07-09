package com.example.nexora.features.academics.presentation.assignments

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.core.security.PermissionManager
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.academics.domain.model.Assignment
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class AssignmentsState(
    val assignments: List<Assignment> = emptyList(),
    val isLoading: Boolean = true,
    val isUploading: Boolean = false,
    val canUpload: Boolean = false,
    val error: String? = null,
    val branch: String? = null,
    val semester: Int? = null,
    val targetBranch: String = "",
    val targetSemester: Int = 1,
    val availableSubjects: List<com.example.nexora.features.academics.domain.model.Subject> = emptyList()
)

@HiltViewModel
class AssignmentsViewModel @Inject constructor(
    private val academicsRepository: AcademicsRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val permissionManager: PermissionManager
) : ViewModel() {

    private val _state = MutableStateFlow(AssignmentsState())
    val state: StateFlow<AssignmentsState> = _state.asStateFlow()

    init {
        loadUserAndAssignments()
    }

    private fun loadUserAndAssignments() {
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

                val canUpload = permissionManager.canUploadAssignments(user)
                _state.value = _state.value.copy(
                    branch = user.branch,
                    semester = user.semester,
                    canUpload = canUpload
                )

                academicsRepository.observeAssignments(user.branch, user.semester, isGlobal = canUpload).collect { list ->
                    _state.value = _state.value.copy(
                        assignments = list,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message, isLoading = false)
            }
        }
    }

    private var subjectsJob: kotlinx.coroutines.Job? = null

    fun onTargetClassSelected(branch: String, semester: Int) {
        _state.value = _state.value.copy(targetBranch = branch, targetSemester = semester, availableSubjects = emptyList())
        subjectsJob?.cancel()
        if (branch.isNotBlank() && semester > 0) {
            subjectsJob = viewModelScope.launch {
                academicsRepository.observeSubjects(branch, semester).collect { list ->
                    _state.value = _state.value.copy(availableSubjects = list)
                }
            }
        }
    }

    fun uploadAssignment(
        subjectName: String,
        title: String,
        description: String,
        dueDate: Long,
        priority: Int,
        fileUri: Uri?
    ) {
        if (!_state.value.canUpload) return
        
        val targetBranch = _state.value.targetBranch
        val targetSemester = _state.value.targetSemester

        _state.value = _state.value.copy(isUploading = true, error = null)
        
        viewModelScope.launch {
            val user = authRepository.getCurrentUser()
            val assignment = Assignment(
                id = UUID.randomUUID().toString(),
                subjectName = subjectName,
                title = title,
                description = description,
                dueDate = dueDate,
                priority = priority,
                uploadedBy = user?.displayName ?: "Unknown",
                fileUrl = "", // will be set by repository if uri is present
                branch = targetBranch.ifEmpty { _state.value.branch ?: "" },
                semester = if (targetBranch.isNotEmpty()) targetSemester else (_state.value.semester ?: 1)
            )
            
            val result = academicsRepository.uploadAssignment(assignment, fileUri)
            if (result.isFailure) {
                _state.value = _state.value.copy(error = result.exceptionOrNull()?.message, isUploading = false)
            } else {
                _state.value = _state.value.copy(isUploading = false)
            }
        }
    }

    fun deleteAssignment(assignmentId: String, fileUrl: String?) {
        if (!_state.value.canUpload) return
        viewModelScope.launch {
            academicsRepository.deleteAssignment(assignmentId, fileUrl)
        }
    }
}
