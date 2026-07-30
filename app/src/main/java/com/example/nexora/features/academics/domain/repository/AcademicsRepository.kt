package com.example.nexora.features.academics.domain.repository

import com.example.nexora.features.academics.domain.model.*
import kotlinx.coroutines.flow.Flow
import android.net.Uri

interface AcademicsRepository {
    // Timetable
    fun observeTimetable(branch: String, semester: Int, isGlobal: Boolean = false, scheduleAlarms: Boolean = false): Flow<List<TimetableEntry>>
    suspend fun addTimetableEntry(entry: TimetableEntry): Result<Unit>
    suspend fun updateTimetableEntry(entry: TimetableEntry): Result<Unit>
    suspend fun deleteTimetableEntry(entryId: String): Result<Unit>
    
    // Attendance
    fun observeAttendance(studentId: String, isGlobal: Boolean = false): Flow<List<AttendanceRecord>>
    suspend fun getAttendanceForClassAndSubject(branch: String, semester: Int, subjectName: String): Result<List<AttendanceRecord>>
    suspend fun markAttendance(record: AttendanceRecord): Result<Unit>
    suspend fun submitBulkAttendance(session: AttendanceSession, records: List<AttendanceRecord>): Result<Unit>
    fun observeAttendanceSessions(branch: String, semester: Int, subjectName: String): Flow<List<AttendanceSession>>
    suspend fun getSessionsForSubject(branch: String, semester: Int, subjectName: String): List<AttendanceSession>

    // Assignments
    fun observeAssignments(branch: String, semester: Int, isGlobal: Boolean = false): Flow<List<Assignment>>
    suspend fun uploadAssignment(assignment: Assignment, fileUri: Uri?): Result<Unit>
    suspend fun deleteAssignment(assignmentId: String, fileUrl: String?): Result<Unit>

    // Subjects
    fun observeSubjects(branch: String, semester: Int): Flow<List<Subject>>
    suspend fun addSubject(subject: Subject): Result<Unit>
    suspend fun updateSubject(subject: Subject): Result<Unit>
    suspend fun deleteSubject(subjectId: String): Result<Unit>

    // Exams
    fun observeExamSchedules(branch: String, semester: Int): Flow<List<ExamSchedule>>

    // Grades (Local Only)
    fun observeGrades(): Flow<List<Grade>>
    suspend fun addGrade(grade: Grade)
    suspend fun deleteGrade(gradeId: String)
}
