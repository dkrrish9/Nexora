package com.example.nexora.features.academics.domain.model

data class PersonalActivity(
    val id: String = "",
    val activityName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class PersonalAttendanceRecord(
    val id: String = "",
    val activityId: String = "",
    val date: Long = 0L,
    val isPresent: Boolean = false,
    val remarks: String = ""
)
