package com.example.nexora.features.events.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.nexora.features.events.domain.model.EventCategory

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val eventId: String,
    val title: String,
    val description: String,
    val category: String, // Stored as string name of enum
    val bannerUrl: String,
    val organizer: String,
    val conductingClub: String,
    val organizerRole: String,
    val venue: String,
    val startDate: String,
    val endDate: String,
    val startTime: String,
    val endTime: String,
    val registrationDeadline: Long,
    val maxParticipants: Int,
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
