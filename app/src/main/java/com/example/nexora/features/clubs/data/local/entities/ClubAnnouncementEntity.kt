package com.example.nexora.features.clubs.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "club_announcements")
data class ClubAnnouncementEntity(
    @PrimaryKey val id: String,
    val clubId: String,
    val title: String,
    val content: String,
    val timestamp: Long,
    val authorId: String,
    val authorName: String
)
