package com.example.nexora.features.resources.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey
    val resourceId: String,
    val localFilePath: String?,
    val downloadProgress: Int,
    val status: String,
    val downloadedAt: Long
)
