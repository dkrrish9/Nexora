package com.example.nexora.features.mess.presentation.student.weekly

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.mess.domain.model.Meal
import com.example.nexora.features.mess.domain.usecase.ObserveWeeklyMenuUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WeeklyMenuUiState(
    val isLoading: Boolean = true,
    val allMeals: List<Meal> = emptyList(),
    val timings: List<com.example.nexora.features.mess.domain.model.MessTiming> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class WeeklyMenuViewModel @Inject constructor(
    private val observeWeeklyMenuUseCase: ObserveWeeklyMenuUseCase,
    private val observeTimingsUseCase: com.example.nexora.features.mess.domain.usecase.ObserveTimingsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeeklyMenuUiState())
    val uiState: StateFlow<WeeklyMenuUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeWeeklyMenuUseCase().collect { meals ->
                _uiState.update { it.copy(allMeals = meals, isLoading = false) }
            }
        }
        viewModelScope.launch {
            observeTimingsUseCase().collect { timings ->
                _uiState.update { it.copy(timings = timings) }
            }
        }
    }
}
