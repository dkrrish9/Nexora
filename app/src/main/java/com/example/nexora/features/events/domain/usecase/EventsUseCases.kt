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
    private val repository: EventsRepository,
    private val getLoggedInUserUseCase: com.example.nexora.domain.usecase.GetLoggedInUserUseCase
) {
    suspend operator fun invoke(eventId: String): Result<Unit> {
        val user = getLoggedInUserUseCase() ?: return Result.failure(Exception("User not authenticated"))
        val isSuperAdmin = user.roles.any {
            it.equals("Developer", ignoreCase = true) ||
            it.equals("SuperAdmin", ignoreCase = true) ||
            it.equals("super_admin", ignoreCase = true) ||
            it.equals("senior_event_manager", ignoreCase = true) ||
            it.equals("Senior Event Manager", ignoreCase = true) ||
            it.equals("event_manager", ignoreCase = true) ||
            it.equals("Event Manager", ignoreCase = true)
        }
        if (!isSuperAdmin) {
            val eventRes = repository.getEventById(eventId)
            if (eventRes.isSuccess) {
                val event = eventRes.getOrNull()
                if (event != null && event.createdBy.isNotBlank() && event.createdBy != user.uid) {
                    return Result.failure(Exception("Permission denied: Event Managers can only manage their own events"))
                }
            }
        }
        return repository.deleteEvent(eventId)
    }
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
    private val repository: EventsRepository,
    private val getLoggedInUserUseCase: com.example.nexora.domain.usecase.GetLoggedInUserUseCase
) {
    suspend operator fun invoke(event: Event): Result<Unit> {
        val user = getLoggedInUserUseCase() ?: return Result.failure(Exception("User not authenticated"))
        val isSuperAdmin = user.roles.any {
            it.equals("Developer", ignoreCase = true) ||
            it.equals("SuperAdmin", ignoreCase = true) ||
            it.equals("super_admin", ignoreCase = true) ||
            it.equals("senior_event_manager", ignoreCase = true) ||
            it.equals("Senior Event Manager", ignoreCase = true) ||
            it.equals("event_manager", ignoreCase = true) ||
            it.equals("Event Manager", ignoreCase = true)
        }
        if (!isSuperAdmin && event.createdBy.isNotBlank() && event.createdBy != user.uid) {
            return Result.failure(Exception("Permission denied: Event Managers can only manage their own events"))
        }
        return repository.updateEvent(event)
    }
}
