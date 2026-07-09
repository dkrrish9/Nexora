package com.example.nexora.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.data.model.User
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.domain.usecase.SaveUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingFormState(
    // Step 1 — Personal
    val name: String = "",
    val rollNumber: String = "",
    // Step 2 — Academic
    val branch: String = "",
    val year: String = "",
    val semester: String = "",
    // Step 3 — Hostel
    val isDayScholar: Boolean = false,
    val hostelName: String = "",
    // Step 4 — Clubs
    val selectedClubIds: Set<String> = emptySet(),
    // Step 5 — Roles
    val pendingRoleRequests: Set<String> = emptySet()
) {
    /** Auto-generates batchId from year + branch */
    fun generateBatchId(): String {
        val graduationYear = when (year) {
            "1" -> "2030"
            "2" -> "2029"
            "3" -> "2028"
            "4" -> "2027"
            "5" -> "2026"
            else -> "????"
        }
        val branchCode = when (branch.uppercase()) {
            "INFORMATION TECHNOLOGY", "IT" -> "IT"
            "CSAI" -> "CI"
            "CSB" -> "CB"
            "COMPUTER SCIENCE", "CSE", "CS" -> "CS"
            "ELECTRONICS", "ECE" -> "EC"
            "MECHANICAL", "ME" -> "ME"
            "CIVIL", "CE" -> "CE"
            "ELECTRICAL", "EE" -> "EE"
            else -> branch.take(2).uppercase()
        }
        return "$graduationYear-$branchCode"
    }

    val hostelStatus: String
        get() = if (isDayScholar) "Day Scholar" else hostelName.ifBlank { "Hostel" }
}

sealed class OnboardingUiState {
    data object Idle : OnboardingUiState()
    data object Loading : OnboardingUiState()
    data object Saved : OnboardingUiState()
    data class Error(val message: String) : OnboardingUiState()
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val saveUserUseCase: SaveUserUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _form = MutableStateFlow(OnboardingFormState())
    val form: StateFlow<OnboardingFormState> = _form.asStateFlow()

    private val _uiState = MutableStateFlow<OnboardingUiState>(OnboardingUiState.Idle)
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    private val _currentStep = MutableStateFlow(1)
    val currentStep: StateFlow<Int> = _currentStep.asStateFlow()

    val totalSteps = 5

    // ---- Form update functions ----

    fun updateName(value: String) = _form.update { it.copy(name = value) }
    fun updateRollNumber(value: String) = _form.update { it.copy(rollNumber = value) }
    fun updateBranch(value: String) = _form.update { it.copy(branch = value) }
    fun updateYear(value: String) = _form.update { it.copy(year = value) }
    fun updateSemester(value: String) = _form.update { it.copy(semester = value) }
    fun updateIsDayScholar(value: Boolean) = _form.update { it.copy(isDayScholar = value) }
    fun updateHostelName(value: String) = _form.update { it.copy(hostelName = value) }

    fun toggleClub(clubId: String) {
        _form.update { state ->
            val updated = state.selectedClubIds.toMutableSet()
            if (clubId in updated) updated.remove(clubId) else updated.add(clubId)
            state.copy(selectedClubIds = updated)
        }
    }

    fun toggleRole(role: String) {
        _form.update { state ->
            val updated = state.pendingRoleRequests.toMutableSet()
            if (role in updated) updated.remove(role) else updated.add(role)
            state.copy(pendingRoleRequests = updated)
        }
    }

    // ---- Navigation ----

    fun nextStep() {
        if (_currentStep.value < totalSteps) _currentStep.value++
    }

    fun previousStep() {
        if (_currentStep.value > 1) _currentStep.value--
    }

    // ---- Submit ----

    fun submitOnboarding() {
        val uid = authRepository.getCurrentUser()?.uid ?: run {
            _uiState.value = OnboardingUiState.Error("Not logged in")
            return
        }
        val email = authRepository.getCurrentUser()?.email ?: ""
        val state = _form.value

        val user = User(
            uid = uid,
            name = state.name.trim(),
            email = email,
            rollNumber = state.rollNumber.trim(),
            branch = state.branch,
            year = state.year,
            semester = state.semester.toIntOrNull() ?: 1,
            hostelStatus = state.hostelStatus,
            batchId = state.generateBatchId(),
            joinedClubIds = state.selectedClubIds.toList(),
            pendingRoleRequests = state.pendingRoleRequests.toList(),
            roles = listOf("student")
        )

        viewModelScope.launch {
            _uiState.value = OnboardingUiState.Loading
            val result = saveUserUseCase(user)
            _uiState.value = if (result.isSuccess) {
                OnboardingUiState.Saved
            } else {
                OnboardingUiState.Error(result.exceptionOrNull()?.message ?: "Failed to save profile")
            }
        }
    }

    fun resetState() {
        _uiState.value = OnboardingUiState.Idle
    }
}
