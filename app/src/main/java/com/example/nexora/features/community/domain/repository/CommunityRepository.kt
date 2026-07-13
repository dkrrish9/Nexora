package com.example.nexora.features.community.domain.repository

import com.example.nexora.data.model.User
import com.example.nexora.features.community.domain.model.*
import kotlinx.coroutines.flow.Flow

interface CommunityRepository {

    // --- Discussions ---
    fun getDiscussions(): Flow<List<Discussion>>
    suspend fun getDiscussion(id: String): Discussion?
    suspend fun createDiscussion(discussion: Discussion): Result<Unit>
    suspend fun updateDiscussion(discussion: Discussion): Result<Unit>
    suspend fun deleteDiscussion(id: String): Result<Unit>
    suspend fun incrementViewCount(discussionId: String, userId: String): Result<Unit>
    suspend fun toggleLikeDiscussion(discussionId: String, userId: String): Result<Unit>
    suspend fun voteInPoll(discussionId: String, optionIndex: Int, userId: String): Result<Unit>
    suspend fun pinDiscussion(discussionId: String, isPinned: Boolean): Result<Unit>
    suspend fun lockDiscussion(discussionId: String, isLocked: Boolean): Result<Unit>

    // --- Comments ---
    fun getComments(discussionId: String): Flow<List<Comment>>
    suspend fun createComment(comment: Comment): Result<Unit>
    suspend fun deleteComment(commentId: String, discussionId: String): Result<Unit>
    suspend fun toggleLikeComment(commentId: String, userId: String): Result<Unit>

    // --- Lost & Found ---
    fun getLostFoundItems(): Flow<List<LostFoundItem>>
    suspend fun getLostFoundItem(id: String): LostFoundItem?
    suspend fun createLostFoundItem(item: LostFoundItem): Result<Unit>
    suspend fun updateLostFoundItem(item: LostFoundItem): Result<Unit>
    suspend fun deleteLostFoundItem(id: String): Result<Unit>
    suspend fun submitClaimRequest(itemId: String, request: ClaimRequest): Result<Unit>
    suspend fun updateClaimStatus(itemId: String, requesterId: String, status: String): Result<Unit>

    // --- Team Finder ---
    fun getTeams(): Flow<List<Team>>
    suspend fun getTeam(id: String): Team?
    suspend fun createTeam(team: Team): Result<Unit>
    suspend fun updateTeam(team: Team): Result<Unit>
    suspend fun deleteTeam(id: String): Result<Unit>
    suspend fun applyToTeam(teamId: String, application: TeamApplication): Result<Unit>
    suspend fun withdrawApplication(teamId: String, userId: String): Result<Unit>
    suspend fun handleApplication(teamId: String, userId: String, approve: Boolean): Result<Unit>
    suspend fun removeTeamMember(teamId: String, userId: String): Result<Unit>
    suspend fun closeRecruitment(teamId: String, close: Boolean): Result<Unit>
    suspend fun leaveTeam(teamId: String, userId: String): Result<Unit>

    // --- Marketplace ---
    fun getMarketplaceListings(): Flow<List<MarketplaceListing>>
    suspend fun getMarketplaceListing(id: String): MarketplaceListing?
    suspend fun createMarketplaceListing(listing: MarketplaceListing): Result<Unit>
    suspend fun updateMarketplaceListing(listing: MarketplaceListing): Result<Unit>
    suspend fun deleteMarketplaceListing(id: String): Result<Unit>
    suspend fun toggleMarketplaceInterest(listingId: String, userId: String): Result<Unit>
    suspend fun markListingSold(listingId: String, sold: Boolean): Result<Unit>

    // --- People Directory ---
    suspend fun getPeople(): List<User>
    suspend fun updateProfile(uid: String, bio: String, skills: List<String>, interests: List<String>, techStack: List<String>, githubUrl: String, linkedinUrl: String, projects: List<String>): Result<Unit>
    suspend fun incrementReputation(uid: String, amount: Int): Result<Unit>
    suspend fun incrementContributionScore(uid: String, amount: Int): Result<Unit>
    suspend fun awardBadge(uid: String, badge: String): Result<Unit>

    // --- Notifications ---
    fun getNotifications(userId: String): Flow<List<Notification>>
    suspend fun sendNotification(notification: Notification): Result<Unit>
    suspend fun markNotificationRead(notificationId: String): Result<Unit>
    suspend fun markAllNotificationsAsRead(userId: String): Result<Unit>

    // --- Reports & Moderation ---
    fun getReports(): Flow<List<Report>>
    suspend fun submitReport(report: Report): Result<Unit>
    suspend fun handleReport(reportId: String, action: String, deletionReason: String? = null): Result<Unit>
}
