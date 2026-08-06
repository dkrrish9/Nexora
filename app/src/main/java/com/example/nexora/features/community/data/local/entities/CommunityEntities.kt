package com.example.nexora.features.community.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "discussions")
data class DiscussionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val authorId: String,
    val authorName: String,
    val authorReputation: Int,
    val authorAvatarUrl: String,
    val category: String,
    val timestamp: Long,
    val upvotes: Int,
    val likedBy: List<String>,
    val isPinned: Boolean,
    val isLocked: Boolean,
    val tags: List<String>,
    val imageUrl: String,
    val pdfUrl: String,
    val pollOptions: List<String>,
    val pollVotesJson: String, // Stringified list of votes (e.g. choice index to list of userIds)
    val viewCount: Int,
    val viewedBy: List<String>,
    val repliesCount: Int,
    val reportedBy: List<String>
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey val id: String,
    val discussionId: String,
    val parentId: String?, // Null if top-level
    val content: String,
    val authorId: String,
    val authorName: String,
    val timestamp: Long,
    val upvotes: Int,
    val likedBy: List<String>,
    val reportedBy: List<String>
)

@Entity(tableName = "lost_found")
data class LostFoundEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val location: String,
    val date: String,
    val category: String,
    val isLost: Boolean,
    val contactDetails: String,
    val status: String, // ACTIVE, CLAIMED, RESOLVED
    val reporterId: String,
    val reporterName: String,
    val claimRequestsJson: String, // Serialized claim requests (UID, message, timestamp, status)
    val timestamp: Long
)

@Entity(tableName = "teams")
data class TeamEntity(
    @PrimaryKey val id: String,
    val projectName: String,
    val description: String,
    val hackathonName: String?,
    val requiredRoles: List<String>,
    val requiredSkills: List<String>,
    val maxMembers: Int,
    val deadline: Long,
    val contact: String,
    val leaderId: String,
    val leaderName: String,
    val memberIds: List<String>,
    val memberNames: List<String>,
    val applicantsJson: String, // Serialized applications (userId, userName, role, message, status)
    val timestamp: Long,
    val isClosed: Boolean
)

@Entity(tableName = "marketplace")
data class MarketplaceEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val imageUrls: List<String>,
    val price: Double,
    val category: String,
    val condition: String, // NEW, LIKE_NEW, GOOD, FAIR
    val sellerId: String,
    val sellerName: String,
    val sellerHostel: String,
    val sellerContactNumber: String,
    val otherContactDetails: String,
    val status: String, // AVAILABLE, SOLD
    val interestedUserIds: List<String>,
    val timestamp: Long
)

@Entity(tableName = "community_notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val recipientId: String,
    val senderId: String,
    val senderName: String,
    val type: String, // LIKE, COMMENT, TEAM_APPLY, CLAIM, INTEREST
    val message: String,
    val targetId: String,
    val targetType: String, // DISCUSSION, LOST_FOUND, TEAM, MARKETPLACE
    val timestamp: Long,
    val isRead: Boolean
)

@Entity(tableName = "community_reports")
data class ReportEntity(
    @PrimaryKey val id: String,
    val targetId: String,
    val targetType: String,
    val parentTargetId: String,
    val reportedById: String,
    val reason: String,
    val timestamp: Long,
    val status: String // PENDING, RESOLVED
)
