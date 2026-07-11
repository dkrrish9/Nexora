package com.example.nexora.features.mess.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mess_announcements")
data class AnnouncementEntity(
    @PrimaryKey
    val announcementId: String,
    val title: String,
    val description: String,
    val date: Long,
    val postedBy: String,
    val expiresAt: Long? = null
)
