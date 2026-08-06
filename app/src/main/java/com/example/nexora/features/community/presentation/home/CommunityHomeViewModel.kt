package com.example.nexora.features.community.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.community.domain.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CommunityHomeUiState(
    val unreadNotificationsCount: Int = 0,
    val isModerator: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class CommunityHomeViewModel @Inject constructor(
    private val repository: CommunityRepository,
    private val notificationsRepository: com.example.nexora.features.notifications.domain.repository.NotificationsRepository,
    private val userRepository: com.example.nexora.data.repository.UserRepository,
    private val auth: com.google.firebase.auth.FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(CommunityHomeUiState())
    val uiState: StateFlow<CommunityHomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        val userId = auth.currentUser?.uid ?: ""
        
        viewModelScope.launch {
            notificationsRepository.observeUnreadCount(userId)
                .catch { e ->
                    _uiState.update { it.copy(error = e.message, isLoading = false) }
                }
                .collect { unreadNotifs ->
                    _uiState.update { prev ->
                        prev.copy(
                            unreadNotificationsCount = unreadNotifs,
                            isLoading = false
                        )
                    }
                }
        }

        // Fetch people count and check moderator roles asynchronously
        viewModelScope.launch {
            try {
                val userProfile = userRepository.getUser(userId)
                val isMod = userProfile?.roles?.any { role ->
                    val r = role.lowercase()
                    r == "coordinator" || r == "developer" || r == "super_admin"
                } == true
                _uiState.update { it.copy(isModerator = isMod) }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }
}
