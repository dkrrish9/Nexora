package com.example.nexora.features.academics.domain.repository

import com.example.nexora.features.academics.domain.model.PersonalActivity
import com.example.nexora.features.academics.domain.model.PersonalAttendanceRecord
import kotlinx.coroutines.flow.Flow

interface PersonalAttendanceRepository {
    suspend fun addActivity(uid: String, activity: PersonalActivity)
    suspend fun deleteActivity(uid: String, activityId: String)
    fun observeActivities(uid: String): Flow<List<PersonalActivity>>
    
    suspend fun addAttendanceRecord(uid: String, record: PersonalAttendanceRecord)
    suspend fun deleteAttendanceRecord(uid: String, activityId: String, recordId: String)
    fun observeAttendanceRecords(uid: String, activityId: String): Flow<List<PersonalAttendanceRecord>>
    fun observeAllAttendanceRecords(uid: String): Flow<List<PersonalAttendanceRecord>>
}
