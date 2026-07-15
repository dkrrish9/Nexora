package com.example.nexora.features.clubs.domain.model

enum class OrganizationCategory {
    TECHNICAL,
    CULTURAL,
    ENTREPRENEURSHIP,
    PLACEMENT
}

enum class RecruitmentStatus {
    OPEN,
    CLOSED,
    COMING_SOON,
    PAUSED
}

data class Organization(
    val organizationId: String,
    val name: String,
    val description: String,
    val bannerUrl: String,
    val logoUrl: String,
    val category: OrganizationCategory,
    val hasChildren: Boolean,
    val childrenIds: List<String>,
    val recruitmentOpen: Boolean,
    val recruitmentStatus: RecruitmentStatus = RecruitmentStatus.CLOSED,
    val currentRecruitmentCycleId: String? = null,
    val memberCount: Int,
    val createdAt: Long,
    val updatedAt: Long
)

data class ChildOrganization(
    val childId: String,
    val parentId: String,
    val name: String,
    val description: String,
    val bannerUrl: String,
    val logoUrl: String,
    val category: String, // E.g., "Competitive Programming", "Music"
    val recruitmentOpen: Boolean,
    val recruitmentStatus: RecruitmentStatus = RecruitmentStatus.CLOSED,
    val currentRecruitmentCycleId: String? = null
)

data class OrgAnnouncement(
    val id: String,
    val orgId: String, // Can be parent or child ID
    val title: String,
    val content: String,
    val authorName: String,
    val timestamp: Long,
    val isPinned: Boolean
)

data class OrgDiscussion(
    val id: String,
    val orgId: String,
    val authorId: String,
    val authorName: String,
    val title: String,
    val content: String,
    val timestamp: Long,
    val upvotes: Int,
    val isPinned: Boolean
)

data class OrgGalleryMedia(
    val id: String,
    val orgId: String,
    val albumName: String,
    val url: String,
    val isVideo: Boolean,
    val timestamp: Long
)

data class OrgResource(
    val id: String,
    val orgId: String,
    val title: String,
    val description: String = "",
    val subject: String = "",
    val type: String,
    val url: String,
    val addedBy: String,
    val timestamp: Long
)

data class OrgProject(
    val id: String,
    val orgId: String,
    val title: String,
    val description: String,
    val technologies: List<String>,
    val githubUrl: String,
    val demoUrl: String,
    val teamMembers: List<String>
)

data class OrgWallOfFame(
    val id: String,
    val orgId: String,
    val title: String, // e.g., "ICPC Regionalists"
    val studentName: String,
    val achievement: String,
    val year: String,
    val imageUrl: String
)

enum class OrgRole(val level: Int) {
    OVERALL_COORDINATOR(100),
    WING_COORDINATOR(80), // Maps to Club Coordinator, E-Cell Coordinator, etc.
    SENIOR_MEMBER(60),
    MEMBER(40),
    VOLUNTEER(20),
    APPLICANT(10)
}

enum class ApplicationStatus {
    PENDING,
    APPROVED,
    REJECTED
}

enum class MemberStatus {
    ACTIVE,
    INACTIVE,
    REMOVED
}

data class OrgMember(
    val memberId: String, // Usually the user's uid
    val userId: String,
    val organizationId: String,
    val childOrganizationId: String?, // Null if parent-level (e.g., Overall Axios Coordinator or overarching Axios Volunteer)
    val role: OrgRole,
    val status: MemberStatus,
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

data class OrgApplication(
    val applicationId: String,
    val cycleId: String,
    val userId: String,
    val applicantName: String = "",
    val organizationId: String,
    val childOrganizationId: String?,
    val targetRole: OrgRole = OrgRole.VOLUNTEER,
    val answers: Map<String, String>, // e.g. "skills" -> "Android, Kotlin", "why_join" -> "..."
    val status: ApplicationStatus,
    val appliedAt: Long,
    val reviewedBy: String?,
    val reviewedAt: Long?,
    val rejectionReason: String = "",
    val resumeUrl: String = "",
    val githubUrl: String = "",
    val portfolioUrl: String = ""
)

data class RecruitmentCycle(
    val cycleId: String,
    val orgId: String,
    val status: RecruitmentStatus = RecruitmentStatus.CLOSED,
    val targetRole: OrgRole = OrgRole.VOLUNTEER,
    val requiredCurrentRole: OrgRole? = null,
    val description: String = "",
    val deadline: Long? = null,
    val customQuestions: List<String> = emptyList(),
    val updatedBy: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

data class OrgTask(
    val id: String,
    val orgId: String,
    val title: String,
    val description: String,
    val assignedTo: String, // userId
    val assignedToName: String,
    val assignedBy: String,
    val deadline: Long,
    val status: TaskStatus = TaskStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis()
)

data class OrgAttendanceSession(
    val id: String,
    val orgId: String,
    val title: String, // e.g., "Weekly Meeting #3"
    val sessionType: AttendanceSessionType,
    val date: Long,
    val createdBy: String
)

data class OrgAttendanceRecord(
    val id: String,
    val sessionId: String,
    val orgId: String,
    val memberId: String,
    val memberName: String,
    val status: AttendanceStatus,
    val markedAt: Long = System.currentTimeMillis()
)

data class OrgContributionLog(
    val id: String,
    val orgId: String,
    val memberId: String,
    val action: ContributionAction,
    val points: Int,
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)
