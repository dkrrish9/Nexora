package com.example.nexora.features.resources.domain.repository

import com.example.nexora.features.resources.domain.model.Resource
import kotlinx.coroutines.flow.Flow

interface DownloadRepository {
    suspend fun downloadResource(resource: Resource): Result<Unit>
    
    suspend fun pauseDownload(resourceId: String): Result<Unit>
    
    suspend fun resumeDownload(resourceId: String): Result<Unit>
    
    suspend fun cancelDownload(resourceId: String): Result<Unit>
    
    suspend fun deleteDownloadedFile(resourceId: String): Result<Unit>
    
    fun observeDownloads(): Flow<List<Resource>>
}
