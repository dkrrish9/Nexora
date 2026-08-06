package com.example.nexora.features.events.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.domain.usecase.GetLoggedInUserUseCase
import com.example.nexora.features.events.domain.model.Event
import com.example.nexora.features.events.domain.model.EventRegistration
import com.example.nexora.features.events.domain.usecase.CheckIsRegisteredUseCase
import com.example.nexora.features.events.domain.usecase.GetEventByIdUseCase
import com.example.nexora.features.events.domain.usecase.ObserveSavedEventIdsUseCase
import com.example.nexora.features.events.domain.usecase.RegisterForEventUseCase
import com.example.nexora.features.events.domain.usecase.ToggleSavedEventUseCase
import com.example.nexora.features.events.domain.usecase.CancelRegistrationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EventDetailsUiState(
    val isLoading: Boolean = true,
    val event: Event? = null,
    val isSaved: Boolean = false,
    val isRegistered: Boolean = false,
    val error: String? = null,
    val isRegistering: Boolean = false
)

@HiltViewModel
class EventDetailsViewModel @Inject constructor(
    private val getEventByIdUseCase: GetEventByIdUseCase,
    private val checkIsRegisteredUseCase: CheckIsRegisteredUseCase,
    private val registerForEventUseCase: RegisterForEventUseCase,
    private val observeSavedEventIdsUseCase: ObserveSavedEventIdsUseCase,
    private val toggleSavedEventUseCase: ToggleSavedEventUseCase,
    private val getLoggedInUserUseCase: GetLoggedInUserUseCase,
    private val cancelRegistrationUseCase: CancelRegistrationUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val eventId: String = checkNotNull(savedStateHandle["eventId"])
    
    private val _uiState = MutableStateFlow(EventDetailsUiState())
    val uiState: StateFlow<EventDetailsUiState> = _uiState.asStateFlow()

    init {
        loadEventDetails()
        observeSavedState()
    }

    private fun loadEventDetails(showLoading: Boolean = true) {
        viewModelScope.launch {
            if (showLoading) {
                _uiState.update { it.copy(isLoading = true) }
            }
            val user = getLoggedInUserUseCase()
            val userId = user?.uid ?: ""
            
            val eventResult = getEventByIdUseCase(eventId)
            val isRegisteredResult = checkIsRegisteredUseCase(eventId, userId)
            
            _uiState.update { 
                it.copy(
                    isLoading = false,
                    event = eventResult.getOrNull(),
                    isRegistered = isRegisteredResult.getOrNull() ?: false,
                    error = eventResult.exceptionOrNull()?.message ?: if (showLoading) it.error else null
                )
            }
        }
    }

    private fun observeSavedState() {
        viewModelScope.launch {
            observeSavedEventIdsUseCase().collect { savedIds ->
                _uiState.update { it.copy(isSaved = savedIds.contains(eventId)) }
            }
        }
    }

    fun toggleSave() {
        viewModelScope.launch {
            toggleSavedEventUseCase(eventId)
        }
    }

    fun registerForEvent(additionalComments: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isRegistering = true, error = null) }
            val user = getLoggedInUserUseCase()
            if (user == null) {
                _uiState.update { it.copy(error = "User not logged in", isRegistering = false) }
                return@launch
            }
            
            val registration = EventRegistration(
                eventId = eventId,
                studentId = user.uid,
                studentName = user.name,
                rollNumber = user.rollNumber,
                branch = user.branch,
                year = user.year,
                section = "", // Section not in User model
                registeredAt = System.currentTimeMillis(),
                additionalComments = additionalComments
            )
            
            val result = registerForEventUseCase(registration)
            if (result.isSuccess) {
                // Registration successful, update locally first for real-time feel
                _uiState.update { state -> 
                    val updatedEvent = state.event?.let { it.copy(registeredCount = it.registeredCount + 1) }
                    state.copy(isRegistering = false, isRegistered = true, event = updatedEvent) 
                }
            } else {
                _uiState.update { it.copy(error = result.exceptionOrNull()?.message ?: "Failed to register", isRegistering = false) }
            }
        }
    }

    fun cancelRegistration() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRegistering = true, error = null) }
            val user = getLoggedInUserUseCase()
            if (user == null) {
                _uiState.update { it.copy(error = "User not logged in", isRegistering = false) }
                return@launch
            }
            val result = cancelRegistrationUseCase(eventId, user.uid)
            
            if (result.isSuccess) {
                _uiState.update { state -> 
                    val updatedEvent = state.event?.let { 
                        it.copy(registeredCount = (it.registeredCount - 1).coerceAtLeast(0)) 
                    }
                    state.copy(
                        isRegistering = false,
                        isRegistered = false,
                        event = updatedEvent
                    )
                }
            } else {
                _uiState.update { 
                    it.copy(
                        isRegistering = false,
                        error = result.exceptionOrNull()?.message
                    )
                }
            }
        }
    }
}
