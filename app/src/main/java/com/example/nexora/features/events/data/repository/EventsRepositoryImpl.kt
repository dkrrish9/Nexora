package com.example.nexora.features.events.data.repository

import com.example.nexora.features.events.data.local.dao.EventsDao
import com.example.nexora.features.events.data.mapper.toDomain
import com.example.nexora.features.events.data.mapper.toEntity
import com.example.nexora.features.events.data.remote.FirestoreEventsDataSource
import com.example.nexora.features.events.domain.model.Event
import com.example.nexora.features.events.domain.model.EventRegistration
import com.example.nexora.features.events.domain.repository.EventsRepository
import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.WorkManager
import com.example.nexora.data.local.PendingSyncDao
import com.example.nexora.data.local.PendingSyncEntity
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: EventsDao,
    private val remoteDataSource: FirestoreEventsDataSource,
    private val pendingSyncDao: PendingSyncDao
) : EventsRepository {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private suspend inline fun <reified T> queueAction(actionType: String, data: T) {
        val serialized = moshi.adapter(T::class.java).toJson(data)
        pendingSyncDao.insertAction(
            PendingSyncEntity(
                actionType = actionType,
                serializedData = serialized
            )
        )
        triggerImmediateSync()
    }

    private suspend fun queueMapAction(actionType: String, map: Map<String, String>) {
        val type = com.squareup.moshi.Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
        val serialized = moshi.adapter<Map<String, String>>(type).toJson(map)
        pendingSyncDao.insertAction(
            PendingSyncEntity(
                actionType = actionType,
                serializedData = serialized
            )
        )
        triggerImmediateSync()
    }

    private fun triggerImmediateSync() {
        try {
            val workManager = WorkManager.getInstance(context)
            val oneTimeRequest = androidx.work.OneTimeWorkRequestBuilder<com.example.nexora.core.sync.SyncWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            workManager.enqueue(oneTimeRequest)
        } catch (e: Exception) {
            Log.e("EventsRepository", "Failed to trigger WorkManager", e)
        }
    }
    
    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        scope.launch {
            remoteDataSource.observeEvents()
                .retryWhen { cause, _ -> 
                    android.util.Log.e("EventsRepository", "Failed to observe events, retrying in 5s", cause)
                    delay(5000)
                    true
                }
                .collect { events ->
                    dao.updateEvents(events.map { it.toEntity() })
                }
        }
    }

    override fun observeEvents(): Flow<List<Event>> {
        return dao.observeEvents().map { list -> list.map { it.toDomain() } }
    }

    override fun observeSavedEventIds(): Flow<List<String>> {
        return dao.observeSavedEventIds()
    }

    override suspend fun getEventById(eventId: String): Result<Event> {
        return try {
            val local = dao.getEventById(eventId)
            if (local != null) {
                Result.success(local.toDomain())
            } else {
                val remote = remoteDataSource.getEventById(eventId)
                if (remote != null) {
                    dao.insertEvents(listOf(remote.toEntity()))
                    Result.success(remote)
                } else {
                    Result.failure(Exception("Event not found"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSavedEvents(): Result<List<Event>> {
        return try {
            val events = dao.getSavedEvents().map { it.toDomain() }
            Result.success(events)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun toggleSavedEvent(eventId: String): Result<Unit> {
        return try {
            dao.toggleSavedEvent(eventId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createEvent(event: Event): Result<Unit> {
        return try {
            remoteDataSource.createEvent(event)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateEvent(event: Event): Result<Unit> {
        return try {
            remoteDataSource.updateEvent(event)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteEvent(eventId: String): Result<Unit> {
        return try {
            remoteDataSource.deleteEvent(eventId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun registerForEvent(registration: EventRegistration): Result<Unit> {
        return try {
            val local = dao.getEventById(registration.eventId)
            if (local != null) {
                val updated = local.copy(registeredCount = local.registeredCount + 1)
                dao.insertEvents(listOf(updated))
            }
            queueAction("REGISTER_EVENT", registration)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cancelRegistration(eventId: String, studentId: String): Result<Unit> {
        return try {
            val local = dao.getEventById(eventId)
            if (local != null) {
                val updated = local.copy(registeredCount = maxOf(0, local.registeredCount - 1))
                dao.insertEvents(listOf(updated))
            }
            // Enqueue cancel request in SyncWorker
            queueMapAction("CANCEL_REGISTRATION", mapOf("eventId" to eventId, "studentId" to studentId))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun checkIsRegistered(eventId: String, studentId: String): Result<Boolean> {
        return try {
            val isRegistered = remoteDataSource.checkIsRegistered(eventId, studentId)
            Result.success(isRegistered)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getEventRegistrations(eventId: String): Result<List<EventRegistration>> {
        return try {
            val registrations = remoteDataSource.getEventRegistrations(eventId)
            Result.success(registrations)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
