package com.example.nexora.features.clubs.data.remote.dto

data class ClubApplicationDto(
    val id: String = "",
    val clubId: String = "",
    val applicantId: String = "",
    val applicantName: String = "",
    val rollNumber: String = "",
    val branch: String = "",
    val year: String = "",
    val phone: String = "",
    val whyJoin: String = "",
    val previousExperience: String = "",
    val status: String = "PENDING",
    val timestamp: Long = 0L
)
