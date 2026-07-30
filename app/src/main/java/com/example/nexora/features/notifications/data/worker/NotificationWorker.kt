package com.example.nexora.features.notifications.data.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.nexora.features.notifications.domain.repository.NotificationsRepository
import com.example.nexora.features.notifications.domain.util.NotificationHelper
import com.google.firebase.auth.FirebaseAuth
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await

@HiltWorker
class NotificationWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val notificationsRepository: NotificationsRepository,
    private val notificationHelper: NotificationHelper,
    private val auth: FirebaseAuth
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val currentUserId = auth.currentUser?.uid ?: return Result.success()
        
        return try {
            // Get the list of notifications
            val notifications = notificationsRepository.observeNotifications(currentUserId).first()
            
            // We want to alert the user for notifications that are:
            // 1. Unread
            // 2. Happened since the last time this worker ran (roughly 15 mins)
            val unread = notifications.filter { !it.isRead }
            
            // Assuming this worker is scheduled every 15 minutes, we add a small buffer (e.g. 20 mins)
            val twentyMinsAgo = System.currentTimeMillis() - 20 * 60 * 1000L
            val newUnread = unread.filter { 
                val time = if (it.timestamp > 0L) it.timestamp else it.createdAt
                time > twentyMinsAgo 
            }

            for (notif in newUnread) {
                if (notif.deliveryType == com.example.nexora.features.notifications.domain.model.DeliveryType.PUSH || 
                    notif.deliveryType == com.example.nexora.features.notifications.domain.model.DeliveryType.BOTH) {
                    notificationHelper.showNotification(notif)
                }
            }
            
            Result.success()
        } catch (e: Exception) {
            Log.e("NotificationWorker", "Error fetching notifications", e)
            Result.retry()
        }
    }
}
