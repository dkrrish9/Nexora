package com.example.nexora.features.clubs.data.remote.dto

import com.example.nexora.features.clubs.domain.model.OrganizationCategory

data class OrganizationDto(
    val organizationId: String = "",
    val name: String = "",
    val description: String = "",
    val bannerUrl: String = "",
    val logoUrl: String = "",
    val category: String = OrganizationCategory.TECHNICAL.name,
    val hasChildren: Boolean = false,
    val childrenIds: List<String> = emptyList(),
    val recruitmentOpen: Boolean = false,
    val recruitmentStatus: String = "",
    val currentRecruitmentCycleId: String? = null,
    val memberCount: Int = 0,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class ChildOrganizationDto(
    val childId: String = "",
    val parentId: String = "",
    val name: String = "",
    val description: String = "",
    val bannerUrl: String = "",
    val logoUrl: String = "",
    val category: String = "",
    val recruitmentOpen: Boolean = false,
    val recruitmentStatus: String = "",
    val currentRecruitmentCycleId: String? = null
)

data class OrgAnnouncementDto(
    val id: String = "",
    val orgId: String = "",
    val title: String = "",
    val content: String = "",
    val authorName: String = "",
    val timestamp: Long = 0L,
    val isPinned: Boolean = false
)

data class OrgDiscussionDto(
    val id: String = "",
    val orgId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val title: String = "",
    val content: String = "",
    val timestamp: Long = 0L,
    val upvotes: Int = 0,
    val isPinned: Boolean = false
)

data class OrgGalleryMediaDto(
    val id: String = "",
    val orgId: String = "",
    val albumName: String = "",
    val url: String = "",
    val isVideo: Boolean = false,
    val timestamp: Long = 0L
)

data class OrgResourceDto(
    val id: String = "",
    val orgId: String = "",
    val title: String = "",
    val description: String = "",
    val subject: String = "",
    val type: String = "",
    val url: String = "",
    val addedBy: String = "",
    val timestamp: Long = 0L
)

data class OrgProjectDto(
    val id: String = "",
    val orgId: String = "",
    val title: String = "",
    val description: String = "",
    val technologies: List<String> = emptyList(),
    val githubUrl: String = "",
    val demoUrl: String = "",
    val teamMembers: List<String> = emptyList()
)

data class OrgWallOfFameDto(
    val id: String = "",
    val orgId: String = "",
    val title: String = "",
    val studentName: String = "",
    val achievement: String = "",
    val year: String = "",
    val imageUrl: String = ""
)

data class OrgMemberDto(
    val memberId: String = "",
    val userId: String = "",
    val organizationId: String = "",
    val childOrganizationId: String? = null,
    val role: String = "",
    val status: String = "",
    val joinedAt: Long = 0L,
    val approvedBy: String? = null,
    val approvedAt: Long? = null,
    val contributionScore: Int = 0,
    val attendancePercentage: Float = 0f,
    val displayName: String = "",
    val rollNumber: String = "",
    val branch: String = "",
    val year: Int = 0
)

data class OrgApplicationDto(
    val applicationId: String = "",
    val cycleId: String = "",
    val userId: String = "",
    val applicantName: String = "",
    val organizationId: String = "",
    val childOrganizationId: String? = null,
    val targetRole: String = "VOLUNTEER",
    val answers: Map<String, String> = emptyMap(),
    val status: String = "",
    val appliedAt: Long = 0L,
    val reviewedBy: String? = null,
    val reviewedAt: Long? = null,
    val rejectionReason: String = "",
    val resumeUrl: String = "",
    val githubUrl: String = "",
    val portfolioUrl: String = ""
)

data class RecruitmentCycleDto(
    val cycleId: String = "",
    val orgId: String = "",
    val status: String = "CLOSED",
    val targetRole: String = "VOLUNTEER",
    val requiredCurrentRole: String? = null,
    val description: String = "",
    val deadline: Long? = null,
    val customQuestions: List<String> = emptyList(),
    val updatedBy: String = "",
    val updatedAt: Long = 0L
)

data class OrgTaskDto(
    val id: String = "",
    val orgId: String = "",
    val title: String = "",
    val description: String = "",
    val assignedTo: String = "",
    val assignedToName: String = "",
    val assignedBy: String = "",
    val deadline: Long = 0L,
    val status: String = "PENDING",
    val createdAt: Long = 0L
)

data class OrgAttendanceSessionDto(
    val id: String = "",
    val orgId: String = "",
    val title: String = "",
    val sessionType: String = "MEETING",
    val date: Long = 0L,
    val createdBy: String = ""
)

data class OrgAttendanceRecordDto(
    val id: String = "",
    val sessionId: String = "",
    val orgId: String = "",
    val memberId: String = "",
    val memberName: String = "",
    val status: String = "PRESENT",
    val markedAt: Long = 0L
)

data class OrgContributionDto(
    val id: String = "",
    val orgId: String = "",
    val memberId: String = "",
    val action: String = "",
    val points: Int = 0,
    val description: String = "",
    val timestamp: Long = 0L
)

