package com.example.nexora.features.community.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Upsert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nexora.features.community.data.local.entities.CommentEntity
import com.example.nexora.features.community.data.local.entities.DiscussionEntity
import com.example.nexora.features.community.data.local.entities.LostFoundEntity
import com.example.nexora.features.community.data.local.entities.MarketplaceEntity
import com.example.nexora.features.community.data.local.entities.NotificationEntity
import com.example.nexora.features.community.data.local.entities.ReportEntity
import com.example.nexora.features.community.data.local.entities.TeamEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommunityDao {

    // --- Discussions ---
    @Upsert
    suspend fun upsertDiscussions(discussions: List<DiscussionEntity>)

    @Upsert
    suspend fun upsertDiscussion(discussion: DiscussionEntity)

    @Query("SELECT * FROM discussions ORDER BY isPinned DESC, timestamp DESC")
    fun getAllDiscussions(): Flow<List<DiscussionEntity>>

    @Query("SELECT * FROM discussions WHERE id = :id")
    suspend fun getDiscussionById(id: String): DiscussionEntity?

    @Query("DELETE FROM discussions WHERE id = :id")
    suspend fun deleteDiscussionById(id: String)

    @Query("DELETE FROM discussions")
    suspend fun clearDiscussions()

    @Query("SELECT COUNT(*) FROM discussions WHERE isPinned = 1")
    suspend fun getPinnedDiscussionsCount(): Int

    // --- Comments ---
    @Upsert
    suspend fun upsertComments(comments: List<CommentEntity>)

    @Upsert
    suspend fun upsertComment(comment: CommentEntity)

    @Query("SELECT * FROM comments WHERE id = :id")
    suspend fun getCommentById(id: String): CommentEntity?

    @Query("SELECT * FROM comments WHERE discussionId = :discussionId ORDER BY timestamp ASC")
    fun getCommentsForDiscussion(discussionId: String): Flow<List<CommentEntity>>

    @Query("SELECT * FROM comments WHERE authorId = :authorId")
    fun getCommentsByUser(authorId: String): Flow<List<CommentEntity>>

    @Query("DELETE FROM comments WHERE id = :id")
    suspend fun deleteCommentById(id: String)

    @Query("DELETE FROM comments WHERE discussionId = :discussionId")
    suspend fun deleteCommentsForDiscussion(discussionId: String)

    // --- Lost & Found ---
    @Upsert
    suspend fun upsertLostFoundItems(items: List<LostFoundEntity>)

    @Upsert
    suspend fun upsertLostFoundItem(item: LostFoundEntity)

    @Query("SELECT * FROM lost_found ORDER BY date DESC")
    fun getAllLostFoundItems(): Flow<List<LostFoundEntity>>

    @Query("SELECT * FROM lost_found WHERE id = :id")
    suspend fun getLostFoundItemById(id: String): LostFoundEntity?

    @Query("DELETE FROM lost_found WHERE id = :id")
    suspend fun deleteLostFoundItemById(id: String)

    @Query("DELETE FROM lost_found")
    suspend fun clearLostFoundItems()

    // --- Teams ---
    @Upsert
    suspend fun upsertTeams(teams: List<TeamEntity>)

    @Upsert
    suspend fun upsertTeam(team: TeamEntity)

    @Query("SELECT * FROM teams ORDER BY timestamp DESC")
    fun getAllTeams(): Flow<List<TeamEntity>>

    @Query("SELECT * FROM teams WHERE id = :id")
    suspend fun getTeamById(id: String): TeamEntity?

    @Query("DELETE FROM teams WHERE id = :id")
    suspend fun deleteTeamById(id: String)

    @Query("DELETE FROM teams")
    suspend fun clearTeams()

    // --- Marketplace ---
    @Upsert
    suspend fun upsertMarketplaceListings(listings: List<MarketplaceEntity>)

    @Upsert
    suspend fun upsertMarketplaceListing(listing: MarketplaceEntity)

    @Query("SELECT * FROM marketplace ORDER BY timestamp DESC")
    fun getAllMarketplaceListings(): Flow<List<MarketplaceEntity>>

    @Query("SELECT * FROM marketplace WHERE id = :id")
    suspend fun getMarketplaceListingById(id: String): MarketplaceEntity?

    @Query("DELETE FROM marketplace WHERE id = :id")
    suspend fun deleteMarketplaceListingById(id: String)

    @Query("DELETE FROM marketplace")
    suspend fun clearMarketplaceListings()

    // --- Notifications ---
    @Upsert
    suspend fun upsertNotifications(notifications: List<NotificationEntity>)

    @Query("SELECT * FROM community_notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Query("DELETE FROM community_notifications")
    suspend fun clearNotifications()

    @Query("UPDATE community_notifications SET isRead = 1 WHERE id = :notificationId")
    suspend fun updateNotificationReadStatus(notificationId: String)

    @Query("UPDATE community_notifications SET isRead = 1 WHERE recipientId = :userId")
    suspend fun markAllNotificationsRead(userId: String)

    // --- Reports ---
    @Upsert
    suspend fun upsertReports(reports: List<ReportEntity>)

    @Upsert
    suspend fun upsertReport(report: ReportEntity)

    @Query("SELECT * FROM community_reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<ReportEntity>>

    @Query("DELETE FROM community_reports WHERE id = :id")
    suspend fun deleteReportById(id: String)
}
