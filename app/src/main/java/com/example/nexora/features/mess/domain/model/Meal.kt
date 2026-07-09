package com.example.nexora.features.mess.domain.model

data class Meal(
    val mealId: String,
    val day: DayOfWeek,
    val type: MealType,
    val foodItems: List<String>,
    val timing: String,
    val isVeg: Boolean,
    val nutrition: Nutrition?,
    val updatedBy: String,
    val updatedAt: Long,
    val dateString: String? = null // For specific dates (e.g. Festival on "25 Dec 2026")
)
