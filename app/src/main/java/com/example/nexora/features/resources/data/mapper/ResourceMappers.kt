package com.example.nexora.features.resources.data.mapper

import com.example.nexora.features.resources.data.local.ResourceEntity
import com.example.nexora.features.resources.domain.model.DownloadStatus
import com.example.nexora.features.resources.domain.model.Resource
import com.example.nexora.features.resources.domain.model.ResourceType
import com.google.firebase.firestore.DocumentSnapshot

fun Resource.toEntity() = ResourceEntity(
    resourceId = resourceId,
    title = title,
    description = description,
    subject = subject,
    semester = semester,
    branch = branch,
    resourceType = resourceType.name,
    cloudinaryUrl = cloudinaryUrl,
    publicId = publicId,
    uploadedBy = uploadedBy,
    uploaderId = uploaderId,
    uploadDate = uploadDate,
    fileSize = fileSize,
    createdAt = createdAt,
    updatedAt = updatedAt,
    orgId = orgId
)

fun ResourceEntity.toDomain(
    isFavorite: Boolean = false,
    downloadStatus: DownloadStatus = DownloadStatus.NOT_DOWNLOADED,
    localFilePath: String? = null,
    downloadProgress: Int = 0
) = Resource(
    resourceId = resourceId,
    title = title,
    description = description,
    subject = subject,
    semester = semester,
    branch = branch,
    resourceType = try { ResourceType.valueOf(resourceType) } catch (e: Exception) { ResourceType.NOTES },
    cloudinaryUrl = cloudinaryUrl,
    publicId = publicId,
    uploadedBy = uploadedBy,
    uploaderId = uploaderId,
    uploadDate = uploadDate,
    fileSize = fileSize,
    createdAt = createdAt,
    updatedAt = updatedAt,
    isFavorite = isFavorite,
    downloadStatus = downloadStatus,
    localFilePath = localFilePath,
    downloadProgress = downloadProgress,
    orgId = orgId
)

fun DocumentSnapshot.toResource(): Resource? {
    return try {
        Resource(
            resourceId = getString("resourceId") ?: return null,
            title = getString("title") ?: "",
            description = getString("description") ?: "",
            subject = getString("subject") ?: "",
            semester = getLong("semester")?.toInt() ?: 1,
            branch = getString("branch") ?: "",
            resourceType = try { ResourceType.valueOf(getString("resourceType") ?: "") } catch (e: Exception) { ResourceType.NOTES },
            cloudinaryUrl = getString("cloudinaryUrl") ?: "",
            publicId = getString("publicId") ?: "",
            uploadedBy = getString("uploadedBy") ?: "",
            uploaderId = getString("uploaderId") ?: "",
            uploadDate = getLong("uploadDate") ?: 0L,
            fileSize = getLong("fileSize") ?: 0L,
            createdAt = getLong("createdAt") ?: 0L,
            updatedAt = getLong("updatedAt") ?: 0L,
            orgId = getString("orgId")
        )
    } catch (e: Exception) {
        null
    }
}

fun Resource.toFirestoreMap(): Map<String, Any> {
    return mapOf(
        "resourceId" to resourceId,
        "title" to title,
        "description" to description,
        "subject" to subject,
        "semester" to semester,
        "branch" to branch,
        "resourceType" to resourceType.name,
        "cloudinaryUrl" to cloudinaryUrl,
        "publicId" to publicId,
        "uploadedBy" to uploadedBy,
        "uploaderId" to uploaderId,
        "uploadDate" to uploadDate,
        "fileSize" to fileSize,
        "createdAt" to createdAt,
        "updatedAt" to updatedAt,
        "orgId" to orgId
    ).filterValues { it != null } as Map<String, Any>
}
