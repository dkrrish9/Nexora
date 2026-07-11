package com.example.nexora.features.clubs.data.remote.dto

data class ClubMemberDto(
    val id: String = "",
    val clubId: String = "",
    val userId: String = "",
    val name: String = "",
    val profilePictureUrl: String = "",
    val role: String = "MEMBER",
    val timestamp: Long = 0L
)
