package com.example.nexora.features.notifications.domain.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.nexora.features.notifications.domain.model.Notification
import com.example.nexora.features.notifications.domain.model.NotificationType
import com.example.nexora.features.notifications.domain.model.TargetType
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class NotificationReceiver : BroadcastReceiver() {

    @Inject
    lateinit var notificationHelper: NotificationHelper

    @Inject
    lateinit var notificationsRepository: com.example.nexora.features.notifications.domain.repository.NotificationsRepository

    @Inject
    lateinit var auth: com.google.firebase.auth.FirebaseAuth

    override fun onReceive(context: Context?, intent: Intent?) {
        super.onReceive(context, intent)
        if (context == null || intent == null) return

        val id = intent.getStringExtra("NOTIFICATION_ID") ?: return
        val typeStr = intent.getStringExtra("NOTIFICATION_TYPE") ?: return
        val message = intent.getStringExtra("NOTIFICATION_MESSAGE") ?: return
        val targetId = intent.getStringExtra("NOTIFICATION_TARGET_ID") ?: return
        val targetTypeStr = intent.getStringExtra("NOTIFICATION_TARGET_TYPE") ?: return
        val senderNames = intent.getStringArrayListExtra("NOTIFICATION_SENDER_NAMES") ?: arrayListOf()

        val categoryStr = intent.getStringExtra("NOTIFICATION_CATEGORY") ?: com.example.nexora.features.notifications.domain.model.NotificationCategory.SYSTEM.name
        val deliveryTypeStr = intent.getStringExtra("NOTIFICATION_DELIVERY_TYPE") ?: com.example.nexora.features.notifications.domain.model.DeliveryType.PUSH.name
        val priorityStr = intent.getStringExtra("NOTIFICATION_PRIORITY") ?: com.example.nexora.features.notifications.domain.model.NotificationPriority.DEFAULT.name
        val actionRoute = intent.getStringExtra("NOTIFICATION_ACTION_ROUTE")
        val title = intent.getStringExtra("NOTIFICATION_TITLE") ?: ""

        val deliveryType = com.example.nexora.features.notifications.domain.model.DeliveryType.valueOf(deliveryTypeStr)

        val notification = Notification(
            id = id,
            recipientId = auth.currentUser?.uid ?: "",
            title = title,
            message = message,
            category = com.example.nexora.features.notifications.domain.model.NotificationCategory.valueOf(categoryStr),
            priority = com.example.nexora.features.notifications.domain.model.NotificationPriority.valueOf(priorityStr),
            deliveryType = deliveryType,
            targetId = targetId,
            targetType = TargetType.valueOf(targetTypeStr),
            actionRoute = actionRoute,
            sender = com.example.nexora.features.notifications.domain.model.NotificationSender(id = "system", name = if (senderNames.isNotEmpty()) senderNames[0] else "System"),
            // Legacy fields
            senderIds = emptyList(),
            senderNames = senderNames,
            type = NotificationType.valueOf(typeStr),
            timestamp = System.currentTimeMillis()
        )

        notificationHelper.showNotification(notification)

        if (deliveryType == com.example.nexora.features.notifications.domain.model.DeliveryType.BOTH && notification.recipientId.isNotBlank()) {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                notificationsRepository.sendNotification(notification)
            }
        }
    }
}
