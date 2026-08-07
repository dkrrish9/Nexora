package com.example.nexora.features.resources.data.repository

import android.net.Uri
import com.example.nexora.features.resources.data.local.ResourceDao
import com.example.nexora.features.resources.data.local.FavoriteEntity
import com.example.nexora.features.resources.data.mapper.toDomain
import com.example.nexora.features.resources.data.mapper.toEntity
import com.example.nexora.features.resources.data.remote.CloudinaryUploadService
import com.example.nexora.features.resources.data.remote.FirestoreResourceDataSource
import com.example.nexora.features.resources.domain.model.DownloadStatus
import com.example.nexora.features.resources.domain.model.Resource
import com.example.nexora.features.resources.domain.model.ResourceFilter
import com.example.nexora.features.resources.domain.model.ResourceSortOrder
import com.example.nexora.features.resources.domain.repository.ResourceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.retryWhen
import android.util.Log
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ResourceRepositoryImpl @Inject constructor(
    private val dao: ResourceDao,
    private val firestore: FirestoreResourceDataSource,
    private val uploadService: CloudinaryUploadService
) : ResourceRepository {

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun observeResources(
        filter: ResourceFilter,
        sortOrder: ResourceSortOrder
    ): Flow<List<Resource>> {
        // Trigger background sync
        scope.launch {
            firestore.observeAllResources()
                .retryWhen { cause, _ -> 
                    Log.e("ResourceRepository", "Failed to observe resources, retrying in 5s", cause)
                    kotlinx.coroutines.delay(5000)
                    true
                }
                .collect { remoteResources ->
                    dao.insertResources(remoteResources.map { it.toEntity() })
                }
        }

        return combine(
            dao.observeAllResources(),
            dao.observeFavorites(),
            dao.observeDownloads()
        ) { resources, favorites, downloads ->
            val favSet = favorites.map { it.resourceId }.toSet()
            val downMap = downloads.associateBy { it.resourceId }

            resources.map { entity ->
                val fav = favSet.contains(entity.resourceId)
                val down = downMap[entity.resourceId]
                entity.toDomain(
                    isFavorite = fav,
                    downloadStatus = try { DownloadStatus.valueOf(down?.status ?: "NOT_DOWNLOADED") } catch (e: Exception) { DownloadStatus.NOT_DOWNLOADED },
                    localFilePath = down?.localFilePath,
                    downloadProgress = down?.downloadProgress ?: 0
                )
            }.filter { res ->
                var matches = true
                if (filter.subject != null && filter.subject != "All") matches = matches && res.subject == filter.subject
                if (filter.resourceType != null) matches = matches && res.resourceType == filter.resourceType
                if (filter.showDownloaded) matches = matches && res.downloadStatus == DownloadStatus.DOWNLOADED
                if (filter.showFavorites) matches = matches && res.isFavorite
                // showRecent: last 7 days
                if (filter.showRecent) matches = matches && (System.currentTimeMillis() - res.uploadDate < 7 * 24 * 60 * 60 * 1000L)
                matches
            }.sortedWith { a, b ->
                when (sortOrder) {
                    ResourceSortOrder.NEWEST_FIRST -> b.uploadDate.compareTo(a.uploadDate)
                    ResourceSortOrder.OLDEST_FIRST -> a.uploadDate.compareTo(b.uploadDate)
                    ResourceSortOrder.ALPHABETICAL -> a.title.compareTo(b.title)
                }
            }
        }
    }

    override fun searchResources(query: String): Flow<List<Resource>> {
        return combine(
            dao.searchResources(query),
            dao.observeFavorites(),
            dao.observeDownloads()
        ) { resources, favorites, downloads ->
            val favSet = favorites.map { it.resourceId }.toSet()
            val downMap = downloads.associateBy { it.resourceId }

            resources.map { entity ->
                val fav = favSet.contains(entity.resourceId)
                val down = downMap[entity.resourceId]
                entity.toDomain(
                    isFavorite = fav,
                    downloadStatus = try { DownloadStatus.valueOf(down?.status ?: "NOT_DOWNLOADED") } catch (e: Exception) { DownloadStatus.NOT_DOWNLOADED },
                    localFilePath = down?.localFilePath,
                    downloadProgress = down?.downloadProgress ?: 0
                )
            }
        }
    }

    override suspend fun getResourceById(id: String): Resource? {
        val entity = dao.getResourceById(id) ?: return null
        val fav = dao.getFavorite(id) != null
        val down = dao.getDownload(id)
        return entity.toDomain(
            isFavorite = fav,
            downloadStatus = try { DownloadStatus.valueOf(down?.status ?: "NOT_DOWNLOADED") } catch (e: Exception) { DownloadStatus.NOT_DOWNLOADED },
            localFilePath = down?.localFilePath,
            downloadProgress = down?.downloadProgress ?: 0
        )
    }

    override suspend fun uploadResource(resource: Resource, fileUri: Uri?): Result<Unit> {
        return try {
            val newResource = if (fileUri != null) {
                val uploadResult = uploadService.uploadFile(fileUri).getOrThrow()
                resource.copy(
                    cloudinaryUrl = uploadResult.secureUrl,
                    publicId = uploadResult.publicId,
                    fileSize = uploadResult.bytes,
                    uploadDate = System.currentTimeMillis(),
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                resource.copy(
                    uploadDate = System.currentTimeMillis(),
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
            }
            
            firestore.saveResource(newResource)
            dao.insertResources(listOf(newResource.toEntity()))
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteResource(id: String): Result<Unit> {
        return try {
            val resource = getResourceById(id)
            if (resource?.publicId != null) {
                val isImage = resource.cloudinaryUrl.contains("/image/upload/", ignoreCase = true)
                uploadService.deleteFile(resource.publicId, isImage)
            }
            
            firestore.deleteResource(id)
            dao.deleteResource(id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun toggleFavorite(id: String, isFavorite: Boolean): Result<Unit> {
        return try {
            if (isFavorite) {
                dao.insertFavorite(FavoriteEntity(id, System.currentTimeMillis()))
            } else {
                dao.deleteFavorite(id)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
