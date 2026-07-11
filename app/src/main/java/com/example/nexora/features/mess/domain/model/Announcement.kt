package com.example.nexora.features.mess.domain.model

data class Announcement(
    val announcementId: String,
    val title: String,
    val description: String,
    val date: Long,
    val postedBy: String,
    val expiresAt: Long? = null
)
