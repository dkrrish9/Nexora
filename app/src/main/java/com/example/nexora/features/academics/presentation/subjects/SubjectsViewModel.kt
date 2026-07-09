package com.example.nexora.features.academics.presentation.subjects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.academics.domain.model.Subject
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SubjectsState(
    val subjects: List<Subject> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val userRole: String = "student",
    val selectedBranch: String = "",
    val selectedSemester: Int = 1
)

@HiltViewModel
class SubjectsViewModel @Inject constructor(
    private val academicsRepository: AcademicsRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SubjectsState())
    val state: StateFlow<SubjectsState> = _state.asStateFlow()

    init {
        loadSubjects()
    }

    fun setTargetClass(branch: String, semester: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(selectedBranch = branch, selectedSemester = semester, isLoading = true)
            academicsRepository.observeSubjects(branch, semester).collect { list ->
                _state.value = _state.value.copy(
                    subjects = list,
                    isLoading = false
                )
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
                
                val userRole = user.roles.firstOrNull { it.lowercase() in listOf("developer", "faculty", "cr") }?.lowercase() ?: "student"

                _state.value = _state.value.copy(
                    userRole = userRole,
                    selectedBranch = user.branch,
                    selectedSemester = user.semester
                )

                academicsRepository.observeSubjects(user.branch, user.semester).collect { list ->
                    _state.value = _state.value.copy(
                        subjects = list,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message, isLoading = false)
            }
        }
    }

    fun addSubject(subject: Subject) {
        viewModelScope.launch {
            academicsRepository.addSubject(subject)
        }
    }
}
