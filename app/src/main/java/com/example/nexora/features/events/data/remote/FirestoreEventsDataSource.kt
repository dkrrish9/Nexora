package com.example.nexora.features.events.data.remote

import com.example.nexora.features.events.domain.model.Event
import com.example.nexora.features.events.domain.model.EventRegistration
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreEventsDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val eventsCollection = firestore.collection("events")

    fun observeEvents(): Flow<List<Event>> = callbackFlow {
        val listenerRegistration = eventsCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val events = snapshot.documents.mapNotNull { doc ->
                    try {
                        val categoryStr = doc.getString("category") ?: "OTHER"
                        Event(
                            eventId = doc.getString("eventId") ?: "",
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            category = com.example.nexora.features.events.domain.model.EventCategory.valueOf(categoryStr),
                            bannerUrl = doc.getString("bannerUrl") ?: "",
                            organizer = doc.getString("organizer") ?: "",
                    conductingClub = doc.getString("conductingClub") ?: "",
                            organizerRole = doc.getString("organizerRole") ?: "",
                            venue = doc.getString("venue") ?: "",
                            startDate = doc.getString("startDate") ?: "",
                            endDate = doc.getString("endDate") ?: "",
                            startTime = doc.getString("startTime") ?: "",
                            endTime = doc.getString("endTime") ?: "",
                            registrationDeadline = doc.getLong("registrationDeadline") ?: 0L,
                            maxParticipants = doc.getLong("maxParticipants")?.toInt() ?: -1,
                            registeredCount = doc.getLong("registeredCount")?.toInt() ?: 0,
                            contactName = doc.getString("contactName") ?: "",
                            contactEmail = doc.getString("contactEmail") ?: "",
                            eligibility = doc.getString("eligibility") ?: "",
                            rules = doc.getString("rules") ?: "",
                            createdBy = doc.getString("createdBy") ?: "",
                            createdAt = doc.getLong("createdAt") ?: 0L,
                            updatedAt = doc.getLong("updatedAt") ?: 0L,
                            isRegistrationClosed = doc.getBoolean("isRegistrationClosed") ?: false,
                            isEventEnded = doc.getBoolean("isEventEnded") ?: false
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
                trySend(events)
            }
        }
        awaitClose { listenerRegistration.remove() }
    }

    suspend fun getEventById(eventId: String): Event? {
        return try {
            val doc = eventsCollection.document(eventId).get().await()
            if (doc.exists()) {
                val categoryStr = doc.getString("category") ?: "OTHER"
                Event(
                    eventId = doc.getString("eventId") ?: "",
                    title = doc.getString("title") ?: "",
                    description = doc.getString("description") ?: "",
                    category = com.example.nexora.features.events.domain.model.EventCategory.valueOf(categoryStr),
                    bannerUrl = doc.getString("bannerUrl") ?: "",
                    organizer = doc.getString("organizer") ?: "",
                    conductingClub = doc.getString("conductingClub") ?: "",
                    organizerRole = doc.getString("organizerRole") ?: "",
                    venue = doc.getString("venue") ?: "",
                    startDate = doc.getString("startDate") ?: "",
                    endDate = doc.getString("endDate") ?: "",
                    startTime = doc.getString("startTime") ?: "",
                    endTime = doc.getString("endTime") ?: "",
                    registrationDeadline = doc.getLong("registrationDeadline") ?: 0L,
                    maxParticipants = doc.getLong("maxParticipants")?.toInt() ?: -1,
                    registeredCount = doc.getLong("registeredCount")?.toInt() ?: 0,
                    contactName = doc.getString("contactName") ?: "",
                    contactEmail = doc.getString("contactEmail") ?: "",
                    eligibility = doc.getString("eligibility") ?: "",
                    rules = doc.getString("rules") ?: "",
                    createdBy = doc.getString("createdBy") ?: "",
                    createdAt = doc.getLong("createdAt") ?: 0L,
                    updatedAt = doc.getLong("updatedAt") ?: 0L,
                    isRegistrationClosed = doc.getBoolean("isRegistrationClosed") ?: false,
                    isEventEnded = doc.getBoolean("isEventEnded") ?: false
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun createEvent(event: Event) {
        val data = hashMapOf(
            "eventId" to event.eventId,
            "title" to event.title,
            "description" to event.description,
            "category" to event.category.name,
            "bannerUrl" to event.bannerUrl,
            "organizer" to event.organizer,
            "conductingClub" to event.conductingClub,
            "organizerRole" to event.organizerRole,
            "venue" to event.venue,
            "startDate" to event.startDate,
            "endDate" to event.endDate,
            "startTime" to event.startTime,
            "endTime" to event.endTime,
            "registrationDeadline" to event.registrationDeadline,
            "maxParticipants" to event.maxParticipants,
            "registeredCount" to event.registeredCount,
            "contactName" to event.contactName,
            "contactEmail" to event.contactEmail,
            "eligibility" to event.eligibility,
            "rules" to event.rules,
            "createdBy" to event.createdBy,
            "createdAt" to event.createdAt,
            "updatedAt" to event.updatedAt,
            "isRegistrationClosed" to event.isRegistrationClosed,
            "isEventEnded" to event.isEventEnded
        )
        eventsCollection.document(event.eventId).set(data).await()
    }

    suspend fun updateEvent(event: Event) {
        createEvent(event) // Firestore set acts as upsert
    }

    suspend fun deleteEvent(eventId: String) {
        eventsCollection.document(eventId).delete().await()
    }

    suspend fun registerForEvent(registration: EventRegistration) {
        // Run in transaction to update registeredCount and add registration
        firestore.runTransaction { transaction ->
            val eventRef = eventsCollection.document(registration.eventId)
            val eventSnapshot = transaction.get(eventRef)
            
            if (!eventSnapshot.exists()) {
                throw Exception("Event does not exist")
            }
            
            val maxParticipants = eventSnapshot.getLong("maxParticipants")?.toInt() ?: -1
            val registeredCount = eventSnapshot.getLong("registeredCount")?.toInt() ?: 0
            
            if (maxParticipants != -1 && registeredCount >= maxParticipants) {
                throw Exception("Event is full")
            }
            
            // Check if already registered
            val regRef = firestore.collection("eventRegistrations")
                .document(registration.eventId)
                .collection("students")
                .document(registration.studentId)
                
            val regSnapshot = transaction.get(regRef)
            if (regSnapshot.exists()) {
                throw Exception("Already registered for this event")
            }
            
            // Increment count
            transaction.update(eventRef, "registeredCount", registeredCount + 1)
            
            // Add registration
            val regData = hashMapOf(
                "eventId" to registration.eventId,
                "studentId" to registration.studentId,
                "studentName" to registration.studentName,
                "rollNumber" to registration.rollNumber,
                "branch" to registration.branch,
                "year" to registration.year,
                "section" to registration.section,
                "registeredAt" to registration.registeredAt
            )
            transaction.set(regRef, regData)
            
        }.await()
    }

    suspend fun cancelRegistration(eventId: String, studentId: String) {
        firestore.runTransaction { transaction ->
            val eventRef = eventsCollection.document(eventId)
            val eventSnapshot = transaction.get(eventRef)
            
            val regRef = firestore.collection("eventRegistrations")
                .document(eventId)
                .collection("students")
                .document(studentId)
                
            val regSnapshot = transaction.get(regRef)
            if (!regSnapshot.exists()) {
                throw Exception("Registration not found")
            }
            
            if (eventSnapshot.exists()) {
                val registeredCount = eventSnapshot.getLong("registeredCount")?.toInt() ?: 0
                if (registeredCount > 0) {
                    transaction.update(eventRef, "registeredCount", registeredCount - 1)
                }
            }
            
            transaction.delete(regRef)
        }.await()
    }

    suspend fun checkIsRegistered(eventId: String, studentId: String): Boolean {
        return try {
            val doc = firestore.collection("eventRegistrations")
                .document(eventId)
                .collection("students")
                .document(studentId)
                .get().await()
            doc.exists()
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getEventRegistrations(eventId: String): List<EventRegistration> {
        val snapshot = firestore.collection("eventRegistrations")
            .document(eventId)
            .collection("students")
            .get().await()
            
        return snapshot.documents.mapNotNull { doc ->
            try {
                EventRegistration(
                    eventId = doc.getString("eventId") ?: "",
                    studentId = doc.getString("studentId") ?: "",
                    studentName = doc.getString("studentName") ?: "",
                    rollNumber = doc.getString("rollNumber") ?: "",
                    branch = doc.getString("branch") ?: "",
                    year = doc.getString("year") ?: "",
                    section = doc.getString("section") ?: "",
                    registeredAt = doc.getLong("registeredAt") ?: 0L,
                    additionalComments = doc.getString("additionalComments") ?: ""
                )
            } catch (e: Exception) {
                null
            }
        }
    }
}
