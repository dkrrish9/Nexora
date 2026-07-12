package com.example.nexora.features.clubs.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.nexora.features.clubs.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ClubsDao {
    @Query("SELECT * FROM organizations")
    fun observeOrganizations(): Flow<List<OrganizationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrganizations(organizations: List<OrganizationEntity>)

    @Query("SELECT * FROM organizations WHERE organizationId = :orgId")
    suspend fun getOrganizationById(orgId: String): OrganizationEntity?

    @Query("SELECT * FROM child_organizations WHERE parentId = :parentId")
    fun observeChildOrganizations(parentId: String): Flow<List<ChildOrganizationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChildOrganizations(children: List<ChildOrganizationEntity>)

    @Query("SELECT * FROM child_organizations WHERE childId = :childId")
    suspend fun getChildOrganizationById(childId: String): ChildOrganizationEntity?

    @Query("SELECT * FROM org_announcements WHERE orgId = :orgId ORDER BY timestamp DESC")
    fun observeOrgAnnouncements(orgId: String): Flow<List<OrgAnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrgAnnouncements(announcements: List<OrgAnnouncementEntity>)

    @Query("SELECT * FROM org_discussions WHERE orgId = :orgId ORDER BY timestamp DESC")
    fun observeOrgDiscussions(orgId: String): Flow<List<OrgDiscussionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrgDiscussions(discussions: List<OrgDiscussionEntity>)

    @Query("SELECT * FROM org_gallery WHERE orgId = :orgId ORDER BY timestamp DESC")
    fun observeOrgGallery(orgId: String): Flow<List<OrgGalleryMediaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrgGallery(media: List<OrgGalleryMediaEntity>)

    @Query("SELECT * FROM org_resources WHERE orgId = :orgId ORDER BY timestamp DESC")
    fun observeOrgResources(orgId: String): Flow<List<OrgResourceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrgResources(resources: List<OrgResourceEntity>)

    @Query("SELECT * FROM org_projects WHERE orgId = :orgId")
    fun observeOrgProjects(orgId: String): Flow<List<OrgProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrgProjects(projects: List<OrgProjectEntity>)

    @Query("SELECT * FROM org_wall_of_fame WHERE orgId = :orgId")
    fun observeOrgWallOfFame(orgId: String): Flow<List<OrgWallOfFameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrgWallOfFame(entries: List<OrgWallOfFameEntity>)
    
    @Query("DELETE FROM organizations")
    suspend fun clearOrganizations()
    
    @Query("DELETE FROM child_organizations")
    suspend fun clearChildOrganizations()

    @Query("SELECT * FROM org_members WHERE organizationId = :orgId AND (childOrganizationId = :childOrgId OR :childOrgId IS NULL)")
    fun observeOrgMembers(orgId: String, childOrgId: String? = null): Flow<List<OrgMemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrgMembers(members: List<OrgMemberEntity>)

    @Query("SELECT * FROM org_applications WHERE organizationId = :orgId AND (childOrganizationId = :childOrgId OR :childOrgId IS NULL)")
    fun observeOrgApplications(orgId: String, childOrgId: String? = null): Flow<List<OrgApplicationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrgApplications(applications: List<OrgApplicationEntity>)

    // Tasks
    @Query("SELECT * FROM org_tasks WHERE orgId = :orgId ORDER BY deadline ASC")
    fun observeOrgTasks(orgId: String): Flow<List<OrgTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrgTasks(tasks: List<OrgTaskEntity>)

    @Query("DELETE FROM org_tasks WHERE id = :taskId")
    suspend fun deleteOrgTask(taskId: String)

    // Attendance Sessions
    @Query("SELECT * FROM org_attendance_sessions WHERE orgId = :orgId ORDER BY date DESC")
    fun observeOrgAttendanceSessions(orgId: String): Flow<List<OrgAttendanceSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrgAttendanceSessions(sessions: List<OrgAttendanceSessionEntity>)

    // Attendance Records
    @Query("SELECT * FROM org_attendance_records WHERE sessionId = :sessionId")
    fun observeOrgAttendanceRecords(sessionId: String): Flow<List<OrgAttendanceRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrgAttendanceRecords(records: List<OrgAttendanceRecordEntity>)

    // Contributions
    @Query("SELECT * FROM org_contributions WHERE orgId = :orgId ORDER BY timestamp DESC")
    fun observeOrgContributions(orgId: String): Flow<List<OrgContributionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrgContributions(contributions: List<OrgContributionEntity>)

    // Moderation helpers
    @Query("DELETE FROM org_discussions WHERE id = :discussionId")
    suspend fun deleteOrgDiscussion(discussionId: String)

    @Query("DELETE FROM org_announcements WHERE id = :announcementId")
    suspend fun deleteOrgAnnouncement(announcementId: String)

    @Query("DELETE FROM org_gallery WHERE id = :mediaId")
    suspend fun deleteOrgGalleryMedia(mediaId: String)

    @Query("DELETE FROM org_projects WHERE id = :projectId")
    suspend fun deleteOrgProject(projectId: String)

    @Query("DELETE FROM org_wall_of_fame WHERE id = :entryId")
    suspend fun deleteOrgWallOfFameEntry(entryId: String)
}
