package com.example.nexora.features.events.domain.model

data class Event(
    val eventId: String,
    val title: String,
    val description: String,
    val category: EventCategory,
    val bannerUrl: String,
    val organizer: String,
    val conductingClub: String,
    val organizerRole: String,
    val venue: String,
    val startDate: String, // format: "yyyy-MM-dd"
    val endDate: String, // format: "yyyy-MM-dd"
    val startTime: String, // format: "HH:mm"
    val endTime: String,
    val registrationDeadline: Long, // timestamp
    val maxParticipants: Int, // -1 means no limit
    val registeredCount: Int,
    val contactName: String,
    val contactEmail: String,
    val eligibility: String,
    val rules: String,
    val createdBy: String,
    val createdAt: Long,
    val updatedAt: Long,
    val isRegistrationClosed: Boolean = false,
    val isEventEnded: Boolean = false
)
