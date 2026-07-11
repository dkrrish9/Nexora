package com.example.nexora.features.clubs.data.remote.dto

data class ClubAnnouncementDto(
    val id: String = "",
    val clubId: String = "",
    val title: String = "",
    val content: String = "",
    val timestamp: Long = 0L,
    val authorId: String = "",
    val authorName: String = ""
)
