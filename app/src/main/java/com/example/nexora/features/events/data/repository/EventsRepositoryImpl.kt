package com.example.nexora.features.events.data.repository

import com.example.nexora.features.events.data.local.dao.EventsDao
import com.example.nexora.features.events.data.mapper.toDomain
import com.example.nexora.features.events.data.mapper.toEntity
import com.example.nexora.features.events.data.remote.FirestoreEventsDataSource
import com.example.nexora.features.events.domain.model.Event
import com.example.nexora.features.events.domain.model.EventRegistration
import com.example.nexora.features.events.domain.repository.EventsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventsRepositoryImpl @Inject constructor(
    private val dao: EventsDao,
    private val remoteDataSource: FirestoreEventsDataSource
) : EventsRepository {

    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        scope.launch {
            remoteDataSource.observeEvents().collect { events ->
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
            remoteDataSource.registerForEvent(registration)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cancelRegistration(eventId: String, studentId: String): Result<Unit> {
        return try {
            remoteDataSource.cancelRegistration(eventId, studentId)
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
