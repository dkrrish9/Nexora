package com.example.nexora.features.resources.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "resources")
data class ResourceEntity(
    @PrimaryKey
    val resourceId: String,
    val title: String,
    val description: String,
    val subject: String,
    val semester: Int,
    val branch: String,
    val resourceType: String,
    val cloudinaryUrl: String,
    val publicId: String,
    val uploadedBy: String,
    val uploaderId: String,
    val uploadDate: Long,
    val fileSize: Long,
    val createdAt: Long,
    val updatedAt: Long,
    val orgId: String? = null
)
