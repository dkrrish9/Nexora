package com.example.nexora.features.events.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_events")
data class SavedEventEntity(
    @PrimaryKey val eventId: String,
    val savedAt: Long
)
