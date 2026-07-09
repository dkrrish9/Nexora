package com.example.nexora.features.mess.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mess_timings")
data class TimingEntity(
    @PrimaryKey
    val timingId: String,
    val mealType: String,
    val startTime: String,
    val endTime: String,
    val updatedAt: Long
)
