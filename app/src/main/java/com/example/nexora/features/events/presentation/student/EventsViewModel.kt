package com.example.nexora.features.events.presentation.student

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.events.domain.model.Event
import com.example.nexora.features.events.domain.model.EventCategory
import com.example.nexora.domain.usecase.GetLoggedInUserUseCase
import com.example.nexora.features.events.domain.usecase.ObserveEventsUseCase
import com.example.nexora.features.events.domain.usecase.ObserveSavedEventIdsUseCase
import com.example.nexora.features.events.domain.usecase.ToggleSavedEventUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EventsUiState(
    val isLoading: Boolean = true,
    val allEvents: List<Event> = emptyList(),
    val savedEventIds: Set<String> = emptySet(),
    val selectedCategory: EventCategory? = null,
    val searchQuery: String = "",
    val isOrganizer: Boolean = false,
    val showSavedOnly: Boolean = false
)

@HiltViewModel
class EventsViewModel @Inject constructor(
    private val observeEventsUseCase: ObserveEventsUseCase,
    private val observeSavedEventIdsUseCase: ObserveSavedEventIdsUseCase,
    private val toggleSavedEventUseCase: ToggleSavedEventUseCase,
    private val getLoggedInUserUseCase: GetLoggedInUserUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventsUiState())
    val uiState: StateFlow<EventsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                observeEventsUseCase(),
                observeSavedEventIdsUseCase()
            ) { events, savedIds ->
                val user = getLoggedInUserUseCase()
                val isOrg = user?.roles?.any { 
                    it.equals("ClubManager", ignoreCase = true) || 
                    it.equals("PlacementCell", ignoreCase = true) || 
                    it.equals("SuperAdmin", ignoreCase = true) || 
                    it.equals("super_admin", ignoreCase = true) ||
                    it.equals("Developer", ignoreCase = true) ||
                    it.equals("event_manager", ignoreCase = true) ||
                    it.equals("senior_event_manager", ignoreCase = true) ||
                    it.equals("Event Manager", ignoreCase = true) ||
                    it.equals("Senior Event Manager", ignoreCase = true)
                } == true
                _uiState.update { 
                    it.copy(
                        allEvents = events, 
                        savedEventIds = savedIds.toSet(),
                        isLoading = false,
                        isOrganizer = isOrg
                    ) 
                }
            }.collect()
        }
    }

    fun onCategorySelected(category: EventCategory?) {
        _uiState.update { it.copy(selectedCategory = category, showSavedOnly = false) }
    }

    fun toggleSavedFilter() {
        _uiState.update { it.copy(showSavedOnly = !it.showSavedOnly, selectedCategory = null) }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleSavedEvent(eventId: String) {
        viewModelScope.launch {
            toggleSavedEventUseCase(eventId)
        }
    }
}
