package com.example.nexora.features.mess.presentation.committee.announcements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.mess.domain.model.Announcement
import com.example.nexora.features.mess.domain.repository.MessRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ManageAnnouncementsUiState(
    val announcements: List<Announcement> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class ManageAnnouncementsViewModel @Inject constructor(
    private val repository: MessRepository,
    private val widgetUpdater: com.example.nexora.core.widget.glance.WidgetUpdater
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageAnnouncementsUiState())
    val uiState: StateFlow<ManageAnnouncementsUiState> = _uiState.asStateFlow()

    init {
        observeAnnouncements()
    }

    private fun observeAnnouncements() {
        viewModelScope.launch {
            try {
                repository.observeAnnouncements().collect { items ->
                    _uiState.update { 
                        it.copy(
                            announcements = items.sortedByDescending { it.date },
                            isLoading = false 
                        ) 
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
        }
    }

    fun postAnnouncement(title: String, description: String, expiresAt: Long? = null, postedBy: String = "Committee") {
        if (title.isBlank() || description.isBlank()) return
        
        viewModelScope.launch {
            val announcement = Announcement(
                announcementId = UUID.randomUUID().toString(),
                title = title.trim(),
                description = description.trim(),
                date = System.currentTimeMillis(),
                postedBy = postedBy,
                expiresAt = expiresAt
            )
            repository.postAnnouncement(announcement)
            widgetUpdater.refreshMessWidgets()
        }
    }

    fun deleteAnnouncement(announcementId: String) {
        viewModelScope.launch {
            repository.deleteAnnouncement(announcementId)
            widgetUpdater.refreshMessWidgets()
        }
    }
}
