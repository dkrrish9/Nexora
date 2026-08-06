package com.example.nexora.features.notifications.data.repository

import com.example.nexora.features.notifications.domain.model.Notification
import com.example.nexora.features.notifications.domain.repository.NotificationsRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationsRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : NotificationsRepository {

    override fun observeUnreadCount(userId: String): Flow<Int> = callbackFlow {
        val listener = firestore.collection("users").document(userId)
            .collection("notifications")
            .whereEqualTo("isRead", false)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.size())
                }
            }
        awaitClose { listener.remove() }
    }

    override fun observeNotifications(userId: String): Flow<List<Notification>> = callbackFlow {
        val listener = firestore.collection("users").document(userId)
            .collection("notifications")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val notifications = snapshot.documents.mapNotNull { it.toObject(Notification::class.java) }
                    trySend(notifications)
                }
            }
        awaitClose { listener.remove() }
    }

    override suspend fun markAsRead(userId: String, notificationId: String): Result<Unit> {
        return try {
            firestore.collection("users").document(userId)
                .collection("notifications").document(notificationId)
                .update("isRead", true).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun markAllAsRead(userId: String): Result<Unit> {
        return try {
            val unreadDocs = firestore.collection("users").document(userId)
                .collection("notifications")
                .whereEqualTo("isRead", false)
                .get().await()
            
            val batch = firestore.batch()
            for (doc in unreadDocs.documents) {
                batch.update(doc.reference, "isRead", true)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteNotification(userId: String, notificationId: String): Result<Unit> {
        return try {
            firestore.collection("users").document(userId)
                .collection("notifications").document(notificationId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sendNotification(notification: Notification): Result<Unit> {
        return try {
            val prefSnap = firestore.collection("users").document(notification.recipientId)
                .collection("settings").document("notifications").get().await()

            if (prefSnap != null && prefSnap.exists()) {
                val cat = notification.category
                val isAllowed = when (cat) {
                    com.example.nexora.features.notifications.domain.model.NotificationCategory.ACADEMIC ->
                        prefSnap.getBoolean("assignments") ?: true
                    com.example.nexora.features.notifications.domain.model.NotificationCategory.EVENT ->
                        prefSnap.getBoolean("events") ?: true
                    com.example.nexora.features.notifications.domain.model.NotificationCategory.CLUB ->
                        prefSnap.getBoolean("clubs") ?: true
                    com.example.nexora.features.notifications.domain.model.NotificationCategory.COMMUNITY ->
                        prefSnap.getBoolean("community") ?: true
                    com.example.nexora.features.notifications.domain.model.NotificationCategory.PLACEMENT ->
                        prefSnap.getBoolean("placement") ?: true
                    com.example.nexora.features.notifications.domain.model.NotificationCategory.MESS ->
                        prefSnap.getBoolean("generalAnnouncements") ?: true
                    else -> true
                }
                if (!isAllowed) {
                    // Suppress notification as requested by user preference
                    return Result.success(Unit)
                }
            }

            val notificationsRef = firestore.collection("users").document(notification.recipientId)
                .collection("notifications")

            // Group only if it's a COMMUNITY notification
            if (notification.category == com.example.nexora.features.notifications.domain.model.NotificationCategory.COMMUNITY) {
                // e.g. same type, same targetId, and it is currently unread
                val existingQuery = notificationsRef
                    .whereEqualTo("type", notification.type.name)
                    .whereEqualTo("targetId", notification.targetId)
                    .whereEqualTo("isRead", false)
                    .get().await()

                if (!existingQuery.isEmpty) {
                    // Group with the existing notification
                    val existingDoc = existingQuery.documents.first()
                    val existingNotification = existingDoc.toObject(Notification::class.java)
                    
                    if (existingNotification != null) {
                        val newSenderIds = (existingNotification.senderIds + notification.senderIds).distinct()
                        val newSenderNames = (existingNotification.senderNames + notification.senderNames).distinct()
                        
                        val updatedNotification = existingNotification.copy(
                            senderIds = newSenderIds,
                            senderNames = newSenderNames,
                            sender = notification.sender, // Update with the latest sender
                            createdAt = System.currentTimeMillis(), // bump createdAt
                            timestamp = System.currentTimeMillis() // bump legacy timestamp
                        )
                        existingDoc.reference.set(updatedNotification).await()
                        return Result.success(Unit)
                    }
                }
            }

            // Otherwise, create a new one
            val id = if (notification.id.isBlank()) UUID.randomUUID().toString() else notification.id
            val newNotification = notification.copy(id = id)
            notificationsRef.document(id).set(newNotification).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
