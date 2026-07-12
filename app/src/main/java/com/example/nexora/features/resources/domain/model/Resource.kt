package com.example.nexora.features.resources.domain.model

data class Resource(
    val resourceId: String = "",
    val title: String = "",
    val description: String = "",
    val subject: String = "",
    val semester: Int = 1,
    val branch: String = "",
    val resourceType: ResourceType = ResourceType.NOTES,
    val cloudinaryUrl: String = "",
    val publicId: String = "",
    val uploadedBy: String = "",
    val uploaderId: String = "",
    val uploadDate: Long = 0L,
    val fileSize: Long = 0L,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val isFavorite: Boolean = false,
    val downloadStatus: DownloadStatus = DownloadStatus.NOT_DOWNLOADED,
    val localFilePath: String? = null,
    val downloadProgress: Int = 0,
    val orgId: String? = null
)
