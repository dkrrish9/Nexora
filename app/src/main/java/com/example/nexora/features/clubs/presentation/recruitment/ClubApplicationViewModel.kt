package com.example.nexora.features.clubs.presentation.recruitment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.features.clubs.domain.model.ClubApplication
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClubApplicationViewModel @Inject constructor(
    private val repository: ClubsRepository,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val clubId: String = savedStateHandle.get<String>("clubId") ?: ""

    fun submitApplication(
        phone: String,
        whyJoin: String,
        previousExperience: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val user = authRepository.getCurrentUser()
            if (user != null) {
                // In a real app, you'd get the full user profile for branch/year/rollNumber
                repository.submitApplication(
                    ClubApplication(
                        id = "",
                        clubId = clubId,
                        applicantId = user.uid,
                        applicantName = user.displayName ?: "Unknown",
                        rollNumber = "Unknown", // Replace with real value from user profile
                        branch = "Unknown",
                        year = "Unknown",
                        phone = phone,
                        whyJoin = whyJoin,
                        previousExperience = previousExperience,
                        timestamp = System.currentTimeMillis()
                    )
                ).onSuccess {
                    onSuccess()
                }
            }
        }
    }
}
