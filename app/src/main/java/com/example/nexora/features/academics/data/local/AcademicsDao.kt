package com.example.nexora.features.academics.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nexora.features.academics.data.local.entities.AssignmentEntity
import com.example.nexora.features.academics.data.local.entities.AttendanceEntity
import com.example.nexora.features.academics.data.local.entities.ExamScheduleEntity
import com.example.nexora.features.academics.data.local.entities.GradeEntity
import com.example.nexora.features.academics.data.local.entities.SubjectEntity
import com.example.nexora.features.academics.data.local.entities.TimetableEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AcademicsDao {
    // Timetable
    @Query("SELECT * FROM timetable_entries WHERE batchId = :batchId")
    fun getTimetableForBatch(batchId: String): Flow<List<TimetableEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableEntries(entries: List<TimetableEntity>)
    
    @Query("DELETE FROM timetable_entries WHERE id = :id")
    suspend fun deleteTimetableEntry(id: String)
    
    @Query("DELETE FROM timetable_entries WHERE batchId = :batchId")
    suspend fun clearTimetableForBatch(batchId: String)

    // Attendance
    @Query("SELECT * FROM attendance_records WHERE batchId = :batchId")
    fun getAttendanceForBatch(batchId: String): Flow<List<AttendanceEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceRecords(records: List<AttendanceEntity>)

    // Assignments
    @Query("SELECT * FROM assignments WHERE batchId = :batchId")
    fun getAssignmentsForBatch(batchId: String): Flow<List<AssignmentEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignments(assignments: List<AssignmentEntity>)

    @Query("DELETE FROM assignments WHERE id = :id")
    suspend fun deleteAssignment(id: String)
    
    @Query("DELETE FROM assignments WHERE batchId = :batchId")
    suspend fun clearAssignmentsForBatch(batchId: String)

    // Subjects
    @Query("SELECT * FROM subjects WHERE batchId = :batchId")
    fun getSubjectsForBatch(batchId: String): Flow<List<SubjectEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<SubjectEntity>)

    // Exams
    @Query("SELECT * FROM exam_schedules WHERE batchId = :batchId ORDER BY date ASC")
    fun getExamSchedulesForBatch(batchId: String): Flow<List<ExamScheduleEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamSchedules(exams: List<ExamScheduleEntity>)

    // Grades (Local only)
    @Query("SELECT * FROM grades")
    fun getAllGrades(): Flow<List<GradeEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrade(grade: GradeEntity)
    
    @Query("DELETE FROM grades WHERE id = :id")
    suspend fun deleteGrade(id: String)
}
