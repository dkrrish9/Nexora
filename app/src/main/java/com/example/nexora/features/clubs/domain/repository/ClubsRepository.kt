package com.example.nexora.features.clubs.domain.repository

import com.example.nexora.features.clubs.domain.model.*
import kotlinx.coroutines.flow.Flow

interface ClubsRepository {
    // Organizations
    fun observeOrganizations(): Flow<List<Organization>>
    fun observeChildOrganizations(parentId: String): Flow<List<ChildOrganization>>
    suspend fun getOrganizationById(orgId: String): Result<Organization>
    suspend fun getChildOrganizationById(childId: String): Result<ChildOrganization>

    // Features
    fun observeOrgAnnouncements(orgId: String): Flow<List<OrgAnnouncement>>
    fun observeAllOrgAnnouncements(): Flow<List<OrgAnnouncement>>
    fun observeOrgDiscussions(orgId: String): Flow<List<OrgDiscussion>>
    fun observeOrgGallery(orgId: String): Flow<List<OrgGalleryMedia>>
    fun observeOrgResources(orgId: String): Flow<List<OrgResource>>
    fun observeOrgProjects(orgId: String): Flow<List<OrgProject>>
    fun observeOrgWallOfFame(orgId: String): Flow<List<OrgWallOfFame>>

    // Creation Methods
    suspend fun createAnnouncement(announcement: OrgAnnouncement): Result<Unit>
    suspend fun createDiscussion(discussion: OrgDiscussion): Result<Unit>
    suspend fun addGalleryMedia(media: OrgGalleryMedia): Result<Unit>
    suspend fun addResource(resource: OrgResource): Result<Unit>
    suspend fun addProject(project: OrgProject): Result<Unit>
    suspend fun addWallOfFame(entry: OrgWallOfFame): Result<Unit>

    // Sync Methods
    suspend fun syncOrgAnnouncements(orgId: String): Result<Unit>
    suspend fun syncOrgDiscussions(orgId: String): Result<Unit>
    suspend fun syncOrgGallery(orgId: String): Result<Unit>
    suspend fun syncOrgProjects(orgId: String): Result<Unit>
    suspend fun syncOrgResources(orgId: String): Result<Unit>
    suspend fun syncOrgWallOfFame(orgId: String): Result<Unit>

    // Remote Sync (Optional explicit calls)
    suspend fun syncOrganizations(): Result<Unit>
    suspend fun syncChildOrganizations(parentId: String): Result<Unit>

    // Role Management & Recruitment
    fun observeOrgMembers(orgId: String, childOrgId: String? = null): Flow<List<OrgMember>>
    fun observeOrgApplications(orgId: String, childOrgId: String? = null): Flow<List<OrgApplication>>
    
    suspend fun getRecruitmentCycle(orgId: String, parentOrgId: String? = null): Result<RecruitmentCycle?>
    suspend fun updateRecruitmentCycle(cycle: RecruitmentCycle, parentOrgId: String? = null): Result<Unit>
    
    suspend fun syncOrgMembers(orgId: String): Result<Unit>
    suspend fun syncOrgApplications(orgId: String): Result<Unit>
    
    suspend fun applyToOrganization(application: OrgApplication): Result<Unit>
    suspend fun updateApplicationStatus(applicationId: String, orgId: String, status: ApplicationStatus, reviewerId: String, rejectionReason: String = ""): Result<Unit>
    suspend fun updateRecruitmentStatus(orgId: String, childOrgId: String?, status: RecruitmentStatus): Result<Unit>
    suspend fun assignRole(member: OrgMember): Result<Unit>
    suspend fun removeMember(memberId: String, orgId: String): Result<Unit>
    suspend fun promoteMember(memberId: String, orgId: String, newRole: OrgRole): Result<Unit>

    // Task Management
    fun observeOrgTasks(orgId: String): Flow<List<OrgTask>>
    suspend fun createTask(task: OrgTask): Result<Unit>
    suspend fun updateTaskStatus(taskId: String, orgId: String, status: TaskStatus): Result<Unit>
    suspend fun deleteTask(taskId: String, orgId: String): Result<Unit>
    suspend fun syncOrgTasks(orgId: String): Result<Unit>

    // Attendance
    fun observeAttendanceSessions(orgId: String): Flow<List<OrgAttendanceSession>>
    fun observeAttendanceRecords(sessionId: String): Flow<List<OrgAttendanceRecord>>
    suspend fun createAttendanceSession(session: OrgAttendanceSession): Result<Unit>
    suspend fun markAttendance(record: OrgAttendanceRecord): Result<Unit>
    suspend fun syncAttendanceSessions(orgId: String): Result<Unit>
    suspend fun syncAttendanceRecords(sessionId: String): Result<Unit>

    // Contribution
    fun observeContributions(orgId: String): Flow<List<OrgContributionLog>>
    suspend fun addContribution(log: OrgContributionLog): Result<Unit>
    suspend fun syncContributions(orgId: String): Result<Unit>

    // Moderation & Content Management
    suspend fun deleteDiscussion(discussionId: String, orgId: String): Result<Unit>
    suspend fun deleteAnnouncement(announcementId: String, orgId: String): Result<Unit>
    suspend fun deleteGalleryMedia(mediaId: String, orgId: String): Result<Unit>
    suspend fun deleteProject(projectId: String, orgId: String): Result<Unit>
    suspend fun deleteWallOfFameEntry(entryId: String, orgId: String): Result<Unit>
    suspend fun deleteResource(resourceId: String, orgId: String): Result<Unit>
    suspend fun updateAnnouncement(announcement: OrgAnnouncement): Result<Unit>
    suspend fun updateWallOfFame(entry: OrgWallOfFame): Result<Unit>

    // Permission helper
    suspend fun getCurrentUserRole(orgId: String, childOrgId: String? = null): OrgRole?
}
