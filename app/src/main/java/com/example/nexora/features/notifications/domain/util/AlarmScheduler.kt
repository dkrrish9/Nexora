package com.example.nexora.features.notifications.domain.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.nexora.features.notifications.domain.model.Notification
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleNotification(notification: Notification, triggerTimeMillis: Long) {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra("NOTIFICATION_ID", notification.id)
            putExtra("NOTIFICATION_TYPE", notification.type.name)
            putExtra("NOTIFICATION_MESSAGE", notification.message)
            putExtra("NOTIFICATION_TARGET_ID", notification.targetId)
            putExtra("NOTIFICATION_TARGET_TYPE", notification.targetType.name)
            putStringArrayListExtra("NOTIFICATION_SENDER_NAMES", ArrayList(notification.senderNames))
            putExtra("NOTIFICATION_CATEGORY", notification.category.name)
            putExtra("NOTIFICATION_DELIVERY_TYPE", notification.deliveryType.name)
            putExtra("NOTIFICATION_PRIORITY", notification.priority.name)
            putExtra("NOTIFICATION_ACTION_ROUTE", notification.actionRoute)
            putExtra("NOTIFICATION_TITLE", notification.title)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notification.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // For API 31+, we need to check if we can schedule exact alarms
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTimeMillis,
                    pendingIntent
                )
            } else {
                // Fallback to inexact alarm if permission is missing
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTimeMillis,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTimeMillis,
                pendingIntent
            )
        }
    }

    fun cancelNotification(notificationId: String) {
        val intent = Intent(context, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
