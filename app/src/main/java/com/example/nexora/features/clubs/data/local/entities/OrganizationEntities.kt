package com.example.nexora.features.clubs.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.nexora.features.clubs.domain.model.OrganizationCategory

@Entity(tableName = "organizations")
data class OrganizationEntity(
    @PrimaryKey val organizationId: String,
    val name: String,
    val description: String,
    val bannerUrl: String,
    val logoUrl: String,
    val category: OrganizationCategory,
    val hasChildren: Boolean,
    val childrenIds: String, // Comma separated
    val recruitmentOpen: Boolean,
    val recruitmentStatus: String,
    val currentRecruitmentCycleId: String?,
    val memberCount: Int,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "child_organizations")
data class ChildOrganizationEntity(
    @PrimaryKey val childId: String,
    val parentId: String,
    val name: String,
    val description: String,
    val bannerUrl: String,
    val logoUrl: String,
    val category: String,
    val recruitmentOpen: Boolean,
    val recruitmentStatus: String,
    val currentRecruitmentCycleId: String?
)

@Entity(tableName = "org_announcements")
data class OrgAnnouncementEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val title: String,
    val content: String,
    val authorName: String,
    val timestamp: Long,
    val isPinned: Boolean
)

@Entity(tableName = "org_discussions")
data class OrgDiscussionEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val authorId: String,
    val authorName: String,
    val title: String,
    val content: String,
    val timestamp: Long,
    val upvotes: Int,
    val isPinned: Boolean
)

@Entity(tableName = "org_gallery")
data class OrgGalleryMediaEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val albumName: String,
    val url: String,
    val isVideo: Boolean,
    val timestamp: Long
)

@Entity(tableName = "org_resources")
data class OrgResourceEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val title: String,
    val description: String = "",
    val subject: String = "",
    val type: String,
    val url: String,
    val addedBy: String,
    val timestamp: Long
)

@Entity(tableName = "org_projects")
data class OrgProjectEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val title: String,
    val description: String,
    val technologies: String, // comma separated
    val githubUrl: String,
    val demoUrl: String,
    val teamMembers: String // comma separated
)

@Entity(tableName = "org_wall_of_fame")
data class OrgWallOfFameEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val title: String,
    val studentName: String,
    val achievement: String,
    val year: String,
    val imageUrl: String
)

@Entity(tableName = "org_members")
data class OrgMemberEntity(
    @PrimaryKey val memberId: String,
    val userId: String,
    val organizationId: String,
    val childOrganizationId: String?,
    val role: String,
    val status: String,
    val joinedAt: Long,
    val approvedBy: String?,
    val approvedAt: Long?,
    val contributionScore: Int = 0,
    val attendancePercentage: Float = 0f,
    val displayName: String = "",
    val rollNumber: String = "",
    val branch: String = "",
    val year: Int = 0
)

@Entity(tableName = "org_applications")
data class OrgApplicationEntity(
    @PrimaryKey val applicationId: String,
    val cycleId: String,
    val userId: String,
    val applicantName: String,
    val organizationId: String,
    val childOrganizationId: String?,
    val targetRole: String,
    val answersJson: String,
    val status: String,
    val appliedAt: Long,
    val reviewedBy: String?,
    val reviewedAt: Long?,
    val rejectionReason: String = "",
    val resumeUrl: String = "",
    val githubUrl: String = "",
    val portfolioUrl: String = ""
)

@Entity(tableName = "recruitment_cycles")
data class RecruitmentCycleEntity(
    @PrimaryKey val cycleId: String,
    val orgId: String,
    val status: String,
    val targetRole: String,
    val requiredCurrentRole: String?,
    val description: String,
    val deadline: Long?,
    val customQuestionsJson: String,
    val updatedBy: String,
    val updatedAt: Long
)

@Entity(tableName = "org_tasks")
data class OrgTaskEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val title: String,
    val description: String,
    val assignedTo: String,
    val assignedToName: String,
    val assignedBy: String,
    val deadline: Long,
    val status: String,
    val createdAt: Long
)

@Entity(tableName = "org_attendance_sessions")
data class OrgAttendanceSessionEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val title: String,
    val sessionType: String,
    val date: Long,
    val createdBy: String
)

@Entity(tableName = "org_attendance_records")
data class OrgAttendanceRecordEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val orgId: String,
    val memberId: String,
    val memberName: String,
    val status: String,
    val markedAt: Long
)

@Entity(tableName = "org_contributions")
data class OrgContributionEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val memberId: String,
    val action: String,
    val points: Int,
    val description: String,
    val timestamp: Long
)
