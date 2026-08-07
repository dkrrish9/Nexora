package com.example.nexora.features.events.data.mapper

import com.example.nexora.features.events.data.local.entities.EventEntity
import com.example.nexora.features.events.domain.model.Event
import com.example.nexora.features.events.domain.model.EventCategory

fun EventEntity.toDomain(): Event {
    val categoryEnum = try {
        EventCategory.valueOf(category)
    } catch (e: Exception) {
        EventCategory.OTHER
    }
    return Event(
        eventId = eventId,
        title = title,
        description = description,
        category = categoryEnum,
        bannerUrl = bannerUrl,
        organizer = organizer,
        conductingClub = conductingClub,
        organizerRole = organizerRole,
        venue = venue,
        startDate = startDate,
        endDate = endDate,
        startTime = startTime,
        endTime = endTime,
        registrationDeadline = registrationDeadline,
        maxParticipants = maxParticipants,
        registeredCount = registeredCount,
        contactName = contactName,
        contactEmail = contactEmail,
        eligibility = eligibility,
        rules = rules,
        createdBy = createdBy,
        createdAt = createdAt,
        updatedAt = updatedAt,
        isRegistrationClosed = isRegistrationClosed,
        isEventEnded = isEventEnded
    )
}

fun Event.toEntity(): EventEntity {
    return EventEntity(
        eventId = eventId,
        title = title,
        description = description,
        category = category.name,
        bannerUrl = bannerUrl,
        organizer = organizer,
        conductingClub = conductingClub,
        organizerRole = organizerRole,
        venue = venue,
        startDate = startDate,
        endDate = endDate,
        startTime = startTime,
        endTime = endTime,
        registrationDeadline = registrationDeadline,
        maxParticipants = maxParticipants,
        registeredCount = registeredCount,
        contactName = contactName,
        contactEmail = contactEmail,
        eligibility = eligibility,
        rules = rules,
        createdBy = createdBy,
        createdAt = createdAt,
        updatedAt = updatedAt,
        isRegistrationClosed = isRegistrationClosed,
        isEventEnded = isEventEnded
    )
}
