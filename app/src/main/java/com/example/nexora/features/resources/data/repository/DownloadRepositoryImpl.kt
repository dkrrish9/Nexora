package com.example.nexora.features.resources.data.repository

import android.content.Context
import com.example.nexora.features.resources.data.local.DownloadEntity
import com.example.nexora.features.resources.data.local.ResourceDao
import com.example.nexora.features.resources.data.mapper.toDomain
import com.example.nexora.features.resources.domain.model.DownloadStatus
import com.example.nexora.features.resources.domain.model.Resource
import com.example.nexora.features.resources.domain.repository.DownloadRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Job
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Singleton
class DownloadRepositoryImpl @Inject constructor(
    private val dao: ResourceDao,
    @ApplicationContext private val context: Context
) : DownloadRepository {

    private val client = OkHttpClient()
    private val scope = CoroutineScope(Dispatchers.IO)
    private val activeDownloads = mutableMapOf<String, Job>()
    
    private val downloadsDir = File(context.filesDir, "resources").apply {
        if (!exists()) mkdirs()
    }

    override suspend fun downloadResource(resource: Resource): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val file = File(downloadsDir, "${resource.resourceId}_${resource.title.replace(" ", "_")}")
            
            dao.insertDownload(
                DownloadEntity(
                    resourceId = resource.resourceId,
                    localFilePath = file.absolutePath,
                    downloadProgress = 0,
                    status = DownloadStatus.DOWNLOADING.name,
                    downloadedAt = 0L
                )
            )

            val job = scope.launch {
                try {
                    val request = Request.Builder()
                        .url(resource.cloudinaryUrl)
                        .build()
                        
                    client.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) throw Exception("Failed to download")
                        
                        val body = response.body ?: throw Exception("Empty body")
                        val totalBytes = body.contentLength()
                        val input = body.byteStream()
                        val output = FileOutputStream(file)
                        
                        var bytesCopied = 0L
                        val buffer = ByteArray(8 * 1024)
                        var bytes = input.read(buffer)
                        var lastProgress = 0
                        
                        while (bytes >= 0) {
                            output.write(buffer, 0, bytes)
                            bytesCopied += bytes
                            
                            val progress = if (totalBytes > 0) ((bytesCopied * 100) / totalBytes).toInt() else 0
                            if (progress > lastProgress + 5 || progress == 100) {
                                dao.insertDownload(
                                    DownloadEntity(
                                        resourceId = resource.resourceId,
                                        localFilePath = file.absolutePath,
                                        downloadProgress = progress,
                                        status = DownloadStatus.DOWNLOADING.name,
                                        downloadedAt = 0L
                                    )
                                )
                                lastProgress = progress
                            }
                            bytes = input.read(buffer)
                        }
                        
                        output.flush()
                        output.close()
                        input.close()
                        
                        dao.insertDownload(
                            DownloadEntity(
                                resourceId = resource.resourceId,
                                localFilePath = file.absolutePath,
                                downloadProgress = 100,
                                status = DownloadStatus.DOWNLOADED.name,
                                downloadedAt = System.currentTimeMillis()
                            )
                        )
                    }
                } catch (e: Exception) {
                    dao.insertDownload(
                        DownloadEntity(
                            resourceId = resource.resourceId,
                            localFilePath = null,
                            downloadProgress = 0,
                            status = DownloadStatus.FAILED.name,
                            downloadedAt = 0L
                        )
                    )
                } finally {
                    activeDownloads.remove(resource.resourceId)
                }
            }
            
            activeDownloads[resource.resourceId] = job
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun pauseDownload(resourceId: String): Result<Unit> {
        activeDownloads[resourceId]?.cancel()
        activeDownloads.remove(resourceId)
        
        val down = dao.getDownload(resourceId)
        if (down != null) {
            dao.insertDownload(down.copy(status = DownloadStatus.PAUSED.name))
        }
        
        return Result.success(Unit)
    }

    override suspend fun resumeDownload(resourceId: String): Result<Unit> {
        val resource = dao.getResourceById(resourceId) ?: return Result.failure(Exception("Not found"))
        val down = dao.getDownload(resourceId) ?: return Result.failure(Exception("Not found"))
        
        return downloadResource(resource.toDomain(downloadProgress = down.downloadProgress))
    }

    override suspend fun cancelDownload(resourceId: String): Result<Unit> {
        activeDownloads[resourceId]?.cancel()
        activeDownloads.remove(resourceId)
        
        val down = dao.getDownload(resourceId)
        if (down != null) {
            down.localFilePath?.let { File(it).delete() }
            dao.deleteDownload(resourceId)
        }
        
        return Result.success(Unit)
    }

    override suspend fun deleteDownloadedFile(resourceId: String): Result<Unit> {
        return cancelDownload(resourceId)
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
