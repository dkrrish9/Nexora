package com.example.nexora.features.academics.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Upsert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nexora.features.academics.data.local.entities.PersonalActivityEntity
import com.example.nexora.features.academics.data.local.entities.PersonalAttendanceRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonalAttendanceDao {
    @Upsert
    suspend fun insertActivities(activities: List<PersonalActivityEntity>)

    @Query("DELETE FROM personal_activities WHERE uid = :uid AND id = :activityId")
    suspend fun deleteActivity(uid: String, activityId: String)

    @Query("SELECT * FROM personal_activities WHERE uid = :uid ORDER BY createdAt DESC")
    fun observeActivities(uid: String): Flow<List<PersonalActivityEntity>>

    @Upsert
    suspend fun insertRecords(records: List<PersonalAttendanceRecordEntity>)

    @Query("DELETE FROM personal_attendance_records WHERE uid = :uid AND id = :recordId AND activityId = :activityId")
    suspend fun deleteRecord(uid: String, activityId: String, recordId: String)

    @Query("SELECT * FROM personal_attendance_records WHERE uid = :uid AND activityId = :activityId ORDER BY date DESC")
    fun observeRecords(uid: String, activityId: String): Flow<List<PersonalAttendanceRecordEntity>>
    
    @Query("SELECT * FROM personal_attendance_records WHERE uid = :uid ORDER BY date DESC")
    fun observeAllRecords(uid: String): Flow<List<PersonalAttendanceRecordEntity>>
}
