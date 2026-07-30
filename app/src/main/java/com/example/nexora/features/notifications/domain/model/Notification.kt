package com.example.nexora.features.notifications.domain.model

import com.google.firebase.firestore.PropertyName

enum class NotificationType {
    LIKE,
    COMMENT,
    MENTION,
    TEAM_APPLY,
    TEAM_STATUS,
    CLAIM_REQUEST,
    CLAIM_STATUS,
    MARKETPLACE_INTEREST,
    MARKETPLACE_SOLD,
    CLUB_APPLICATION,
    CLUB_APPLICATION_STATUS,
    CLUB_ROLE_UPDATE,
    CLUB_ANNOUNCEMENT,
    ACADEMIC_ASSIGNMENT,
    ACADEMIC_WARNING,
    ACADEMIC_GRADE,
    SYSTEM,
    CLASS_REMINDER,
    DEADLINE,
    MODERATION
}

enum class TargetType {
    DISCUSSION,
    LOST_FOUND,
    TEAM,
    MARKETPLACE,
    CLUB,
    ACADEMICS,
    EVENT,
    SYSTEM,
    CLASS
}

enum class NotificationCategory {
    ACADEMIC, COMMUNITY, EVENT, CLUB, PLACEMENT, MESS, RESOURCE, SYSTEM
}

enum class DeliveryType {
    IN_APP, PUSH, BOTH
}

enum class NotificationPriority {
    LOW, DEFAULT, HIGH, MAX
}

data class NotificationSender(
    val id: String = "",
    val name: String = "",
    val avatarUrl: String? = null
)

data class Notification(
    val id: String = "",
    val recipientId: String = "",
    val title: String = "",
    val message: String = "",
    val category: NotificationCategory = NotificationCategory.SYSTEM,
    val priority: NotificationPriority = NotificationPriority.DEFAULT,
    val deliveryType: DeliveryType = DeliveryType.IN_APP,
    val targetId: String = "",
    val targetType: TargetType = TargetType.SYSTEM,
    val actionRoute: String? = null,
    val sender: NotificationSender? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val readAt: Long? = null,
    @get:PropertyName("isRead") @set:PropertyName("isRead") var isRead: Boolean = false,
    
    // Legacy fields for backward compatibility
    val senderIds: List<String> = emptyList(),
    val senderNames: List<String> = emptyList(),
    val type: NotificationType = NotificationType.SYSTEM,
    val timestamp: Long = 0L,
    val actionableUrl: String? = null
)
