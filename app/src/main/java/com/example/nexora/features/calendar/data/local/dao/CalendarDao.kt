package com.example.nexora.features.calendar.data.local.dao

import androidx.room.*
import com.example.nexora.features.calendar.data.local.entities.HolidayEntity
import com.example.nexora.features.calendar.data.local.entities.PersonalTaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarDao {
    // Holidays
    @Query("SELECT * FROM holidays")
    fun observeHolidays(): Flow<List<HolidayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHolidays(holidays: List<HolidayEntity>)

    @Query("DELETE FROM holidays")
    suspend fun clearHolidays()

    @Query("DELETE FROM holidays WHERE id = :holidayId")
    suspend fun deleteHoliday(holidayId: String)

    // Personal Tasks
    @Query("SELECT * FROM personal_tasks WHERE userId = :userId")
    fun observePersonalTasks(userId: String): Flow<List<PersonalTaskEntity>>

    @Query("DELETE FROM personal_tasks WHERE userId = :userId")
    suspend fun clearPersonalTasksForUser(userId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersonalTask(task: PersonalTaskEntity)

    @Delete
    suspend fun deletePersonalTask(task: PersonalTaskEntity)

    @Query("DELETE FROM personal_tasks WHERE id = :taskId")
    suspend fun deletePersonalTaskById(taskId: String)

    @Query("SELECT * FROM personal_tasks WHERE id = :id LIMIT 1")
    suspend fun getPersonalTaskById(id: String): PersonalTaskEntity?
}
