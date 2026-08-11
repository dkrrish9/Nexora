package com.example.nexora.features.dashboard.domain.model

enum class FeedbackType {
    BUG_REPORT,
    APP_REVIEW
}

data class AppFeedback(
    val id: String = "",
    val userId: String = "",
    val type: FeedbackType = FeedbackType.BUG_REPORT,
    val message: String = "",
    val rating: Int? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "PENDING", // PENDING, REVIEWED, RESOLVED
    val userEmail: String = "",
    val userName: String = ""
)
