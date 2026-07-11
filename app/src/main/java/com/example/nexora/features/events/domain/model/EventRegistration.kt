package com.example.nexora.features.events.domain.model

data class EventRegistration(
    val eventId: String,
    val studentId: String,
    val studentName: String,
    val rollNumber: String,
    val branch: String,
    val year: String,
    val section: String,
    val registeredAt: Long,
    val additionalComments: String = ""
)
