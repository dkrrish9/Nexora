package com.example.nexora.features.community.data.mapper

import com.example.nexora.features.community.data.local.entities.*
import com.example.nexora.features.community.domain.model.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object CommunityMappers {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private val pollVotesAdapter = moshi.adapter<Map<String, List<String>>>(
        Types.newParameterizedType(
            Map::class.java,
            String::class.java,
            Types.newParameterizedType(List::class.java, String::class.java)
        )
    )

    private val claimRequestsAdapter = moshi.adapter<List<ClaimRequest>>(
        Types.newParameterizedType(List::class.java, ClaimRequest::class.java)
    )

    private val applicantsAdapter = moshi.adapter<List<TeamApplication>>(
        Types.newParameterizedType(List::class.java, TeamApplication::class.java)
    )

    fun serializePollVotes(votes: Map<String, List<String>>): String {
        return try {
            pollVotesAdapter.toJson(votes)
        } catch (e: Exception) {
            "{}"
        }
    }

    fun deserializePollVotes(json: String?): Map<String, List<String>> {
        if (json.isNullOrBlank()) return emptyMap()
        return try {
            pollVotesAdapter.fromJson(json) ?: emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun serializeClaimRequests(requests: List<ClaimRequest>): String {
        return try {
            claimRequestsAdapter.toJson(requests)
        } catch (e: Exception) {
            "[]"
        }
    }

    fun deserializeClaimRequests(json: String?): List<ClaimRequest> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            claimRequestsAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun serializeApplicants(applicants: List<TeamApplication>): String {
        return try {
            applicantsAdapter.toJson(applicants)
        } catch (e: Exception) {
            "[]"
        }
    }

    fun deserializeApplicants(json: String?): List<TeamApplication> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            applicantsAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}

// --- Discussion Mappers ---
fun DiscussionEntity.toDomain() = Discussion(
    id = id,
    title = title,
    content = content,
    authorId = authorId,
    authorName = authorName,
    authorReputation = authorReputation,
    authorAvatarUrl = authorAvatarUrl,
    category = category,
    timestamp = timestamp,
    upvotes = upvotes,
    likedBy = likedBy,
    isPinned = isPinned,
    isLocked = isLocked,
    tags = tags,
    imageUrl = imageUrl,
    pdfUrl = pdfUrl,
    pollOptions = pollOptions,
    pollVotes = CommunityMappers.deserializePollVotes(pollVotesJson),
    viewCount = viewCount,
    viewedBy = viewedBy,
    repliesCount = repliesCount,
    reportedBy = reportedBy
)

fun Discussion.toEntity() = DiscussionEntity(
    id = id,
    title = title,
    content = content,
    authorId = authorId,
    authorName = authorName,
    authorReputation = authorReputation,
    authorAvatarUrl = authorAvatarUrl,
    category = category,
    timestamp = timestamp,
    upvotes = upvotes,
    likedBy = likedBy,
    isPinned = isPinned,
    isLocked = isLocked,
    tags = tags,
    imageUrl = imageUrl,
    pdfUrl = pdfUrl,
    pollOptions = pollOptions,
    pollVotesJson = CommunityMappers.serializePollVotes(pollVotes),
    viewCount = viewCount,
    viewedBy = viewedBy,
    repliesCount = repliesCount,
    reportedBy = reportedBy
)

// --- Comment Mappers ---
fun CommentEntity.toDomain() = Comment(
    id = id,
    discussionId = discussionId,
    parentId = parentId,
    content = content,
    authorId = authorId,
    authorName = authorName,
    timestamp = timestamp,
    upvotes = upvotes,
    likedBy = likedBy,
    reportedBy = reportedBy,
    replies = emptyList()
)

fun Comment.toEntity() = CommentEntity(
    id = id,
    discussionId = discussionId,
    parentId = parentId,
    content = content,
    authorId = authorId,
    authorName = authorName,
    timestamp = timestamp,
    upvotes = upvotes,
    likedBy = likedBy,
    reportedBy = reportedBy
)

// --- Lost & Found Mappers ---
fun LostFoundEntity.toDomain() = LostFoundItem(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl,
    location = location,
    date = date,
    category = category,
    isLost = isLost,
    contactDetails = contactDetails,
    status = status,
    reporterId = reporterId,
    reporterName = reporterName,
    claimRequests = CommunityMappers.deserializeClaimRequests(claimRequestsJson),
    timestamp = timestamp
)

fun LostFoundItem.toEntity() = LostFoundEntity(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl,
    location = location,
    date = date,
    category = category,
    isLost = isLost,
    contactDetails = contactDetails,
    status = status,
    reporterId = reporterId,
    reporterName = reporterName,
    claimRequestsJson = CommunityMappers.serializeClaimRequests(claimRequests),
    timestamp = timestamp
)

// --- Team Mappers ---
fun TeamEntity.toDomain() = Team(
    id = id,
    projectName = projectName,
    description = description,
    hackathonName = hackathonName,
    requiredRoles = requiredRoles,
    requiredSkills = requiredSkills,
    maxMembers = maxMembers,
    deadline = deadline,
    contact = contact,
    leaderId = leaderId,
    leaderName = leaderName,
    memberIds = memberIds,
    memberNames = memberNames,
    applicants = CommunityMappers.deserializeApplicants(applicantsJson),
    isClosed = isClosed
)

fun Team.toEntity() = TeamEntity(
    id = id,
    projectName = projectName,
    description = description,
    hackathonName = hackathonName,
    requiredRoles = requiredRoles,
    requiredSkills = requiredSkills,
    maxMembers = maxMembers,
    deadline = deadline,
    contact = contact,
    leaderId = leaderId,
    leaderName = leaderName,
    memberIds = memberIds,
    memberNames = memberNames,
    applicantsJson = CommunityMappers.serializeApplicants(applicants),
    isClosed = isClosed
)

// --- Marketplace Mappers ---
fun MarketplaceEntity.toDomain() = MarketplaceListing(
    id = id,
    title = title,
    description = description,
    imageUrls = imageUrls,
    price = price,
    category = category,
    condition = condition,
    sellerId = sellerId,
    sellerName = sellerName,
    sellerHostel = sellerHostel,
    sellerContactNumber = sellerContactNumber,
    otherContactDetails = otherContactDetails,
    status = status,
    interestedUserIds = interestedUserIds,
    timestamp = timestamp
)

fun MarketplaceListing.toEntity() = MarketplaceEntity(
    id = id,
    title = title,
    description = description,
    imageUrls = imageUrls,
    price = price,
    category = category,
    condition = condition,
    sellerId = sellerId,
    sellerName = sellerName,
    sellerHostel = sellerHostel,
    sellerContactNumber = sellerContactNumber,
    otherContactDetails = otherContactDetails,
    status = status,
    interestedUserIds = interestedUserIds,
    timestamp = timestamp
)

// --- Notification Mappers ---
fun NotificationEntity.toDomain() = Notification(
    id = id,
    recipientId = recipientId,
    senderId = senderId,
    senderName = senderName,
    type = type,
    message = message,
    targetId = targetId,
    targetType = targetType,
    timestamp = timestamp,
    isRead = isRead
)

fun Notification.toEntity() = NotificationEntity(
    id = id,
    recipientId = recipientId,
    senderId = senderId,
    senderName = senderName,
    type = type,
    message = message,
    targetId = targetId,
    targetType = targetType,
    timestamp = timestamp,
    isRead = isRead
)

// --- Report Mappers ---
fun ReportEntity.toDomain() = Report(
    id = id,
    targetId = targetId,
    targetType = targetType,
    reportedById = reportedById,
    reason = reason,
    timestamp = timestamp,
    status = status
)

fun Report.toEntity() = ReportEntity(
    id = id,
    targetId = targetId,
    targetType = targetType,
    parentTargetId = parentTargetId,
    reportedById = reportedById,
    reason = reason,
    timestamp = timestamp,
    status = status
)
