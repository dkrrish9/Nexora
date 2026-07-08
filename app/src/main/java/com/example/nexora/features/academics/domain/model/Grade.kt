package com.example.nexora.features.academics.domain.model

data class Grade(
    val id: String = "",
    val subjectName: String = "",
    val credits: Int = 0,
    val gradeValue: Float = 0f, // e.g., 9.0 for A+, 8.0 for A, etc.
    val semester: Int = 1
)
