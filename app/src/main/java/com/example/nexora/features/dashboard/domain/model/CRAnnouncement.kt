package com.example.nexora.features.dashboard.domain.model

data class CRAnnouncement(
    val id: String = "",
    val title: String,
    val content: String,
    val targetClass: String = "All Students",
    val postedByName: String,
    val postedByUid: String,
    val isUrgent: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
