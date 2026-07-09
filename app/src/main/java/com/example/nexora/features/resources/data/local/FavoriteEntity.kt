package com.example.nexora.features.resources.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey
    val resourceId: String,
    val favoritedAt: Long
)
