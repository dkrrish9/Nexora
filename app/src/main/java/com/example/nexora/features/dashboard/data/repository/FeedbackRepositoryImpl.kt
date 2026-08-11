package com.example.nexora.features.dashboard.data.repository

import com.example.nexora.features.dashboard.domain.model.AppFeedback
import com.example.nexora.features.dashboard.domain.model.FeedbackType
import com.example.nexora.features.dashboard.domain.repository.FeedbackRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import java.util.UUID

class FeedbackRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : FeedbackRepository {

    private val feedbackCollection = firestore.collection("app_feedback")

    override fun getBugReports(): Flow<List<AppFeedback>> = callbackFlow {
        val listener = feedbackCollection
            .whereEqualTo("type", FeedbackType.BUG_REPORT.name)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    val reports = snapshot.documents.mapNotNull { it.toObject(AppFeedback::class.java) }
                    trySend(reports.sortedByDescending { it.timestamp })
                }
            }
        awaitClose { listener.remove() }
    }

    override fun getAppReviews(): Flow<List<AppFeedback>> = callbackFlow {
        val listener = feedbackCollection
            .whereEqualTo("type", FeedbackType.APP_REVIEW.name)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    val reviews = snapshot.documents.mapNotNull { it.toObject(AppFeedback::class.java) }
                    trySend(reviews.sortedByDescending { it.timestamp })
                }
            }
        awaitClose { listener.remove() }
    }

    override suspend fun submitFeedback(feedback: AppFeedback): Result<Unit> {
        return try {
            val feedbackId = if (feedback.id.isBlank()) UUID.randomUUID().toString() else feedback.id
            val finalFeedback = feedback.copy(id = feedbackId, timestamp = System.currentTimeMillis())
            
            feedbackCollection.document(feedbackId).set(finalFeedback).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateFeedbackStatus(feedbackId: String, status: String): Result<Unit> {
        return try {
            feedbackCollection.document(feedbackId).update("status", status).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteFeedback(feedbackId: String): Result<Unit> {
        return try {
            feedbackCollection.document(feedbackId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
