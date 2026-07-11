package com.example.nexora.features.clubs.domain.model

data class ClubApplication(
    val id: String,
    val clubId: String,
    val applicantId: String,
    val applicantName: String,
    val rollNumber: String,
    val branch: String,
    val year: String,
    val phone: String,
    val whyJoin: String,
    val previousExperience: String,
    val status: ApplicationStatus = ApplicationStatus.PENDING,
    val timestamp: Long
)

enum class ApplicationStatus {
    PENDING,
    ACCEPTED,
    REJECTED
}
