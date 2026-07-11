package com.example.nexora.features.events.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.domain.usecase.GetLoggedInUserUseCase
import com.example.nexora.features.events.domain.model.Event
import com.example.nexora.features.events.domain.usecase.DeleteEventUseCase
import com.example.nexora.features.events.domain.usecase.ObserveEventsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OrganizerDashboardUiState(
    val isLoading: Boolean = true,
    val myEvents: List<Event> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class OrganizerDashboardViewModel @Inject constructor(
    private val observeEventsUseCase: ObserveEventsUseCase,
    private val deleteEventUseCase: DeleteEventUseCase,
    private val getLoggedInUserUseCase: GetLoggedInUserUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrganizerDashboardUiState())
    val uiState: StateFlow<OrganizerDashboardUiState> = _uiState.asStateFlow()

    init {
        loadMyEvents()
    }

    private fun loadMyEvents() {
        viewModelScope.launch {
            val user = getLoggedInUserUseCase()
            val userId = user?.uid
            
            if (userId != null) {
                val isSuperAdminOrDev = user.roles.any {
                    it.equals("Developer", ignoreCase = true) ||
                    it.equals("SuperAdmin", ignoreCase = true) ||
                    it.equals("super_admin", ignoreCase = true)
                }
                
                observeEventsUseCase().collect { events ->
                    val myEvents = if (isSuperAdminOrDev) {
                        events
                    } else {
                        events.filter { it.createdBy == userId }
                    }
                    _uiState.update { it.copy(isLoading = false, myEvents = myEvents) }
                }
            } else {
                _uiState.update { it.copy(isLoading = false, error = "User not found") }
            }
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            val result = deleteEventUseCase(eventId)
            if (result.isFailure) {
                _uiState.update { it.copy(error = result.exceptionOrNull()?.message ?: "Failed to delete event") }
            }
        }
    }
}
