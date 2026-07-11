package com.example.nexora.features.events.domain.repository

import com.example.nexora.features.events.domain.model.Event
import com.example.nexora.features.events.domain.model.EventRegistration
import kotlinx.coroutines.flow.Flow

interface EventsRepository {
    fun observeEvents(): Flow<List<Event>>
    fun observeSavedEventIds(): Flow<List<String>>
    
    suspend fun getEventById(eventId: String): Result<Event>
    suspend fun getSavedEvents(): Result<List<Event>>
    
    suspend fun toggleSavedEvent(eventId: String): Result<Unit>
    
    suspend fun createEvent(event: Event): Result<Unit>
    suspend fun updateEvent(event: Event): Result<Unit>
    suspend fun deleteEvent(eventId: String): Result<Unit>
    
    suspend fun registerForEvent(registration: EventRegistration): Result<Unit>
    suspend fun cancelRegistration(eventId: String, studentId: String): Result<Unit>
    suspend fun checkIsRegistered(eventId: String, studentId: String): Result<Boolean>
    
    suspend fun getEventRegistrations(eventId: String): Result<List<EventRegistration>>
}
