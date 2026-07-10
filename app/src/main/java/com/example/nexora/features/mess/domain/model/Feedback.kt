package com.example.nexora.features.mess.domain.model

data class Feedback(
    val feedbackId: String,
    val studentId: String,
    val studentName: String,
    val rollNumber: String,
    val branch: String,
    val year: Int,
    val section: String,
    val hostelStatus: String,
    val mealName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long
)
