package com.example.nexora.features.events.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.nexora.features.events.data.local.entities.EventEntity
import com.example.nexora.features.events.data.local.entities.EventRegistrationEntity
import com.example.nexora.features.events.data.local.entities.SavedEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EventsDao {
    @Query("SELECT * FROM events ORDER BY date ASC, startTime ASC")
    fun observeEvents(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE eventId = :eventId")
    suspend fun getEventById(eventId: String): EventEntity?

    @Query("SELECT * FROM events INNER JOIN saved_events ON events.eventId = saved_events.eventId ORDER BY saved_events.savedAt DESC")
    suspend fun getSavedEvents(): List<EventEntity>

    @Query("SELECT eventId FROM saved_events")
    fun observeSavedEventIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<EventEntity>)

    @Query("DELETE FROM events")
    suspend fun clearEvents()

    @Transaction
    suspend fun updateEvents(events: List<EventEntity>) {
        clearEvents()
        insertEvents(events)
    }

    @Query("SELECT * FROM saved_events WHERE eventId = :eventId")
    suspend fun getSavedEvent(eventId: String): SavedEventEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedEvent(savedEvent: SavedEventEntity)

    @Query("DELETE FROM saved_events WHERE eventId = :eventId")
    suspend fun deleteSavedEvent(eventId: String)

    @Transaction
    suspend fun toggleSavedEvent(eventId: String) {
        val existing = getSavedEvent(eventId)
        if (existing != null) {
            deleteSavedEvent(eventId)
        } else {
            insertSavedEvent(SavedEventEntity(eventId, System.currentTimeMillis()))
        }
    }
}
