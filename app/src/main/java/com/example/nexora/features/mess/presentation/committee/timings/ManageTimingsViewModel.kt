package com.example.nexora.features.mess.presentation.committee.timings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.mess.domain.model.MealType
import com.example.nexora.features.mess.domain.model.MessTiming
import com.example.nexora.features.mess.domain.repository.MessRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ManageTimingsUiState(
    val timings: List<MessTiming> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class ManageTimingsViewModel @Inject constructor(
    private val repository: MessRepository,
    private val widgetUpdater: com.example.nexora.core.widget.glance.WidgetUpdater
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageTimingsUiState())
    val uiState: StateFlow<ManageTimingsUiState> = _uiState.asStateFlow()

    init {
        observeTimings()
    }

    private fun observeTimings() {
        viewModelScope.launch {
            try {
                repository.observeTimings().collect { timingsList ->
                    // Auto-seed defaults if empty
                    if (timingsList.isEmpty()) {
                        seedDefaultTimings()
                    } else {
                        _uiState.update { 
                            it.copy(
                                timings = timingsList.sortedBy { timing -> timing.mealType.ordinal },
                                isLoading = false 
                            ) 
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
        }
    }

    private fun seedDefaultTimings() {
        viewModelScope.launch {
            val defaults = listOf(
                MessTiming(UUID.randomUUID().toString(), MealType.BREAKFAST, "08:30 AM", "10:00 AM", System.currentTimeMillis()),
                MessTiming(UUID.randomUUID().toString(), MealType.LUNCH, "12:30 PM", "02:30 PM", System.currentTimeMillis()),
                MessTiming(UUID.randomUUID().toString(), MealType.SNACKS, "05:00 PM", "06:00 PM", System.currentTimeMillis()),
                MessTiming(UUID.randomUUID().toString(), MealType.DINNER, "07:30 PM", "09:00 PM", System.currentTimeMillis())
            )
            defaults.forEach { timing ->
                repository.updateTiming(timing)
            }
            widgetUpdater.refreshMessWidgets()
        }
    }

    fun updateTiming(timing: MessTiming) {
        viewModelScope.launch {
            repository.updateTiming(timing)
            widgetUpdater.refreshMessWidgets()
        }
    }
}
