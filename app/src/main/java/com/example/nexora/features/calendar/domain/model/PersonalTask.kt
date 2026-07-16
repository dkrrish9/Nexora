package com.example.nexora.features.calendar.domain.model

data class PersonalTask(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val date: Long = 0L, // Epoch ms at midnight
    val startTime: String? = null, // e.g. "09:00"
    val endTime: String? = null,
    val reminderTime: Long? = null,
    val isCompleted: Boolean = false
)
