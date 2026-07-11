package com.example.nexora.features.clubs.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "club_gallery")
data class ClubGalleryEntity(
    @PrimaryKey val id: String,
    val clubId: String,
    val url: String,
    val publicId: String,
    val isVideo: Boolean,
    val timestamp: Long
)
