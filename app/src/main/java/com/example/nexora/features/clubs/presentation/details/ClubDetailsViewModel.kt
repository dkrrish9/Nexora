package com.example.nexora.features.clubs.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.core.security.PermissionManager
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.features.clubs.domain.model.Club
import com.example.nexora.features.clubs.domain.model.ClubAnnouncement
import com.example.nexora.features.clubs.domain.model.ClubGalleryMedia
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClubDetailsViewModel @Inject constructor(
    private val repository: ClubsRepository,
    private val authRepository: AuthRepository,
    val permissionManager: PermissionManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val clubId: String = savedStateHandle.get<String>("clubId") ?: ""

    private val _club = MutableStateFlow<Club?>(null)
    val club: StateFlow<Club?> = _club

    private val _isJoined = MutableStateFlow(false)
    val isJoined: StateFlow<Boolean> = _isJoined
    
    val announcements = repository.observeAnnouncementsForClub(clubId)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        
    val gallery = repository.observeGalleryForClub(clubId)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val currentUser = authRepository.getCurrentUser()

    init {
        loadClub()
        observeMembership()
    }

    private fun loadClub() {
        viewModelScope.launch {
            repository.getClubById(clubId).onSuccess {
                _club.value = it
            }
        }
    }

    private fun observeMembership() {
        viewModelScope.launch {
            repository.observeJoinedClubIds().collect { joinedIds ->
                _isJoined.value = joinedIds.contains(clubId)
            }
        }
    }

    fun toggleJoinStatus() {
        viewModelScope.launch {
            if (_isJoined.value) {
                repository.leaveClub(clubId)
            } else {
                repository.joinClub(clubId)
            }
        }
    }
}
