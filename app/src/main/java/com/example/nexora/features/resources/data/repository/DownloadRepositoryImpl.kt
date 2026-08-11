package com.example.nexora.features.resources.data.repository

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import com.example.nexora.features.resources.data.local.DownloadEntity
import com.example.nexora.features.resources.data.local.ResourceDao
import com.example.nexora.features.resources.data.mapper.toDomain
import com.example.nexora.features.resources.domain.model.DownloadStatus
import com.example.nexora.features.resources.domain.model.Resource
import com.example.nexora.features.resources.domain.repository.DownloadRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DownloadRepositoryImpl @Inject constructor(
    private val dao: ResourceDao,
    @ApplicationContext private val context: Context
) : DownloadRepository {

    private val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    override suspend fun downloadResource(resource: Resource): Result<Unit> {
        try {
            // Determine extension from url or fallback to pdf
            val ext = if (resource.cloudinaryUrl.contains(".")) resource.cloudinaryUrl.substringAfterLast(".") else "pdf"
            val safeTitle = resource.title.replace(Regex("[^a-zA-Z0-9.-]"), "_")
            val fileName = "${safeTitle}.$ext"
            
            val request = DownloadManager.Request(Uri.parse(resource.cloudinaryUrl))
                .setTitle(resource.title)
                .setDescription("Downloading resource...")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "Nexora/$fileName")
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            val downloadId = downloadManager.enqueue(request)

            // Mark as downloaded in our local DB so the UI updates
            // Store the downloadId as a string in localFilePath
            dao.insertDownload(
                DownloadEntity(
                    resourceId = resource.resourceId,
                    localFilePath = downloadId.toString(),
                    downloadProgress = 100,
                    status = DownloadStatus.DOWNLOADED.name,
                    downloadedAt = System.currentTimeMillis()
                )
            )

            return Result.success(Unit)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    override suspend fun pauseDownload(resourceId: String): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun resumeDownload(resourceId: String): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun cancelDownload(resourceId: String): Result<Unit> {
        return deleteDownloadedFile(resourceId)
    }

    override suspend fun deleteDownloadedFile(resourceId: String): Result<Unit> {
        val down = dao.getDownload(resourceId)
        if (down != null) {
            down.localFilePath?.let { localPath ->
                val downloadId = localPath.toLongOrNull()
                if (downloadId != null) {
                    // It's a DownloadManager ID
                    downloadManager.remove(downloadId)
                } else {
                    // Legacy fallback: It's an absolute path
                    try {
                        val query = DownloadManager.Query()
                        val cursor = downloadManager.query(query)
                        if (cursor != null) {
                            while (cursor.moveToNext()) {
                                val idIndex = cursor.getColumnIndex(DownloadManager.COLUMN_ID)
                                val localUriIndex = cursor.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)
                                if (idIndex != -1 && localUriIndex != -1) {
                                    val id = cursor.getLong(idIndex)
                                    val localUri = cursor.getString(localUriIndex)
                                    if (localUri != null && localUri.contains(File(localPath).name)) {
                                        downloadManager.remove(id)
                                    }
                                }
                            }
                            cursor.close()
                        }
                    } catch (e: Exception) {
                        // Ignore
                    }
                    val file = File(localPath)
                    if (file.exists()) {
                        file.delete()
                    }
                }
            }
            dao.deleteDownload(resourceId)
        }
        return Result.success(Unit)
    }

    override fun observeDownloads(): Flow<List<Resource>> {
        return combine(
            dao.observeDownloadedResources(),
            dao.observeDownloads(),
            dao.observeFavorites()
        ) { resources, downloads, favorites ->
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
}
