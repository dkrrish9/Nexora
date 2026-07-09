package com.example.nexora.features.resources.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ResourceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResources(resources: List<ResourceEntity>)

    @Query("DELETE FROM resources WHERE resourceId = :resourceId")
    suspend fun deleteResource(resourceId: String)

    @Query("SELECT * FROM resources WHERE resourceId = :resourceId")
    suspend fun getResourceById(resourceId: String): ResourceEntity?

    @Query("SELECT * FROM resources WHERE branch = :branch AND semester = :semester")
    fun observeAllResources(branch: String, semester: Int): Flow<List<ResourceEntity>>
    
    @Query("SELECT * FROM resources WHERE branch = :branch AND semester = :semester AND (title LIKE '%' || :query || '%' OR subject LIKE '%' || :query || '%' OR uploadedBy LIKE '%' || :query || '%')")
    fun searchResources(branch: String, semester: Int, query: String): Flow<List<ResourceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownload(download: DownloadEntity)

    @Query("SELECT * FROM downloads WHERE resourceId = :resourceId")
    suspend fun getDownload(resourceId: String): DownloadEntity?
    
    @Query("DELETE FROM downloads WHERE resourceId = :resourceId")
    suspend fun deleteDownload(resourceId: String)

    @Query("SELECT * FROM downloads")
    fun observeDownloads(): Flow<List<DownloadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE resourceId = :resourceId")
    suspend fun deleteFavorite(resourceId: String)

    @Query("SELECT * FROM favorites")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT * FROM favorites WHERE resourceId = :resourceId")
    suspend fun getFavorite(resourceId: String): FavoriteEntity?
    
    @Query("SELECT resources.* FROM resources INNER JOIN downloads ON resources.resourceId = downloads.resourceId")
    fun observeDownloadedResources(): Flow<List<ResourceEntity>>
}
