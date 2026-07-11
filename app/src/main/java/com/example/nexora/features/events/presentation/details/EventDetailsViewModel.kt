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
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val eventId: String = checkNotNull(savedStateHandle["eventId"])
    
    private val _uiState = MutableStateFlow(EventDetailsUiState())
    val uiState: StateFlow<EventDetailsUiState> = _uiState.asStateFlow()

    init {
        loadEventDetails()
        observeSavedState()
    }

    private fun loadEventDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val user = getLoggedInUserUseCase()
            val userId = user?.uid ?: ""
            
            val eventResult = getEventByIdUseCase(eventId)
            val isRegisteredResult = checkIsRegisteredUseCase(eventId, userId)
            
            _uiState.update { 
                it.copy(
                    isLoading = false,
                    event = eventResult.getOrNull(),
                    isRegistered = isRegisteredResult.getOrNull() ?: false,
                    error = eventResult.exceptionOrNull()?.message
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
                // Registration successful, reload to get updated count and status
                loadEventDetails()
                _uiState.update { it.copy(isRegistering = false) }
            } else {
                _uiState.update { it.copy(error = result.exceptionOrNull()?.message ?: "Failed to register", isRegistering = false) }
            }
        }
    }
}
