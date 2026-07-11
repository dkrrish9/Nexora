package com.example.nexora.features.clubs.data.remote.dto

data class ClubDto(
    val id: String = "",
    val name: String = "",
    val category: String = "",
    val parentOrganization: String? = null,
    val description: String = "",
    val vision: String = "",
    val mission: String = "",
    val bannerUrl: String = "",
    val logoUrl: String = "",
    val facultyCoordinatorName: String = "",
    val facultyCoordinatorEmail: String = "",
    val contactEmail: String = "",
    val socialLinks: Map<String, String> = emptyMap(),
    val recruitmentStatus: String = "CLOSED",
    val membersCount: Int = 0
)
