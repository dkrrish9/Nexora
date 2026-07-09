package com.example.nexora.features.academics.domain.model

data class TimetableEntry(
    val id: String = "",
    val subjectName: String = "",
    val facultyName: String = "",
    val roomNumber: String = "",
    val dayOfWeek: Int = 1, // 1 = Monday, 5 = Friday
    val startTime: String = "", // e.g. "09:00"
    val endTime: String = "",   // e.g. "10:00"
    val isLab: Boolean = false,
    val branch: String = "",
    val semester: Int = 1
)
