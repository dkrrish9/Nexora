package com.example.nexora.features.mess.presentation.student.timings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.mess.domain.model.MessTiming
import com.example.nexora.features.mess.domain.usecase.ObserveTimingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MessTimingsUiState(
    val isLoading: Boolean = true,
    val timings: List<MessTiming> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class MessTimingsViewModel @Inject constructor(
    private val observeTimingsUseCase: ObserveTimingsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MessTimingsUiState())
    val uiState: StateFlow<MessTimingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeTimingsUseCase().collect { items ->
                _uiState.update { it.copy(timings = items, isLoading = false) }
            }
        }
    }
}
