package com.example.nexora.features.clubs.domain.model

data class Club(
    val id: String,
    val name: String,
    val category: String, // e.g., "Technical Society", "Entrepreneurship"
    val parentOrganization: String? = null, // e.g., "Cultural Club"
    val description: String,
    val vision: String = "",
    val mission: String = "",
    val bannerUrl: String = "",
    val logoUrl: String = "",
    val facultyCoordinatorName: String = "",
    val facultyCoordinatorEmail: String = "",
    val contactEmail: String = "",
    val socialLinks: Map<String, String> = emptyMap(),
    val recruitmentStatus: RecruitmentStatus = RecruitmentStatus.CLOSED,
    val membersCount: Int = 0
)

enum class RecruitmentStatus {
    OPEN,
    CLOSED,
    COMING_SOON
}
