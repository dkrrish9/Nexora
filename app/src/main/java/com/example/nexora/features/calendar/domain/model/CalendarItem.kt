package com.example.nexora.features.calendar.domain.model

data class CalendarItem(
    val id: String,
    val title: String,
    val description: String,
    val date: Long, // Epoch ms at midnight
    val startTime: String, // format: "HH:mm" or similar
    val endTime: String,
    val type: CalendarItemType,
    val sourceId: String,
    val sourceModule: String,
    val isAllDay: Boolean,
    val priority: Int = 1, // 0 = Low, 1 = Normal, 2 = High
    val status: String? = null, // e.g. "Pending", "Submitted", "Overdue" for assignments; "Completed" / "Pending" for tasks
    val venue: String? = null,
    val subject: String? = null,
    val organizer: String? = null
)
