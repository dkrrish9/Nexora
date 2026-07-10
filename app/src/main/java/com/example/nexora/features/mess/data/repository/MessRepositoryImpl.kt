package com.example.nexora.features.mess.data.repository

import com.example.nexora.features.mess.data.local.MessDao
import com.example.nexora.features.mess.data.remote.FirestoreMessDataSource
import com.example.nexora.features.mess.domain.model.Announcement
import com.example.nexora.features.mess.domain.model.DayOfWeek
import com.example.nexora.features.mess.domain.model.Feedback
import com.example.nexora.features.mess.domain.model.Meal
import com.example.nexora.features.mess.domain.model.MessTiming
import com.example.nexora.features.mess.domain.repository.MessRepository
import com.example.nexora.features.mess.data.mapper.toDomain
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessRepositoryImpl @Inject constructor(
    private val dao: MessDao,
    private val remoteDataSource: FirestoreMessDataSource
) : MessRepository {

    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        // Start syncing remote data to local room db
        scope.launch {
            remoteDataSource.observeMeals().collect { meals ->
                dao.insertMeals(meals)
            }
        }
        
        scope.launch {
            remoteDataSource.observeAnnouncements().collect { items ->
                dao.insertAnnouncements(items)
            }
        }
        
        scope.launch {
            remoteDataSource.observeTimings().collect { items ->
                dao.insertTimings(items)
            }
        }
    }

    override fun observeMenuByDay(day: DayOfWeek): Flow<List<Meal>> {
        return dao.observeMealsByDay(day.name).map { list -> list.map { it.toDomain() } }
    }

    override fun observeWeeklyMenu(): Flow<List<Meal>> {
        return dao.observeAllMeals().map { list -> list.map { it.toDomain() } }
    }

    override fun observeAnnouncements(): Flow<List<Announcement>> {
        return dao.observeAnnouncements().map { list -> list.map { it.toDomain() } }
    }

    override fun observeTimings(): Flow<List<MessTiming>> {
        return dao.observeTimings().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun submitFeedback(feedback: Feedback): Result<Unit> {
        return try {
            remoteDataSource.submitFeedback(feedback)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getFeedbackForMeal(mealName: String): Result<List<Feedback>> {
        return try {
            val result = remoteDataSource.getFeedbackForMeal(mealName)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getStudentFeedback(studentId: String): Result<List<Feedback>> {
        return try {
            val result = remoteDataSource.getStudentFeedback(studentId)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAllFeedback(): Result<List<Feedback>> {
        return try {
            val result = remoteDataSource.getAllFeedback()
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteFeedback(feedbackId: String): Result<Unit> {
        return try {
            remoteDataSource.deleteFeedback(feedbackId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addMeal(meal: Meal): Result<Unit> {
        return try {
            remoteDataSource.addMeal(meal)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateMeal(meal: Meal): Result<Unit> {
        return addMeal(meal) // Firestore set() is basically an upsert
    }

    override suspend fun deleteMeal(mealId: String): Result<Unit> {
        return try {
            remoteDataSource.deleteMeal(mealId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun postAnnouncement(announcement: Announcement): Result<Unit> {
        return try {
            remoteDataSource.addAnnouncement(announcement)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteAnnouncement(announcementId: String): Result<Unit> {
        return try {
            remoteDataSource.deleteAnnouncement(announcementId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateTiming(timing: MessTiming): Result<Unit> {
        return try {
            remoteDataSource.updateTiming(timing)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
