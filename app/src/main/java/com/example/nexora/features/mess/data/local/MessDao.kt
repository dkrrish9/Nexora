package com.example.nexora.features.mess.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MessDao {
    
    // Meals
    @Query("SELECT * FROM mess_meals WHERE day = :day ORDER BY type ASC")
    fun observeMealsByDay(day: String): Flow<List<MealEntity>>

    @Query("SELECT * FROM mess_meals")
    fun observeAllMeals(): Flow<List<MealEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeals(meals: List<MealEntity>)

    @Query("DELETE FROM mess_meals")
    suspend fun clearAllMeals()

    // Timings
    @Query("SELECT * FROM mess_timings")
    fun observeTimings(): Flow<List<TimingEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimings(timings: List<TimingEntity>)
    
    @Query("DELETE FROM mess_timings")
    suspend fun clearTimings()

    // Announcements
    @Query("SELECT * FROM mess_announcements ORDER BY date DESC")
    fun observeAnnouncements(): Flow<List<AnnouncementEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncements(announcements: List<AnnouncementEntity>)
    
    @Query("DELETE FROM mess_announcements")
    suspend fun clearAnnouncements()

    @Transaction
    suspend fun updateMeals(meals: List<MealEntity>) {
        clearAllMeals()
        insertMeals(meals)
    }

    @Transaction
    suspend fun updateTimings(timings: List<TimingEntity>) {
        clearTimings()
        insertTimings(timings)
    }

    @Transaction
    suspend fun updateAnnouncements(announcements: List<AnnouncementEntity>) {
        clearAnnouncements()
        insertAnnouncements(announcements)
    }
}
