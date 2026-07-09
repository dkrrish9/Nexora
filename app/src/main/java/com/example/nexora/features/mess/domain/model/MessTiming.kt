package com.example.nexora.features.mess.domain.model

data class MessTiming(
    val timingId: String,
    val mealType: MealType,
    val startTime: String,
    val endTime: String,
    val updatedAt: Long
)
