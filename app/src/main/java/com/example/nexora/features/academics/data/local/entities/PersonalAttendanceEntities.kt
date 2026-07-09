package com.example.nexora.features.academics.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "personal_activities")
data class PersonalActivityEntity(
    @PrimaryKey val id: String,
    val uid: String,
    val activityName: String,
    val createdAt: Long
)

@Entity(tableName = "personal_attendance_records")
data class PersonalAttendanceRecordEntity(
    @PrimaryKey val id: String,
    val uid: String,
    val activityId: String,
    val date: Long,
    val isPresent: Boolean,
    val remarks: String
)
