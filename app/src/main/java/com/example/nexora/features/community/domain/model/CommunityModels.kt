package com.example.nexora.features.community.domain.model

import com.google.firebase.firestore.PropertyName

data class Discussion(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorReputation: Int = 0,
    val authorAvatarUrl: String = "",
    val category: String = "General",
    val timestamp: Long = System.currentTimeMillis(),
    val upvotes: Int = 0,
    val likedBy: List<String> = emptyList(),
    @get:PropertyName("isPinned") @set:PropertyName("isPinned") var isPinned: Boolean = false,
    @get:PropertyName("isLocked") @set:PropertyName("isLocked") var isLocked: Boolean = false,
    val tags: List<String> = emptyList(),
    val imageUrl: String = "",
    val pdfUrl: String = "",
    val pollOptions: List<String> = emptyList(),
    val pollVotes: Map<String, List<String>> = emptyMap(), // Option index string -> List of UserIds
    val viewCount: Int = 0,
    val viewedBy: List<String> = emptyList(), // Unique viewers
    val repliesCount: Int = 0,
    val reportedBy: List<String> = emptyList()
)

data class Comment(
    val id: String = "",
    val discussionId: String = "",
    val parentId: String? = null,
    val content: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val upvotes: Int = 0,
    val likedBy: List<String> = emptyList(),
    val reportedBy: List<String> = emptyList(),
    val replies: List<Comment> = emptyList() // Nested replies for presentation layer
)

enum class DiscussionCategory {
    Academics, Coding, Hostel, Placements, Freshers, General, Memes, Projects, Internships, Scholarships, CollegeLife
}

data class ClaimRequest(
    val userId: String = "",
    val userName: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "PENDING" // PENDING, APPROVED, REJECTED
)

data class LostFoundItem(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val location: String = "",
    val date: String = "",
    val category: String = "Miscellaneous",
    @get:PropertyName("isLost") @set:PropertyName("isLost") var isLost: Boolean = true,
    val contactDetails: String = "",
    val status: String = "ACTIVE", // ACTIVE, CLAIMED, RESOLVED
    val reporterId: String = "",
    val reporterName: String = "",
    val claimRequests: List<ClaimRequest> = emptyList(),
    val timestamp: Long = 0L
)

enum class LostFoundCategory {
    ID_Card, Wallet, Mobile, Laptop, Charger, Keys, Earphones, Water_Bottle, Notebook, Calculator, USB, Miscellaneous
}

data class TeamApplication(
    val userId: String = "",
    val userName: String = "",
    val role: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "PENDING" // PENDING, APPROVED, REJECTED
)

data class Team(
    val id: String = "",
    val projectName: String = "",
    val description: String = "",
    val hackathonName: String? = null,
    val requiredRoles: List<String> = emptyList(),
    val requiredSkills: List<String> = emptyList(),
    val maxMembers: Int = 4,
    val deadline: Long = 0,
    val contact: String = "",
    val leaderId: String = "",
    val leaderName: String = "",
    val memberIds: List<String> = emptyList(),
    val memberNames: List<String> = emptyList(),
    val applicants: List<TeamApplication> = emptyList(),
    @get:PropertyName("isClosed") @set:PropertyName("isClosed") var isClosed: Boolean = false
)

data class MarketplaceListing(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrls: List<String> = emptyList(),
    val price: Double = 0.0,
    val category: String = "Miscellaneous",
    val condition: String = "GOOD", // NEW, LIKE_NEW, GOOD, FAIR
    val sellerId: String = "",
    val sellerName: String = "",
    val sellerHostel: String = "",
    val sellerContactNumber: String = "",
    val otherContactDetails: String = "",
    val status: String = "AVAILABLE", // AVAILABLE, SOLD
    val interestedUserIds: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)

enum class MarketplaceCategory {
    Books, Cycles, Laptops, Electronics, Hostel_Essentials, Furniture, Sports_Equipment, Miscellaneous
}

data class Notification(
    val id: String = "",
    val recipientId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val type: String = "", // LIKE, COMMENT, TEAM_APPLY, CLAIM, INTEREST
    val message: String = "",
    val targetId: String = "",
    val targetType: String = "", // DISCUSSION, LOST_FOUND, TEAM, MARKETPLACE
    val timestamp: Long = System.currentTimeMillis(),
    @get:PropertyName("isRead") @set:PropertyName("isRead") var isRead: Boolean = false
)

data class Report(
    val id: String = "",
    val targetId: String = "",
    val targetType: String = "", // DISCUSSION, COMMENT, LOST_FOUND, MARKETPLACE, TEAM
    val targetTitle: String = "",
    val targetSnippet: String = "",
    val parentTargetId: String = "",
    val reportedById: String = "",
    val reason: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "PENDING" // PENDING, RESOLVED
)
