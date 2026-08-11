package com.example.nexora.features.dashboard.domain.repository

import com.example.nexora.features.dashboard.domain.model.AppFeedback
import kotlinx.coroutines.flow.Flow

interface FeedbackRepository {
    fun getBugReports(): Flow<List<AppFeedback>>
    fun getAppReviews(): Flow<List<AppFeedback>>
    suspend fun submitFeedback(feedback: AppFeedback): Result<Unit>
    suspend fun updateFeedbackStatus(feedbackId: String, status: String): Result<Unit>
    suspend fun deleteFeedback(feedbackId: String): Result<Unit>
}
