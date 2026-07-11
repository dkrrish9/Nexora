package com.example.nexora.features.clubs.domain.model

data class ClubMember(
    val id: String, // Document ID
    val clubId: String,
    val userId: String,
    val name: String,
    val profilePictureUrl: String = "",
    val role: ClubRole = ClubRole.MEMBER,
    val timestamp: Long
)

enum class ClubRole {
    FACULTY_COORDINATOR,
    MANAGER,
    CORE_TEAM,
    MEMBER
}
