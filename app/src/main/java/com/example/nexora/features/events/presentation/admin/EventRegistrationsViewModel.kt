package com.example.nexora.features.events.presentation.admin

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.events.domain.model.EventRegistration
import com.example.nexora.features.events.domain.usecase.GetEventRegistrationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EventRegistrationsUiState(
    val isLoading: Boolean = true,
    val registrations: List<EventRegistration> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class EventRegistrationsViewModel @Inject constructor(
    private val getEventRegistrationsUseCase: GetEventRegistrationsUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val eventId: String = checkNotNull(savedStateHandle["eventId"])

    private val _uiState = MutableStateFlow(EventRegistrationsUiState())
    val uiState: StateFlow<EventRegistrationsUiState> = _uiState.asStateFlow()

    init {
        loadRegistrations()
    }

    private fun loadRegistrations() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = getEventRegistrationsUseCase(eventId)
            if (result.isSuccess) {
                _uiState.update { it.copy(isLoading = false, registrations = result.getOrNull() ?: emptyList()) }
            } else {
                _uiState.update { it.copy(isLoading = false, error = result.exceptionOrNull()?.message) }
            }
        }
    }
}
