package com.example.nexora.features.clubs.domain.model

data class ClubGalleryMedia(
    val id: String,
    val clubId: String,
    val url: String,
    val publicId: String, // from Cloudinary
    val isVideo: Boolean,
    val timestamp: Long
)
