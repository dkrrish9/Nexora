package com.example.nexora.features.clubs.domain.model

/**
 * Role-based permission system for the Clubs module.
 * Permissions are derived from the user's OrgRole — never hardcoded per-user.
 */
data class RolePermissions(
    val canViewDashboard: Boolean = false,
    val canApproveMembers: Boolean = false,
    val canRejectMembers: Boolean = false,
    val canPromoteMembers: Boolean = false,
    val canDemoteMembers: Boolean = false,
    val canRemoveMembers: Boolean = false,
    val canManageRoles: Boolean = false,
    val canCreateAnnouncements: Boolean = false,
    val canEditAnnouncements: Boolean = false,
    val canDeleteAnnouncements: Boolean = false,
    val canPinAnnouncements: Boolean = false,
    val canCreateDiscussion: Boolean = false,
    val canModerateDiscussions: Boolean = false,
    val canDeleteDiscussions: Boolean = false,
    val canPinDiscussions: Boolean = false,
    val canLockDiscussions: Boolean = false,
    val canAssignTasks: Boolean = false,
    val canMarkAttendance: Boolean = false,
    val canManageProjects: Boolean = false,
    val canApproveProjects: Boolean = false,
    val canManageGallery: Boolean = false,
    val canManageResources: Boolean = false,
    val canManageWallOfFame: Boolean = false,
    val canManageEvents: Boolean = false,
    val canViewAnalytics: Boolean = false,
    val canManageRecruitment: Boolean = false,
    val canAssignCoordinators: Boolean = false,
    val canManageAllWings: Boolean = false,
    val canUploadResources: Boolean = false,
    val canManageApplications: Boolean = false
)

/**
 * Returns the permission set for a given OrgRole.
 * Overall Coordinators inherit all Wing Coordinator permissions plus cross-wing management.
 */
fun OrgRole.permissions(): RolePermissions = when (this) {
    OrgRole.OVERALL_COORDINATOR -> RolePermissions(
        canViewDashboard = true,
        canApproveMembers = true,
        canRejectMembers = true,
        canPromoteMembers = true,
        canDemoteMembers = true,
        canRemoveMembers = true,
        canManageRoles = true,
        canCreateAnnouncements = true,
        canEditAnnouncements = true,
        canDeleteAnnouncements = true,
        canPinAnnouncements = true,
        canCreateDiscussion = true,
        canModerateDiscussions = true,
        canDeleteDiscussions = true,
        canPinDiscussions = true,
        canLockDiscussions = true,
        canAssignTasks = true,
        canMarkAttendance = true,
        canManageProjects = true,
        canApproveProjects = true,
        canManageGallery = true,
        canManageResources = true,
        canManageWallOfFame = true,
        canManageEvents = true,
        canViewAnalytics = true,
        canManageRecruitment = true,
        canAssignCoordinators = true,
        canManageAllWings = true,
        canUploadResources = true,
        canManageApplications = true
    )

    OrgRole.WING_COORDINATOR -> RolePermissions(
        canViewDashboard = true,
        canApproveMembers = true,
        canRejectMembers = true,
        canPromoteMembers = true,
        canDemoteMembers = true,
        canRemoveMembers = true,
        canManageRoles = false,
        canCreateAnnouncements = true,
        canEditAnnouncements = true,
        canDeleteAnnouncements = true,
        canPinAnnouncements = true,
        canCreateDiscussion = true,
        canModerateDiscussions = true,
        canDeleteDiscussions = true,
        canPinDiscussions = true,
        canLockDiscussions = true,
        canAssignTasks = true,
        canMarkAttendance = true,
        canManageProjects = true,
        canApproveProjects = true,
        canManageGallery = true,
        canManageResources = true,
        canManageWallOfFame = true,
        canManageEvents = true,
        canViewAnalytics = true,
        canManageRecruitment = true,
        canAssignCoordinators = false,
        canManageAllWings = false,
        canUploadResources = true,
        canManageApplications = true
    )

    OrgRole.SENIOR_MEMBER -> RolePermissions(
        canViewDashboard = true,
        canApproveMembers = true, // Seniors can approve 1st year volunteers
        canRejectMembers = false,
        canPromoteMembers = false,
        canDemoteMembers = false,
        canRemoveMembers = false,
        canManageRoles = false,
        canCreateAnnouncements = true,
        canEditAnnouncements = true,
        canDeleteAnnouncements = true,
        canPinAnnouncements = true,
        canCreateDiscussion = true,
        canModerateDiscussions = true,
        canDeleteDiscussions = true,
        canPinDiscussions = false,
        canLockDiscussions = false,
        canAssignTasks = false,
        canMarkAttendance = false,
        canManageProjects = true,
        canApproveProjects = false,
        canManageGallery = true,
        canManageResources = true,
        canManageWallOfFame = false,
        canManageEvents = false,
        canViewAnalytics = false,
        canManageRecruitment = false,
        canAssignCoordinators = false,
        canManageAllWings = false,
        canUploadResources = true,
        canManageApplications = true
    )

    OrgRole.MEMBER -> RolePermissions(
        canViewDashboard = true,
        canCreateDiscussion = true,
        canDeleteDiscussions = true,
        canUploadResources = true,
        canManageResources = true,
        canManageGallery = true,
        canCreateAnnouncements = true,
        canDeleteAnnouncements = true,
        canPinAnnouncements = true,
        canManageApplications = true
    )

    OrgRole.VOLUNTEER -> RolePermissions(
        canCreateDiscussion = true
    )

    OrgRole.APPLICANT -> RolePermissions()
}

enum class TaskStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    LATE
}

enum class AttendanceStatus {
    PRESENT,
    ABSENT,
    LATE
}

enum class AttendanceSessionType {
    MEETING,
    WORKSHOP,
    PRACTICE_SESSION,
    BOOTCAMP
}

enum class ContributionAction(val points: Int) {
    ANNOUNCEMENT_POSTED(10),
    DISCUSSION_STARTED(5),
    WORKSHOP_CONDUCTED(50),
    PROJECT_UPLOADED(30),
    HACKATHON_ORGANIZED(100),
    EVENT_PARTICIPATED(15),
    RESOURCE_UPLOADED(10),
    GALLERY_UPLOADED(5),
    TASK_COMPLETED(20)
}
