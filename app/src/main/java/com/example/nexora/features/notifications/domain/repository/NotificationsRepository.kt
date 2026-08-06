package com.example.nexora.features.notifications.domain.repository

import com.example.nexora.features.notifications.domain.model.Notification
import kotlinx.coroutines.flow.Flow

interface NotificationsRepository {
    fun observeUnreadCount(userId: String): Flow<Int>
    fun observeNotifications(userId: String): Flow<List<Notification>>
    suspend fun markAsRead(userId: String, notificationId: String): Result<Unit>
    suspend fun markAllAsRead(userId: String): Result<Unit>
    suspend fun deleteNotification(userId: String, notificationId: String): Result<Unit>
    suspend fun sendNotification(notification: Notification): Result<Unit>
}
