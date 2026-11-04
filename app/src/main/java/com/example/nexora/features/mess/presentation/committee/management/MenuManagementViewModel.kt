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
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class MenuManagementViewModel @Inject constructor(
    private val observeWeeklyMenuUseCase: ObserveWeeklyMenuUseCase,
    private val manageMenuUseCase: ManageMenuUseCase,
    private val widgetUpdater: com.example.nexora.core.widget.glance.WidgetUpdater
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
            widgetUpdater.refreshMessWidgets()
        }
    }
    
    fun saveMeal(meal: Meal) {
        viewModelScope.launch {
            manageMenuUseCase.addMeal(meal) // Uses upsert logic
            widgetUpdater.refreshMessWidgets()
        }
    }

    fun seedMenu() {
        viewModelScope.launch {
            val seedData = listOf(
                // Monday
                createMeal(DayOfWeek.MONDAY, MealType.BREAKFAST, listOf("Banana", "Milk & Tea", "Methi Parantha & White Matar")),
                createMeal(DayOfWeek.MONDAY, MealType.LUNCH, listOf("Kofta", "Arhar Dal", "Roti", "Chawal", "Salad")),
                createMeal(DayOfWeek.MONDAY, MealType.SNACKS, listOf("Tea", "Samosa")),
                createMeal(DayOfWeek.MONDAY, MealType.DINNER, listOf("Dum Aloo", "Palak Urad Dal", "Roti", "Chawal", "Salad")),
                // Tuesday
                createMeal(DayOfWeek.TUESDAY, MealType.BREAKFAST, listOf("Banana", "Milk & Tea", "Pav Bhaji", "Dalhiya")),
                createMeal(DayOfWeek.TUESDAY, MealType.LUNCH, listOf("Aloo Pyaaz", "Rajma", "Roti", "Chawal", "Salad")),
                createMeal(DayOfWeek.TUESDAY, MealType.SNACKS, listOf("Tea", "Noodles")),
                createMeal(DayOfWeek.TUESDAY, MealType.DINNER, listOf("Mix Vegetables", "Red Masoor Dal", "Roti", "Chawal", "Salad")),
                // Wednesday
                createMeal(DayOfWeek.WEDNESDAY, MealType.BREAKFAST, listOf("Banana", "Milk & Tea", "Uttappam with Sambar & Coconut Chutney")),
                createMeal(DayOfWeek.WEDNESDAY, MealType.LUNCH, listOf("Mix Veg", "Moong Dal", "Roti", "Chawal & Raita", "Salad")),
                createMeal(DayOfWeek.WEDNESDAY, MealType.SNACKS, listOf("Tea", "Black Chana Masala")),
                createMeal(DayOfWeek.WEDNESDAY, MealType.DINNER, listOf("Paneer", "Chana Dal", "Roti & Chawal", "Gulab Jamun/Sevaiyaan", "Salad")),
                // Thursday
                createMeal(DayOfWeek.THURSDAY, MealType.BREAKFAST, listOf("Banana", "Milk & Tea", "Aloo Parantha + Achaar", "Dalhiya")),
                createMeal(DayOfWeek.THURSDAY, MealType.LUNCH, listOf("Seasonal Vegetable", "Kadhi", "Roti", "Chawal", "Salad")),
                createMeal(DayOfWeek.THURSDAY, MealType.SNACKS, listOf("Tea", "Bread Pakora")),
                createMeal(DayOfWeek.THURSDAY, MealType.DINNER, listOf("Soya Methi/Sarso Saag", "Arhar Dal", "Roti", "Chawal", "Salad")),
                // Friday
                createMeal(DayOfWeek.FRIDAY, MealType.BREAKFAST, listOf("Banana", "Milk & Tea", "Idli with Sambar and Coconut Chutney")),
                createMeal(DayOfWeek.FRIDAY, MealType.LUNCH, listOf("Chole Bhature", "Chawal", "Boondi Raita", "Salad")),
                createMeal(DayOfWeek.FRIDAY, MealType.SNACKS, listOf("Tea", "Biscuit")),
                createMeal(DayOfWeek.FRIDAY, MealType.DINNER, listOf("Soya Aloo", "Masoor Dal", "Roti, Chawal, Jalebi", "Salad")),
                // Saturday
                createMeal(DayOfWeek.SATURDAY, MealType.BREAKFAST, listOf("Banana", "Milk & Tea", "Aloo Poori", "Dalhiya")),
                createMeal(DayOfWeek.SATURDAY, MealType.LUNCH, listOf("Aloo Gajar Matar", "Masoor Dal", "Roti", "Chawal", "Salad")),
                createMeal(DayOfWeek.SATURDAY, MealType.SNACKS, listOf("Tea", "Cutlet")),
                createMeal(DayOfWeek.SATURDAY, MealType.DINNER, listOf("Veg Jalfrezi/Thoran", "Arhar Dal", "Roti", "Chawal", "Salad")),
                // Sunday
                createMeal(DayOfWeek.SUNDAY, MealType.BREAKFAST, listOf("Banana", "Milk & Tea", "Poha & Chutney", "Aloo Sandwich")),
                createMeal(DayOfWeek.SUNDAY, MealType.LUNCH, listOf("Vegetable Biryani", "Dal Makhani", "Tawa Parantha", "Raita", "Salad")),
                createMeal(DayOfWeek.SUNDAY, MealType.SNACKS, listOf("Tea", "Dhokla")),
                createMeal(DayOfWeek.SUNDAY, MealType.DINNER, listOf("Matar Paneer", "Mix Dal", "Roti & Chawal", "Kheer/Custard/Firni", "Salad"))
            )
            seedData.forEach {
                manageMenuUseCase.addMeal(it)
            }
            widgetUpdater.refreshMessWidgets()
        }
    }

    private fun createMeal(day: DayOfWeek, type: MealType, items: List<String>, isVeg: Boolean = true): Meal {
        return Meal(
            mealId = UUID.randomUUID().toString(),
            day = day,
            type = type,
            foodItems = items,
            isVeg = isVeg,
            nutrition = null,
            updatedBy = "System",
            updatedAt = System.currentTimeMillis()
        )
    }
}

data class MenuManagementUiState(
    val isLoading: Boolean = true,
    val meals: List<Meal> = emptyList()
)
