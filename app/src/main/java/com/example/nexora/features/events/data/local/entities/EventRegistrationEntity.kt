package com.example.nexora.features.events.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "event_registrations")
data class EventRegistrationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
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
