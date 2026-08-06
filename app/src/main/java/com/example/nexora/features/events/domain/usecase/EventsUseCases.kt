package com.example.nexora.features.events.domain.usecase

import com.example.nexora.features.events.domain.model.Event
import com.example.nexora.features.events.domain.model.EventRegistration
import com.example.nexora.features.events.domain.repository.EventsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveEventsUseCase @Inject constructor(
    private val repository: EventsRepository
) {
    operator fun invoke(): Flow<List<Event>> = repository.observeEvents()
}

class ObserveSavedEventIdsUseCase @Inject constructor(
    private val repository: EventsRepository
) {
    operator fun invoke(): Flow<List<String>> = repository.observeSavedEventIds()
}

class GetSavedEventsUseCase @Inject constructor(
    private val repository: EventsRepository
) {
    suspend operator fun invoke(): Result<List<Event>> = repository.getSavedEvents()
}

class ToggleSavedEventUseCase @Inject constructor(
    private val repository: EventsRepository
) {
    suspend operator fun invoke(eventId: String): Result<Unit> = repository.toggleSavedEvent(eventId)
}

class GetEventByIdUseCase @Inject constructor(
    private val repository: EventsRepository
) {
    suspend operator fun invoke(eventId: String): Result<Event> = repository.getEventById(eventId)
}

class CreateEventUseCase @Inject constructor(
    private val repository: EventsRepository
) {
    suspend operator fun invoke(event: Event): Result<Unit> = repository.createEvent(event)
}

class DeleteEventUseCase @Inject constructor(
    private val repository: EventsRepository
) {
    suspend operator fun invoke(eventId: String): Result<Unit> = repository.deleteEvent(eventId)
}

class RegisterForEventUseCase @Inject constructor(
    private val repository: EventsRepository
) {
    suspend operator fun invoke(registration: EventRegistration): Result<Unit> = repository.registerForEvent(registration)
}

class CheckIsRegisteredUseCase @Inject constructor(
    private val repository: EventsRepository
) {
    suspend operator fun invoke(eventId: String, studentId: String): Result<Boolean> = repository.checkIsRegistered(eventId, studentId)
}

class GetEventRegistrationsUseCase @Inject constructor(
    private val repository: EventsRepository
) {
    suspend operator fun invoke(eventId: String): Result<List<EventRegistration>> = repository.getEventRegistrations(eventId)
}

class CancelRegistrationUseCase @Inject constructor(
    private val repository: EventsRepository
) {
    suspend operator fun invoke(eventId: String, studentId: String): Result<Unit> = repository.cancelRegistration(eventId, studentId)
}

class UpdateEventUseCase @Inject constructor(
    private val repository: EventsRepository
) {
    suspend operator fun invoke(event: Event): Result<Unit> = repository.updateEvent(event)
}
