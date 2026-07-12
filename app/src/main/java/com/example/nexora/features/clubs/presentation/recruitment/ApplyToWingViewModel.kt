package com.example.nexora.features.clubs.presentation.recruitment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.features.clubs.domain.model.ApplicationStatus
import com.example.nexora.features.clubs.domain.model.OrgApplication
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ApplyUiState(
    val isLoading: Boolean = false,
    val success: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ApplyToWingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val clubsRepository: ClubsRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    val orgId: String = savedStateHandle["orgId"] ?: ""
    val childOrgId: String? = savedStateHandle["childOrgId"]

    private val _answers = MutableStateFlow<Map<String, String>>(emptyMap())
    val answers: StateFlow<Map<String, String>> = _answers.asStateFlow()

    private val _uiState = MutableStateFlow(ApplyUiState())
    val uiState: StateFlow<ApplyUiState> = _uiState.asStateFlow()

    fun updateAnswer(key: String, value: String) {
        _answers.update { current ->
            val updated = current.toMutableMap()
            updated[key] = value
            updated
        }
    }

    fun submitApplication() {
        val uid = authRepository.getCurrentUser()?.uid
        if (uid == null) {
            _uiState.value = ApplyUiState(error = "You must be logged in to apply.")
            return
        }

        viewModelScope.launch {
            _uiState.value = ApplyUiState(isLoading = true)

            val application = OrgApplication(
                applicationId = UUID.randomUUID().toString(),
                userId = uid,
                organizationId = orgId,
                childOrganizationId = childOrgId,
                answers = _answers.value,
                status = ApplicationStatus.PENDING,
                appliedAt = System.currentTimeMillis(),
                reviewedBy = null,
                reviewedAt = null
            )

            val result = clubsRepository.applyToOrganization(application)
            if (result.isSuccess) {
                _uiState.value = ApplyUiState(success = true)
            } else {
                _uiState.value = ApplyUiState(error = result.exceptionOrNull()?.message ?: "Failed to submit application.")
            }
        }
    }
}
