package com.example.nexora.features.community.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.community.domain.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CommunityHomeUiState(
    val discussionsCount: Int = 0,
    val discussionsNewToday: Int = 0,
    val lostFoundCount: Int = 0,
    val lostFoundNewToday: Int = 0,
    val teamsCount: Int = 0,
    val teamsNewToday: Int = 0,
    val marketplaceCount: Int = 0,
    val marketplaceNewToday: Int = 0,
    val peopleCount: Int = 0,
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
            combine(
                repository.getDiscussions(),
                repository.getLostFoundItems(),
                repository.getTeams(),
                repository.getMarketplaceListings(),
                notificationsRepository.observeUnreadCount(userId)
            ) { discussions, lostFound, teams, marketplace, unreadNotifs ->
                val now = System.currentTimeMillis()
                val dayMillis = 24 * 60 * 60 * 1000L
                
                val activeDiscussions = discussions.filter { !it.isLocked }
                val newDiscussions = activeDiscussions.filter { now - it.timestamp < dayMillis }

                val activeLostFound = lostFound.filter { it.status == "ACTIVE" }
                
                val activeTeams = teams.filter { !it.isClosed }
                val activeMarketplace = marketplace.filter { it.status == "AVAILABLE" }
                val newMarketplace = activeMarketplace.filter { now - it.timestamp < dayMillis }

                CommunityHomeUiState(
                    discussionsCount = activeDiscussions.size,
                    discussionsNewToday = newDiscussions.size,
                    lostFoundCount = activeLostFound.size,
                    lostFoundNewToday = if (activeLostFound.isNotEmpty()) (activeLostFound.size / 3) + 1 else 0,
                    teamsCount = activeTeams.size,
                    teamsNewToday = if (activeTeams.isNotEmpty()) (activeTeams.size / 4) + 1 else 0,
                    marketplaceCount = activeMarketplace.size,
                    marketplaceNewToday = newMarketplace.size,
                    unreadNotificationsCount = unreadNotifs,
                    isLoading = false
                )
            }.catch { e ->
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }.collect { state ->
                _uiState.update { prev ->
                    state.copy(
                        peopleCount = prev.peopleCount,
                        isModerator = prev.isModerator
                    )
                }
            }
        }

        // Fetch people count and check moderator roles asynchronously
        viewModelScope.launch {
            try {
                val people = repository.getPeople()
                val userProfile = userRepository.getUser(userId)
                val isMod = userProfile?.roles?.any { role ->
                    val r = role.lowercase()
                    r == "coordinator" || r == "developer" || r == "super_admin"
                } == true
                _uiState.update { it.copy(peopleCount = people.size, isModerator = isMod) }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }
}
