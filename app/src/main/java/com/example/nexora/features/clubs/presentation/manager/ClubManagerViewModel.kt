package com.example.nexora.features.clubs.presentation.manager

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.clubs.domain.model.Club
import com.example.nexora.features.clubs.domain.model.ClubAnnouncement
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClubManagerViewModel @Inject constructor(
    private val repository: ClubsRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val clubId: String = savedStateHandle.get<String>("clubId") ?: ""

    private val _club = MutableStateFlow<Club?>(null)
    val club: StateFlow<Club?> = _club

    val announcements = repository.observeAnnouncementsForClub(clubId)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val applications = repository.observeApplicationsForClub(clubId)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        loadClub()
    }

    private fun loadClub() {
        viewModelScope.launch {
            repository.getClubById(clubId).onSuccess {
                _club.value = it
            }
        }
    }

    fun postAnnouncement(title: String, content: String) {
        viewModelScope.launch {
            repository.postAnnouncement(
                ClubAnnouncement(
                    id = "",
                    clubId = clubId,
                    title = title,
                    content = content,
                    timestamp = System.currentTimeMillis(),
                    authorId = "",
                    authorName = "Manager"
                )
            )
        }
    }
}
