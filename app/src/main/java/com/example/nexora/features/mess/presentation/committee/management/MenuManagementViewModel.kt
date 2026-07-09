package com.example.nexora.features.mess.presentation.committee.management

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.mess.domain.model.DayOfWeek
import com.example.nexora.features.mess.domain.model.Meal
import com.example.nexora.features.mess.domain.model.MealType
import com.example.nexora.features.mess.domain.usecase.ManageMenuUseCase
import com.example.nexora.features.mess.domain.usecase.ObserveWeeklyMenuUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MenuManagementViewModel @Inject constructor(
    private val observeWeeklyMenuUseCase: ObserveWeeklyMenuUseCase,
    private val manageMenuUseCase: ManageMenuUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuManagementUiState())
    val uiState: StateFlow<MenuManagementUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeWeeklyMenuUseCase().collect { meals ->
                _uiState.update { it.copy(meals = meals, isLoading = false) }
            }
        }
    }

    fun deleteMeal(mealId: String) {
        viewModelScope.launch {
            manageMenuUseCase.deleteMeal(mealId)
        }
    }
    
    fun saveMeal(meal: Meal) {
        viewModelScope.launch {
            manageMenuUseCase.addMeal(meal) // Uses upsert logic
        }
    }
}

data class MenuManagementUiState(
    val isLoading: Boolean = true,
    val meals: List<Meal> = emptyList()
)
