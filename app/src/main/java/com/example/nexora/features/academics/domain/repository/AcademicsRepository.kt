package com.example.nexora.features.academics.domain.repository

import com.example.nexora.features.academics.domain.model.*
import kotlinx.coroutines.flow.Flow
import android.net.Uri

interface AcademicsRepository {
    // Timetable
    fun observeTimetable(batchId: String, isGlobal: Boolean = false): Flow<List<TimetableEntry>>
    suspend fun addTimetableEntry(entry: TimetableEntry): Result<Unit>
    suspend fun deleteTimetableEntry(entryId: String): Result<Unit>
    
    // Attendance
    fun observeAttendance(studentId: String, isGlobal: Boolean = false): Flow<List<AttendanceRecord>>
    suspend fun markAttendance(record: AttendanceRecord): Result<Unit>

    // Assignments
    fun observeAssignments(batchId: String, isGlobal: Boolean = false): Flow<List<Assignment>>
    suspend fun uploadAssignment(assignment: Assignment, fileUri: Uri?): Result<Unit>
    suspend fun deleteAssignment(assignmentId: String, fileUrl: String?): Result<Unit>

    // Subjects
    fun observeSubjects(batchId: String): Flow<List<Subject>>

    // Exams
    fun observeExamSchedules(batchId: String): Flow<List<ExamSchedule>>

    // Grades (Local Only)
    fun observeGrades(): Flow<List<Grade>>
    suspend fun addGrade(grade: Grade)
    suspend fun deleteGrade(gradeId: String)
}
