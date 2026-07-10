package com.example.nexora.features.mess.data.remote

import com.example.nexora.features.mess.domain.model.Announcement
import com.example.nexora.features.mess.domain.model.Feedback
import com.example.nexora.features.mess.domain.model.Meal
import com.example.nexora.features.mess.domain.model.MessTiming
import com.example.nexora.features.mess.data.mapper.toFirestoreMap
import com.example.nexora.features.mess.data.mapper.toMealEntity
import com.example.nexora.features.mess.data.mapper.toAnnouncementEntity
import com.example.nexora.features.mess.data.mapper.toTimingEntity
import com.example.nexora.features.mess.data.local.MealEntity
import com.example.nexora.features.mess.data.local.AnnouncementEntity
import com.example.nexora.features.mess.data.local.TimingEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreMessDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun observeMeals(): Flow<List<MealEntity>> = callbackFlow {
        val listener = firestore.collection("mess/menus/meals")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val meals = snapshot?.documents?.map { doc ->
                    val data = doc.data ?: emptyMap<String, Any?>()
                    data.toMealEntity().copy(mealId = doc.id)
                } ?: emptyList()
                
                trySend(meals)
            }
        
        awaitClose { listener.remove() }
    }

    fun observeAnnouncements(): Flow<List<AnnouncementEntity>> = callbackFlow {
        val listener = firestore.collection("mess/announcements/items")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val items = snapshot?.documents?.map { doc ->
                    val data = doc.data ?: emptyMap<String, Any?>()
                    data.toAnnouncementEntity().copy(announcementId = doc.id)
                } ?: emptyList()
                
                trySend(items)
            }
        
        awaitClose { listener.remove() }
    }

    fun observeTimings(): Flow<List<TimingEntity>> = callbackFlow {
        val listener = firestore.collection("mess/timings/items")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val items = snapshot?.documents?.map { doc ->
                    val data = doc.data ?: emptyMap<String, Any?>()
                    data.toTimingEntity().copy(timingId = doc.id)
                } ?: emptyList()
                
                trySend(items)
            }
        
        awaitClose { listener.remove() }
    }

    suspend fun addMeal(meal: Meal) {
        firestore.collection("mess/menus/meals")
            .document(meal.mealId)
            .set(meal.toFirestoreMap())
            .await()
    }

    suspend fun deleteMeal(mealId: String) {
        firestore.collection("mess/menus/meals")
            .document(mealId)
            .delete()
            .await()
    }

    suspend fun addAnnouncement(announcement: Announcement) {
        firestore.collection("mess/announcements/items")
            .document(announcement.announcementId)
            .set(announcement.toFirestoreMap())
            .await()
    }

    suspend fun deleteAnnouncement(announcementId: String) {
        firestore.collection("mess/announcements/items")
            .document(announcementId)
            .delete()
            .await()
    }

    suspend fun updateTiming(timing: MessTiming) {
        firestore.collection("mess/timings/items")
            .document(timing.timingId)
            .set(timing.toFirestoreMap())
            .await()
    }

    suspend fun submitFeedback(feedback: Feedback) {
        val data = mapOf(
            "feedbackId" to feedback.feedbackId,
            "studentId" to feedback.studentId,
            "studentName" to feedback.studentName,
            "rollNumber" to feedback.rollNumber,
            "branch" to feedback.branch,
            "year" to feedback.year,
            "section" to feedback.section,
            "hostelStatus" to feedback.hostelStatus,
            "mealName" to feedback.mealName,
            "rating" to feedback.rating,
            "comment" to feedback.comment,
            "createdAt" to feedback.createdAt
        )
        firestore.collection("mess/feedback/items")
            .document(feedback.feedbackId)
            .set(data)
            .await()
    }
    
    suspend fun getFeedbackForMeal(mealName: String): List<Feedback> {
        val snapshot = firestore.collection("mess/feedback/items")
            .whereEqualTo("mealName", mealName)
            .get()
            .await()
            
        return snapshot.documents.mapNotNull { doc ->
            parseFeedbackDocument(doc)
        }
    }

    suspend fun getStudentFeedback(studentId: String): List<Feedback> {
        val snapshot = firestore.collection("mess/feedback/items")
            .whereEqualTo("studentId", studentId)
            .get()
            .await()
            
        return snapshot.documents.mapNotNull { doc ->
            parseFeedbackDocument(doc)
        }
    }

    suspend fun getAllFeedback(): List<Feedback> {
        val snapshot = firestore.collection("mess/feedback/items")
            .get()
            .await()
            
        return snapshot.documents.mapNotNull { doc ->
            parseFeedbackDocument(doc)
        }
    }

    suspend fun deleteFeedback(feedbackId: String) {
        firestore.collection("mess/feedback/items")
            .document(feedbackId)
            .delete()
            .await()
    }

    private fun parseFeedbackDocument(doc: com.google.firebase.firestore.DocumentSnapshot): Feedback? {
        return try {
            Feedback(
                feedbackId = doc.getString("feedbackId") ?: "",
                studentId = doc.getString("studentId") ?: "",
                studentName = doc.getString("studentName") ?: "",
                rollNumber = doc.getString("rollNumber") ?: "",
                branch = doc.getString("branch") ?: "",
                year = doc.getLong("year")?.toInt() ?: 1,
                section = doc.getString("section") ?: "",
                hostelStatus = doc.getString("hostelStatus") ?: "",
                mealName = doc.getString("mealName") ?: "",
                rating = doc.getLong("rating")?.toInt() ?: 0,
                comment = doc.getString("comment") ?: "",
                createdAt = doc.getLong("createdAt") ?: 0L
            )
        } catch (e: Exception) {
            null
        }
    }
}
