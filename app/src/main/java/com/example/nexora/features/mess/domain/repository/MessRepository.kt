package com.example.nexora.features.mess.domain.repository

import com.example.nexora.features.mess.domain.model.Announcement
import com.example.nexora.features.mess.domain.model.DayOfWeek
import com.example.nexora.features.mess.domain.model.Feedback
import com.example.nexora.features.mess.domain.model.Meal
import com.example.nexora.features.mess.domain.model.MessTiming
import kotlinx.coroutines.flow.Flow

interface MessRepository {
    // Student - Observables (from Room)
    fun observeMenuByDay(day: DayOfWeek): Flow<List<Meal>>
    fun observeWeeklyMenu(): Flow<List<Meal>>
    fun observeAnnouncements(): Flow<List<Announcement>>
    fun observeTimings(): Flow<List<MessTiming>>
    
    // Feedback
    suspend fun submitFeedback(feedback: Feedback): Result<Unit>
    suspend fun getFeedbackForMeal(mealName: String): Result<List<Feedback>>
    suspend fun getStudentFeedback(studentId: String): Result<List<Feedback>>
    suspend fun getAllFeedback(): Result<List<Feedback>>
    suspend fun deleteFeedback(feedbackId: String): Result<Unit>

    // Committee - Management (write to Firestore)
    suspend fun addMeal(meal: Meal): Result<Unit>
    suspend fun updateMeal(meal: Meal): Result<Unit>
    suspend fun deleteMeal(mealId: String): Result<Unit>
    
    suspend fun postAnnouncement(announcement: Announcement): Result<Unit>
    suspend fun deleteAnnouncement(announcementId: String): Result<Unit>
    
    suspend fun updateTiming(timing: MessTiming): Result<Unit>
}
