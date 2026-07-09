package com.example.nexora.features.mess.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mess_meals")
data class MealEntity(
    @PrimaryKey
    val mealId: String,
    val day: String,
    val type: String,
    val foodItems: List<String>,
    val timing: String,
    val isVeg: Boolean,
    // Flattened Nutrition
    val hasNutrition: Boolean,
    val calories: Int?,
    val protein: Int?,
    val carbs: Int?,
    val fat: Int?,
    val updatedBy: String,
    val updatedAt: Long,
    val dateString: String?
)
