package com.example.nexora.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingSyncDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAction(action: PendingSyncEntity)

    @Query("SELECT * FROM pending_sync_actions ORDER BY createdAt ASC")
    fun observePendingActions(): Flow<List<PendingSyncEntity>>

    @Query("SELECT * FROM pending_sync_actions ORDER BY createdAt ASC")
    suspend fun getPendingActions(): List<PendingSyncEntity>

    @Delete
    suspend fun deleteAction(action: PendingSyncEntity)

    @Query("DELETE FROM pending_sync_actions WHERE id = :id")
    suspend fun deleteActionById(id: String)

    @Query("SELECT COUNT(*) FROM pending_sync_actions")
    fun getPendingActionsCountFlow(): Flow<Int>

    @Query("SELECT COUNT(*) FROM pending_sync_actions")
    suspend fun getPendingActionsCount(): Int
}
