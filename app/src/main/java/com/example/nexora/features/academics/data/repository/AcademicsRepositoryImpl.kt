package com.example.nexora.features.academics.data.repository

import android.net.Uri
import com.example.nexora.features.academics.data.local.AcademicsDao
import com.example.nexora.features.academics.data.local.entities.*
import com.example.nexora.features.academics.data.remote.FirestoreAcademicsDataSource
import com.example.nexora.features.academics.domain.model.*
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Singleton
class AcademicsRepositoryImpl @Inject constructor(
    private val academicsDao: AcademicsDao,
    private val firestoreDataSource: FirestoreAcademicsDataSource,
    private val firestore: FirebaseFirestore
) : AcademicsRepository {

    private val scope = CoroutineScope(Dispatchers.IO)
    private val activeListeners = mutableMapOf<String, ListenerRegistration>()

    // --- Timetable ---
    override fun observeTimetable(batchId: String): Flow<List<TimetableEntry>> {
        setupFirestoreListener("timetables", batchId, "entries") { documents ->
            val entries = documents.map { doc ->
                TimetableEntity(
                    id = doc.id,
                    subjectName = doc.getString("subjectName") ?: "",
                    facultyName = doc.getString("facultyName") ?: "",
                    roomNumber = doc.getString("roomNumber") ?: "",
                    dayOfWeek = doc.getLong("dayOfWeek")?.toInt() ?: 1,
                    startTime = doc.getString("startTime") ?: "",
                    endTime = doc.getString("endTime") ?: "",
                    isLab = doc.getBoolean("isLab") ?: false,
                    batchId = batchId
                )
            }
            scope.launch {
                academicsDao.clearTimetableForBatch(batchId)
                academicsDao.insertTimetableEntries(entries)
            }
        }
        return academicsDao.getTimetableForBatch(batchId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun addTimetableEntry(entry: TimetableEntry): Result<Unit> {
        val data = mapOf(
            "id" to entry.id,
            "subjectName" to entry.subjectName,
            "facultyName" to entry.facultyName,
            "roomNumber" to entry.roomNumber,
            "dayOfWeek" to entry.dayOfWeek,
            "startTime" to entry.startTime,
            "endTime" to entry.endTime,
            "isLab" to entry.isLab,
            "batchId" to entry.batchId
        )
        return firestoreDataSource.addTimetableEntry(entry.batchId, data)
    }

    override suspend fun deleteTimetableEntry(entryId: String): Result<Unit> {
        // Find batchId or just require batchId in parameter. For now, assuming we know the batchId from context or we just clear local
        academicsDao.deleteTimetableEntry(entryId)
        // Note: Real implementation would need batchId to delete from Firestore.
        return Result.success(Unit) // Placeholder
    }

    // --- Attendance ---
    override fun observeAttendance(batchId: String): Flow<List<AttendanceRecord>> {
        setupFirestoreListener("attendance", batchId, "records") { documents ->
            val records = documents.map { doc ->
                AttendanceEntity(
                    id = doc.id,
                    subjectName = doc.getString("subjectName") ?: "",
                    classesAttended = doc.getLong("classesAttended")?.toInt() ?: 0,
                    totalClasses = doc.getLong("totalClasses")?.toInt() ?: 0,
                    batchId = batchId,
                    studentId = doc.getString("studentId") ?: ""
                )
            }
            scope.launch {
                academicsDao.insertAttendanceRecords(records)
            }
        }
        return academicsDao.getAttendanceForBatch(batchId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun markAttendance(record: AttendanceRecord): Result<Unit> {
        val data = mapOf(
            "id" to record.id,
            "subjectName" to record.subjectName,
            "classesAttended" to record.classesAttended,
            "totalClasses" to record.totalClasses,
            "batchId" to record.batchId,
            "studentId" to record.studentId
        )
        return firestoreDataSource.markAttendance(record.batchId, data)
    }

    // --- Assignments ---
    override fun observeAssignments(batchId: String): Flow<List<Assignment>> {
        setupFirestoreListener("assignments", batchId, "records") { documents ->
            val assignments = documents.map { doc ->
                AssignmentEntity(
                    id = doc.id,
                    subjectName = doc.getString("subjectName") ?: "",
                    title = doc.getString("title") ?: "",
                    description = doc.getString("description") ?: "",
                    dueDate = doc.getLong("dueDate") ?: 0L,
                    priority = doc.getLong("priority")?.toInt() ?: 0,
                    uploadedBy = doc.getString("uploadedBy") ?: "",
                    fileUrl = doc.getString("fileUrl") ?: "",
                    batchId = batchId
                )
            }
            scope.launch {
                academicsDao.clearAssignmentsForBatch(batchId)
                academicsDao.insertAssignments(assignments)
            }
        }
        return academicsDao.getAssignmentsForBatch(batchId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun uploadAssignment(assignment: Assignment, fileUri: Uri?): Result<Unit> {
        var finalUrl = assignment.fileUrl
        if (fileUri != null) {
            val uploadResult = firestoreDataSource.uploadAssignmentPdf(assignment.batchId, fileUri)
            if (uploadResult.isSuccess) {
                finalUrl = uploadResult.getOrThrow()
            } else {
                return Result.failure(uploadResult.exceptionOrNull() ?: Exception("Upload failed"))
            }
        }
        val data = mapOf(
            "id" to assignment.id,
            "subjectName" to assignment.subjectName,
            "title" to assignment.title,
            "description" to assignment.description,
            "dueDate" to assignment.dueDate,
            "priority" to assignment.priority,
            "uploadedBy" to assignment.uploadedBy,
            "fileUrl" to finalUrl,
            "batchId" to assignment.batchId
        )
        return firestoreDataSource.addAssignment(assignment.batchId, data)
    }

    override suspend fun deleteAssignment(assignmentId: String, fileUrl: String?): Result<Unit> {
        academicsDao.deleteAssignment(assignmentId)
        // Need batchId for firestore deletion, assuming handled differently or added to params later.
        return Result.success(Unit)
    }

    // --- Subjects ---
    override fun observeSubjects(batchId: String): Flow<List<Subject>> {
        setupFirestoreListener("subjects", batchId, "records") { documents ->
            val subjects = documents.map { doc ->
                SubjectEntity(
                    id = doc.id,
                    subjectName = doc.getString("subjectName") ?: "",
                    facultyName = doc.getString("facultyName") ?: "",
                    credits = doc.getLong("credits")?.toInt() ?: 0,
                    classroom = doc.getString("classroom") ?: "",
                    labDetails = doc.getString("labDetails") ?: "",
                    courseDescription = doc.getString("courseDescription") ?: "",
                    syllabusUrl = doc.getString("syllabusUrl") ?: "",
                    referenceBooks = (doc.get("referenceBooks") as? List<String>) ?: emptyList(),
                    batchId = batchId
                )
            }
            scope.launch {
                academicsDao.insertSubjects(subjects)
            }
        }
        return academicsDao.getSubjectsForBatch(batchId).map { list -> list.map { it.toDomain() } }
    }

    // --- Exams ---
    override fun observeExamSchedules(batchId: String): Flow<List<ExamSchedule>> {
        setupFirestoreListener("exams", batchId, "schedules") { documents ->
            val exams = documents.map { doc ->
                ExamScheduleEntity(
                    id = doc.id,
                    title = doc.getString("title") ?: "",
                    type = doc.getString("type") ?: "MID_SEM",
                    subjectName = doc.getString("subjectName") ?: "",
                    date = doc.getLong("date") ?: 0L,
                    time = doc.getString("time") ?: "",
                    room = doc.getString("room") ?: "",
                    faculty = doc.getString("faculty") ?: "",
                    batchId = batchId
                )
            }
            scope.launch {
                academicsDao.insertExamSchedules(exams)
            }
        }
        return academicsDao.getExamSchedulesForBatch(batchId).map { list -> list.map { it.toDomain() } }
    }

    // --- Grades (Local Only) ---
    override fun observeGrades(): Flow<List<Grade>> {
        return academicsDao.getAllGrades().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun addGrade(grade: Grade) {
        academicsDao.insertGrade(grade.toEntity())
    }

    override suspend fun deleteGrade(gradeId: String) {
        academicsDao.deleteGrade(gradeId)
    }

    // --- Helper for Firestore Listeners ---
    private fun setupFirestoreListener(
        collection: String,
        documentId: String,
        subCollection: String,
        onUpdate: (List<com.google.firebase.firestore.DocumentSnapshot>) -> Unit
    ) {
        val listenerKey = "$collection/$documentId/$subCollection"
        if (activeListeners.containsKey(listenerKey)) return

        val registration = firestore.collection(collection)
            .document(documentId)
            .collection(subCollection)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    onUpdate(snapshot.documents)
                }
            }
        activeListeners[listenerKey] = registration
    }
}
