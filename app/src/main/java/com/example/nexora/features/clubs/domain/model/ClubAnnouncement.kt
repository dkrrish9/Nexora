package com.example.nexora.features.clubs.domain.model

data class ClubAnnouncement(
    val id: String,
    val clubId: String,
    val title: String,
    val content: String,
    val timestamp: Long,
    val authorId: String,
    val authorName: String
)
