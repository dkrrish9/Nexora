package com.example.nexora.features.calendar.domain.repository

import com.example.nexora.features.calendar.domain.model.CalendarItem
import com.example.nexora.features.calendar.domain.model.Holiday
import com.example.nexora.features.calendar.domain.model.PersonalTask
import kotlinx.coroutines.flow.Flow

interface CalendarRepository {
    // Aggregated Calendar Flow
    fun observeCalendar(branch: String, semester: Int, userId: String): Flow<List<CalendarItem>>

    // Holidays (Admin functionality)
    fun observeHolidays(): Flow<List<Holiday>>
    suspend fun saveHoliday(holiday: Holiday): Result<Unit>
    suspend fun deleteHoliday(holidayId: String): Result<Unit>

    // Personal Tasks
    fun observePersonalTasks(userId: String): Flow<List<PersonalTask>>
    suspend fun savePersonalTask(task: PersonalTask): Result<Unit>
    suspend fun deletePersonalTask(taskId: String): Result<Unit>
}
