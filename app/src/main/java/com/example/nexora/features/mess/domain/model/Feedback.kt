package com.example.nexora.features.mess.domain.model

data class Feedback(
    val feedbackId: String,
    val studentId: String,
    val mealName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long
)
