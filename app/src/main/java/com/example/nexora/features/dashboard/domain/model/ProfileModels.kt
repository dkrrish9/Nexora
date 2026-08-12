package com.example.nexora.features.dashboard.domain.model

enum class SkillCategory(val displayName: String) {
    PROGRAMMING_LANGUAGES("Programming Languages"),
    FRAMEWORKS("Frameworks"),
    DATABASES("Databases"),
    TOOLS("Tools"),
    AI_ML("AI / ML"),
    DESIGN("Design"),
    CLOUD("Cloud"),
    OTHER("Other")
}

enum class SkillProficiency(val displayName: String, val level: Float) {
    BEGINNER("Beginner", 0.25f),
    INTERMEDIATE("Intermediate", 0.50f),
    ADVANCED("Advanced", 0.75f),
    EXPERT("Expert", 1.0f)
}

data class Skill(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val category: SkillCategory = SkillCategory.OTHER,
    val proficiency: SkillProficiency = SkillProficiency.BEGINNER
)

enum class AchievementCategory(val displayName: String) {
    ACADEMIC("Academic"),
    HACKATHON("Hackathon"),
    CODING("Coding"),
    RESEARCH("Research"),
    SPORTS("Sports"),
    CULTURAL("Cultural"),
    ENTREPRENEURSHIP("Entrepreneurship"),
    OPEN_SOURCE("Open Source"),
    OTHER("Other")
}

data class Achievement(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: AchievementCategory = AchievementCategory.OTHER,
    val description: String = "",
    val date: String = "",
    val certificateImageUrl: String = "",
    val certificatePdfUrl: String = "",
    val issuedBy: String = ""
)

enum class RoleRequestType(val displayName: String) {
    CR("Class Representative (CR)"),
    MESS_COMMITTEE("Mess Committee"),
    EVENT_MANAGER("Event Manager"),
    SENIOR_EVENT_MANAGER("Senior Event Manager")
}

enum class RoleRequestStatus(val displayName: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected")
}

data class RoleRequest(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val requestedRole: String = "",
    val organization: String = "",
    val reason: String = "",
    val supportingDocumentUrl: String = "",
    val status: RoleRequestStatus = RoleRequestStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val reviewedAt: Long? = null,
    val reviewedBy: String? = null
)

data class PrivacySettings(
    val userId: String = "",
    val isPublicProfile: Boolean = true,
    val showSkills: Boolean = true,
    val showAchievements: Boolean = true,
    val showPhoneNumber: Boolean = false,
    val showEmail: Boolean = true,
    val showCommunityProfile: Boolean = true,
    val showLinkedAccounts: Boolean = true
)

data class NotificationPreferences(
    val userId: String = "",
    val assignments: Boolean = true,
    val exams: Boolean = true,
    val events: Boolean = true,
    val clubs: Boolean = true,
    val community: Boolean = true,
    val marketplace: Boolean = true,
    val lostAndFound: Boolean = true,
    val placement: Boolean = true,
    val generalAnnouncements: Boolean = true
)

data class LinkedAccounts(
    val userId: String = "",
    val githubUrl: String = "",
    val linkedinUrl: String = "",
    val portfolioUrl: String = "",
    val leetcodeUrl: String = "",
    val codeforcesUrl: String = "",
    val codechefUrl: String = "",
    val hackerrankUrl: String = ""
)

data class ProfileCompleteness(
    val percentage: Int = 0,
    val missingItems: List<String> = emptyList()
)
