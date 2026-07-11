package com.example.nexora.features.clubs.data.remote.dto

data class ClubGalleryMediaDto(
    val id: String = "",
    val clubId: String = "",
    val url: String = "",
    val publicId: String = "",
    val isVideo: Boolean = false,
    val timestamp: Long = 0L
)
