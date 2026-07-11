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
    @Query("SELECT * FROM timetable_entries WHERE branch = :branch AND semester = :semester")
    fun getTimetableForClass(branch: String, semester: Int): Flow<List<TimetableEntity>>
    
    @Query("SELECT * FROM timetable_entries")
    fun getAllTimetables(): Flow<List<TimetableEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableEntries(entries: List<TimetableEntity>)
    
    @Query("DELETE FROM timetable_entries WHERE id = :id")
    suspend fun deleteTimetableEntry(id: String)
    
    @Query("DELETE FROM timetable_entries WHERE branch = :branch AND semester = :semester")
    suspend fun clearTimetableForClass(branch: String, semester: Int)
    
    @Query("DELETE FROM timetable_entries")
    suspend fun clearAllTimetables()

    // Attendance
    @Query("SELECT * FROM attendance_records WHERE branch = :branch AND semester = :semester")
    fun getAttendanceForClass(branch: String, semester: Int): Flow<List<AttendanceEntity>>
    
    @Query("SELECT * FROM attendance_records")
    fun getAllAttendance(): Flow<List<AttendanceEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceRecords(records: List<AttendanceEntity>)
    
    @Query("DELETE FROM attendance_records WHERE branch = :branch AND semester = :semester")
    suspend fun clearAttendanceForClass(branch: String, semester: Int)
    
    @Query("DELETE FROM attendance_records")
    suspend fun clearAllAttendance()

    // Assignments
    @Query("SELECT * FROM assignments WHERE branch = :branch AND semester = :semester")
    fun getAssignmentsForClass(branch: String, semester: Int): Flow<List<AssignmentEntity>>
    
    @Query("SELECT * FROM assignments")
    fun getAllAssignments(): Flow<List<AssignmentEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignments(assignments: List<AssignmentEntity>)

    @Query("DELETE FROM assignments WHERE id = :id")
    suspend fun deleteAssignment(id: String)
    
    @Query("DELETE FROM assignments WHERE branch = :branch AND semester = :semester")
    suspend fun clearAssignmentsForClass(branch: String, semester: Int)
    
    @Query("DELETE FROM assignments")
    suspend fun clearAllAssignments()

    // Subjects
    @Query("SELECT * FROM subjects WHERE branch = :branch AND semester = :semester")
    fun getSubjectsForClass(branch: String, semester: Int): Flow<List<SubjectEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<SubjectEntity>)

    @Query("DELETE FROM subjects WHERE id = :subjectId")
    suspend fun deleteSubject(subjectId: String)

    // Exams
    @Query("SELECT * FROM exam_schedules ORDER BY date ASC")
    fun getAllExamSchedules(): Flow<List<ExamScheduleEntity>>

    @Query("SELECT * FROM exam_schedules WHERE branch = :branch AND semester = :semester ORDER BY date ASC")
    fun getExamSchedulesForClass(branch: String, semester: Int): Flow<List<ExamScheduleEntity>>
    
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
