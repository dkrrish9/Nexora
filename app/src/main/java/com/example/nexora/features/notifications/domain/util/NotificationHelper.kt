package com.example.nexora.features.notifications.domain.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.nexora.MainActivity
import com.example.nexora.R
import com.example.nexora.features.notifications.domain.model.Notification
import com.example.nexora.features.notifications.domain.model.NotificationType
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        const val CHANNEL_ID_ACADEMIC = "channel_academic_v2"
        const val CHANNEL_ID_SOCIAL = "channel_social"
        const val CHANNEL_ID_SYSTEM = "channel_system"
        const val CHANNEL_ID_MARKETPLACE = "channel_marketplace"
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Academic Channel (High Priority - Classes, Events)
            val academicChannel = NotificationChannel(
                CHANNEL_ID_ACADEMIC,
                "Academic Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for classes and deadlines"
                enableLights(true)
                lightColor = Color.BLUE
                enableVibration(true)
            }

            // Social Channel (Default Priority - Likes, Comments)
            val socialChannel = NotificationChannel(
                CHANNEL_ID_SOCIAL,
                "Social Interactions",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Likes, comments, and team applications"
            }

            // Marketplace Channel (Default Priority)
            val marketplaceChannel = NotificationChannel(
                CHANNEL_ID_MARKETPLACE,
                "Marketplace & Lost/Found",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Updates on listings and claims"
            }

            // System Channel (Low Priority)
            val systemChannel = NotificationChannel(
                CHANNEL_ID_SYSTEM,
                "System Notifications",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "General app updates and moderation alerts"
            }

            notificationManager.createNotificationChannels(
                listOf(academicChannel, socialChannel, marketplaceChannel, systemChannel)
            )
        }
    }

    fun showNotification(notification: Notification) {
        val channelId = getChannelForType(notification.type)
        
        // Ensure proper routing when clicking the notification
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("targetId", notification.targetId)
            putExtra("targetType", notification.targetType.name)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            notification.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = getNotificationTitle(notification)

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with a specific app notification icon if available
            .setContentTitle(title)
            .setContentText(notification.message)
            .setPriority(getPriorityForChannel(channelId))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            // Check POST_NOTIFICATIONS permission for Android 13+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (androidx.core.content.ContextCompat.checkSelfPermission(
                        context,
                        android.Manifest.permission.POST_NOTIFICATIONS
                    ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                ) {
                    return
                }
            }
            // Use hashcode of ID to generate unique integer for notification ID
            notify(notification.id.hashCode(), builder.build())
        }
    }

    private fun getChannelForType(type: NotificationType): String {
        return when (type) {
            NotificationType.CLASS_REMINDER, 
            NotificationType.DEADLINE,
            NotificationType.ACADEMIC_ASSIGNMENT,
            NotificationType.ACADEMIC_WARNING,
            NotificationType.ACADEMIC_GRADE -> CHANNEL_ID_ACADEMIC
            
            NotificationType.LIKE, 
            NotificationType.COMMENT,
            NotificationType.MENTION,
            NotificationType.TEAM_APPLY,
            NotificationType.TEAM_STATUS -> CHANNEL_ID_SOCIAL
            
            NotificationType.CLAIM_REQUEST, 
            NotificationType.CLAIM_STATUS,
            NotificationType.MARKETPLACE_INTEREST,
            NotificationType.MARKETPLACE_SOLD -> CHANNEL_ID_MARKETPLACE
            
            NotificationType.SYSTEM, 
            NotificationType.MODERATION,
            NotificationType.CLUB_APPLICATION,
            NotificationType.CLUB_APPLICATION_STATUS,
            NotificationType.CLUB_ROLE_UPDATE,
            NotificationType.CLUB_ANNOUNCEMENT -> CHANNEL_ID_SYSTEM
        }
    }

    private fun getPriorityForChannel(channelId: String): Int {
        return when (channelId) {
            CHANNEL_ID_ACADEMIC -> NotificationCompat.PRIORITY_HIGH
            CHANNEL_ID_SYSTEM -> NotificationCompat.PRIORITY_LOW
            else -> NotificationCompat.PRIORITY_DEFAULT
        }
    }

    private fun getNotificationTitle(notification: Notification): String {
        val senderText = when (notification.senderNames.size) {
            0 -> "System"
            1 -> notification.senderNames[0]
            2 -> "${notification.senderNames[0]} and 1 other"
            else -> "${notification.senderNames[0]} and ${notification.senderNames.size - 1} others"
        }

        return when (notification.type) {
            NotificationType.LIKE -> "$senderText liked your post"
            NotificationType.COMMENT -> "$senderText commented on your post"
            NotificationType.MENTION -> "$senderText mentioned you"
            NotificationType.CLASS_REMINDER -> "Class Reminder"
            NotificationType.DEADLINE, NotificationType.ACADEMIC_ASSIGNMENT -> "Upcoming Deadline"
            NotificationType.ACADEMIC_WARNING -> "Academic Warning"
            NotificationType.ACADEMIC_GRADE -> "Grade Updated"
            NotificationType.TEAM_APPLY -> "$senderText applied to your team"
            NotificationType.TEAM_STATUS -> "Team Status Update"
            NotificationType.CLAIM_REQUEST -> "$senderText claimed your item"
            NotificationType.CLAIM_STATUS -> "Claim Status Update"
            NotificationType.MARKETPLACE_INTEREST -> "$senderText is interested in your listing"
            NotificationType.MARKETPLACE_SOLD -> "Item Sold"
            NotificationType.CLUB_APPLICATION -> "Club Application Submitted"
            NotificationType.CLUB_APPLICATION_STATUS -> "Club Application Updated"
            NotificationType.CLUB_ROLE_UPDATE -> "Club Role Updated"
            NotificationType.CLUB_ANNOUNCEMENT -> "New Club Announcement"
            NotificationType.SYSTEM, NotificationType.MODERATION -> "System Update"
        }
    }
}
