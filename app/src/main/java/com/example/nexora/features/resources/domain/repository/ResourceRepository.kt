package com.example.nexora.features.resources.domain.repository

import android.net.Uri
import com.example.nexora.features.resources.domain.model.Resource
import com.example.nexora.features.resources.domain.model.ResourceFilter
import com.example.nexora.features.resources.domain.model.ResourceSortOrder
import kotlinx.coroutines.flow.Flow

interface ResourceRepository {
    fun observeResources(
        branch: String, 
        semester: Int, 
        filter: ResourceFilter,
        sortOrder: ResourceSortOrder
    ): Flow<List<Resource>>
    
    fun searchResources(
        branch: String, 
        semester: Int, 
        query: String
    ): Flow<List<Resource>>
    
    suspend fun getResourceById(id: String): Resource?
    
    suspend fun uploadResource(resource: Resource, fileUri: Uri): Result<Unit>
    
    suspend fun deleteResource(id: String): Result<Unit>
    
    suspend fun toggleFavorite(id: String, isFavorite: Boolean): Result<Unit>
}
