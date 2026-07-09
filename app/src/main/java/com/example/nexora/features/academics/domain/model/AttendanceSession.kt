package com.example.nexora.features.academics.domain.model

data class AttendanceSession(
    val id: String = "",
    val branch: String = "",
    val semester: Int = 1,
    val subjectName: String = "",
    val date: Long = 0L,
    val attendance: Map<String, Boolean> = emptyMap() // rollNumber -> isPresent
)
