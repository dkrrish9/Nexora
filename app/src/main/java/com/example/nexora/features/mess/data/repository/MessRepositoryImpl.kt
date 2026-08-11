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
import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.WorkManager
import com.example.nexora.data.local.PendingSyncDao
import com.example.nexora.data.local.PendingSyncEntity
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: MessDao,
    private val remoteDataSource: FirestoreMessDataSource,
    private val pendingSyncDao: PendingSyncDao
) : MessRepository {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private suspend inline fun <reified T> queueAction(actionType: String, data: T) {
        val serialized = moshi.adapter(T::class.java).toJson(data)
        pendingSyncDao.insertAction(
            PendingSyncEntity(
                actionType = actionType,
                serializedData = serialized
            )
        )
        triggerImmediateSync()
    }

    private fun triggerImmediateSync() {
        try {
            val workManager = WorkManager.getInstance(context)
            val oneTimeRequest = androidx.work.OneTimeWorkRequestBuilder<com.example.nexora.core.sync.SyncWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            workManager.enqueue(oneTimeRequest)
        } catch (e: Exception) {
            Log.e("MessRepository", "Failed to trigger WorkManager", e)
        }
    }

    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        // Start syncing remote data to local room db
        scope.launch {
            remoteDataSource.observeMeals()
                .retryWhen { cause, _ -> 
                    android.util.Log.e("MessRepository", "Failed", cause)
                    kotlinx.coroutines.delay(5000)
                    true
                }
                .collect { meals ->
                    dao.updateMeals(meals)
                }
        }
        
        scope.launch {
            remoteDataSource.observeAnnouncements()
                .retryWhen { cause, _ -> 
                    android.util.Log.e("MessRepository", "Failed", cause)
                    kotlinx.coroutines.delay(5000)
                    true
                }
                .collect { items ->
                    dao.updateAnnouncements(items)
                }
        }
        
        scope.launch {
            remoteDataSource.observeTimings()
                .retryWhen { cause, _ -> 
                    android.util.Log.e("MessRepository", "Failed", cause)
                    kotlinx.coroutines.delay(5000)
                    true
                }
                .collect { items ->
                    dao.updateTimings(items)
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
        return dao.observeAnnouncements().map { list ->
            val now = System.currentTimeMillis()
            list.map { it.toDomain() }.filter { announcement ->
                announcement.expiresAt == null || announcement.expiresAt > now
            }
        }
    }

    override fun observeTimings(): Flow<List<MessTiming>> {
        return dao.observeTimings().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun submitFeedback(feedback: Feedback): Result<Unit> {
        return try {
            val finalId = if (feedback.feedbackId.isBlank()) "feed_" + System.currentTimeMillis() else feedback.feedbackId
            val finalFeedback = feedback.copy(feedbackId = finalId)
            // Save locally if there's any local storage (though feedback isn't cached locally in messDao, we can queue it)
            queueAction("SUBMIT_FEEDBACK", finalFeedback)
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
