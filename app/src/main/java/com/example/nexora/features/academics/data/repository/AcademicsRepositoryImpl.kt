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
import com.example.nexora.features.notifications.domain.util.AlarmScheduler
import com.example.nexora.features.notifications.domain.model.Notification
import com.example.nexora.features.notifications.domain.model.NotificationType
import com.example.nexora.features.notifications.domain.model.TargetType
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Singleton
class AcademicsRepositoryImpl @Inject constructor(
    private val academicsDao: AcademicsDao,
    private val firestoreDataSource: FirestoreAcademicsDataSource,
    private val firestore: FirebaseFirestore,
    private val alarmScheduler: AlarmScheduler
) : AcademicsRepository {

    private val scope = CoroutineScope(Dispatchers.IO)
    private val activeListeners = mutableMapOf<String, ListenerRegistration>()

    // --- Timetable ---
    override fun observeTimetable(branch: String, semester: Int, isGlobal: Boolean, scheduleAlarms: Boolean): Flow<List<TimetableEntry>> {
        setupGlobalFirestoreListener("timetables", if (isGlobal) null else "branch", if (isGlobal) null else branch, if (isGlobal) null else "semester", if (isGlobal) null else semester) { documents ->
            val entries = documents.map { doc ->
                TimetableEntity(
                    id = doc.id,
                    subjectName = doc.getString("subjectName") ?: "",
                    facultyName = doc.getString("facultyName") ?: "",
                    roomNumber = doc.getString("roomNumber") ?: "",
                    date = doc.getLong("date") ?: 0L,
                    startTime = doc.getString("startTime") ?: "",
                    endTime = doc.getString("endTime") ?: "",
                    isLab = doc.getBoolean("isLab") ?: false,
                    branch = doc.getString("branch") ?: branch,
                    semester = doc.getLong("semester")?.toInt() ?: semester
                )
            }
            scope.launch {
                if (isGlobal) {
                    academicsDao.clearAllTimetables()
                } else {
                    academicsDao.clearTimetableForClass(branch, semester)
                }
                academicsDao.insertTimetableEntries(entries)
                
                val parseFormats = listOf(
                    SimpleDateFormat("hh:mm a", Locale.getDefault()),
                    SimpleDateFormat("h:mm a", Locale.getDefault()),
                    SimpleDateFormat("HH:mm", Locale.getDefault())
                )
                val now = System.currentTimeMillis()
                
                entries.forEach { entry ->
                    try {
                        var timeDate: java.util.Date? = null
                        for (format in parseFormats) {
                            try {
                                timeDate = format.parse(entry.startTime)
                                if (timeDate != null) break
                            } catch (e: Exception) {
                                // ignore and try next
                            }
                        }
                        
                        if (timeDate != null && entry.date > 0L) {
                            val cal = java.util.Calendar.getInstance()
                            cal.timeInMillis = entry.date
                            
                            val timeCal = java.util.Calendar.getInstance()
                            timeCal.time = timeDate
                            
                            cal.set(java.util.Calendar.HOUR_OF_DAY, timeCal.get(java.util.Calendar.HOUR_OF_DAY))
                            cal.set(java.util.Calendar.MINUTE, timeCal.get(java.util.Calendar.MINUTE))
                            cal.set(java.util.Calendar.SECOND, 0)
                            
                            val triggerTime = cal.timeInMillis - (10 * 60 * 1000) // 10 mins before
                            
                            if (scheduleAlarms && triggerTime > now) {
                                val notif = Notification(
                                    id = "class_${entry.id}",
                                    recipientId = "",
                                    title = "Academics",
                                    message = "Your class ${entry.subjectName} in ${entry.roomNumber} starts in 10 minutes.",
                                    category = com.example.nexora.features.notifications.domain.model.NotificationCategory.ACADEMIC,
                                    priority = com.example.nexora.features.notifications.domain.model.NotificationPriority.HIGH,
                                    deliveryType = com.example.nexora.features.notifications.domain.model.DeliveryType.BOTH,
                                    targetId = entry.id,
                                    targetType = TargetType.CLASS,
                                    actionRoute = "timetable",
                                    sender = com.example.nexora.features.notifications.domain.model.NotificationSender(id = "system", name = "Academics"),
                                    // Legacy fields
                                    senderIds = listOf("system"),
                                    senderNames = listOf("Academics"),
                                    type = NotificationType.CLASS_REMINDER
                                )
                                alarmScheduler.scheduleNotification(notif, triggerTime)
                            }
                        }
                    } catch(e: Exception) {}
                }
            }
        }
        return if (isGlobal) {
            academicsDao.getAllTimetables().map { list -> list.map { it.toDomain() } }
        } else {
            academicsDao.getTimetableForClass(branch, semester).map { list -> list.map { it.toDomain() } }
        }
    }

    override suspend fun addTimetableEntry(entry: TimetableEntry): Result<Unit> {
        val data = mapOf(
            "id" to entry.id,
            "subjectName" to entry.subjectName,
            "facultyName" to entry.facultyName,
            "roomNumber" to entry.roomNumber,
            "date" to entry.date,
            "startTime" to entry.startTime,
            "endTime" to entry.endTime,
            "isLab" to entry.isLab,
            "branch" to entry.branch,
            "semester" to entry.semester
        )
        return firestoreDataSource.addTimetableEntry(data)
    }

    override suspend fun updateTimetableEntry(entry: TimetableEntry): Result<Unit> {
        val data = mapOf(
            "id" to entry.id,
            "subjectName" to entry.subjectName,
            "facultyName" to entry.facultyName,
            "roomNumber" to entry.roomNumber,
            "date" to entry.date,
            "startTime" to entry.startTime,
            "endTime" to entry.endTime,
            "isLab" to entry.isLab,
            "branch" to entry.branch,
            "semester" to entry.semester
        )
        return try {
            firestore.collection("timetables").document(entry.id).set(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteTimetableEntry(entryId: String): Result<Unit> {
        academicsDao.deleteTimetableEntry(entryId)
        return firestoreDataSource.deleteTimetableEntry(entryId)
    }

    // --- Attendance ---
    override fun observeAttendance(studentId: String, isGlobal: Boolean): Flow<List<AttendanceRecord>> {
        setupGlobalFirestoreListener("attendance", if (isGlobal) null else "studentId", if (isGlobal) null else studentId, null, null) { documents ->
            val records = documents.map { doc ->
                AttendanceEntity(
                    id = doc.id,
                    subjectName = doc.getString("subjectName") ?: "",
                    classesAttended = doc.getLong("classesAttended")?.toInt() ?: 0,
                    totalClasses = doc.getLong("totalClasses")?.toInt() ?: 0,
                    branch = doc.getString("branch") ?: "",
                    semester = doc.getLong("semester")?.toInt() ?: 1,
                    studentId = doc.getString("studentId") ?: studentId
                )
            }
            scope.launch {
                if (isGlobal) {
                    academicsDao.clearAllAttendance()
                } else {
                    // For student, they don't use batchId for deleting specifically, but we could clear all since they only sync their own
                    academicsDao.clearAllAttendance() 
                }
                academicsDao.insertAttendanceRecords(records)
            }
        }
        return if (isGlobal) {
            academicsDao.getAllAttendance().map { list -> list.map { it.toDomain() } }
        } else {
            // Note: In local DB we query by batchId or we can just fetch all since we only insert their own
            academicsDao.getAllAttendance().map { list -> 
                list.filter { it.studentId.equals(studentId, ignoreCase = true) }.map { it.toDomain() } 
            }
        }
    }

    override suspend fun getAttendanceForClassAndSubject(
        branch: String,
        semester: Int,
        subjectName: String
    ): Result<List<AttendanceRecord>> = runCatching {
        val snapshot = firestore.collection("attendance")
            .whereEqualTo("branch", branch)
            .whereEqualTo("semester", semester)
            .whereEqualTo("subjectName", subjectName)
            .get()
            .await()
            
        snapshot.documents.map { doc ->
            AttendanceRecord(
                id = doc.id,
                subjectName = doc.getString("subjectName") ?: "",
                classesAttended = doc.getLong("classesAttended")?.toInt() ?: 0,
                totalClasses = doc.getLong("totalClasses")?.toInt() ?: 0,
                branch = doc.getString("branch") ?: branch,
                semester = doc.getLong("semester")?.toInt() ?: semester,
                studentId = doc.getString("studentId") ?: ""
            )
        }
    }

    override suspend fun markAttendance(record: AttendanceRecord): Result<Unit> {
        val data = mapOf(
            "id" to record.id,
            "subjectName" to record.subjectName,
            "classesAttended" to record.classesAttended,
            "totalClasses" to record.totalClasses,
            "branch" to record.branch,
            "semester" to record.semester,
            "studentId" to record.studentId
        )
        return firestoreDataSource.markAttendance(data)
    }

    override suspend fun submitBulkAttendance(session: AttendanceSession, records: List<AttendanceRecord>): Result<Unit> {
        val sessionData = mapOf(
            "id" to session.id,
            "branch" to session.branch,
            "semester" to session.semester,
            "subjectName" to session.subjectName,
            "date" to session.date,
            "attendance" to session.attendance
        )
        
        val recordsData = records.map { record ->
            mapOf(
                "id" to record.id,
                "subjectName" to record.subjectName,
                "classesAttended" to record.classesAttended,
                "totalClasses" to record.totalClasses,
                "branch" to record.branch,
                "semester" to record.semester,
                "studentId" to record.studentId
            )
        }
        return firestoreDataSource.submitBulkAttendance(sessionData, recordsData)
    }

    
    override fun observeAttendanceSessions(branch: String, semester: Int, subjectName: String): Flow<List<AttendanceSession>> = callbackFlow {
        val listener = firestore.collection("attendance_sessions")
            .whereEqualTo("branch", branch)
            .whereEqualTo("semester", semester)
            .whereEqualTo("subjectName", subjectName)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val sessions = snapshot.documents.map { doc ->
                        AttendanceSession(
                            id = doc.id,
                            branch = doc.getString("branch") ?: branch,
                            semester = doc.getLong("semester")?.toInt() ?: semester,
                            subjectName = doc.getString("subjectName") ?: subjectName,
                            date = doc.getLong("date") ?: 0L,
                            attendance = (doc.get("attendance") as? Map<String, Boolean>) ?: emptyMap()
                        )
                    }
                    trySend(sessions)
                }
            }
        awaitClose { listener.remove() }
    }

    override suspend fun getSessionsForSubject(branch: String, semester: Int, subjectName: String): List<AttendanceSession> {
        return try {
            val snapshot = firestore.collection("attendance_sessions")
                .whereEqualTo("branch", branch)
                .whereEqualTo("semester", semester)
                .whereEqualTo("subjectName", subjectName)
                .get()
                .await()
            snapshot.documents.mapNotNull { doc ->
                AttendanceSession(
                    id = doc.id,
                    branch = doc.getString("branch") ?: branch,
                    semester = doc.getLong("semester")?.toInt() ?: semester,
                    subjectName = doc.getString("subjectName") ?: subjectName,
                    date = doc.getLong("date") ?: 0L,
                    attendance = (doc.get("attendance") as? Map<String, Boolean>) ?: emptyMap()
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // --- Assignments ---
    override fun observeAssignments(branch: String, semester: Int, isGlobal: Boolean): Flow<List<Assignment>> {
        setupGlobalFirestoreListener("assignments", if (isGlobal) null else "branch", if (isGlobal) null else branch, if (isGlobal) null else "semester", if (isGlobal) null else semester) { documents ->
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
                    branch = doc.getString("branch") ?: branch,
                    semester = doc.getLong("semester")?.toInt() ?: semester
                )
            }
            scope.launch {
                if (isGlobal) {
                    academicsDao.clearAllAssignments()
                } else {
                    academicsDao.clearAssignmentsForClass(branch, semester)
                }
                academicsDao.insertAssignments(assignments)
            }
        }
        return if (isGlobal) {
            academicsDao.getAllAssignments().map { list -> list.map { it.toDomain() } }
        } else {
            academicsDao.getAssignmentsForClass(branch, semester).map { list -> list.map { it.toDomain() } }
        }
    }

    override suspend fun uploadAssignment(assignment: Assignment, fileUri: Uri?): Result<Unit> {
        var finalUrl = assignment.fileUrl
        if (fileUri != null) {
            val uploadResult = firestoreDataSource.uploadAssignmentPdf(assignment.branch, assignment.semester, fileUri)
            if (uploadResult.isSuccess) {
                finalUrl = uploadResult.getOrThrow()
            } else {
                finalUrl = "" 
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
            "branch" to assignment.branch,
            "semester" to assignment.semester
        )
        return firestoreDataSource.addAssignment(data)
    }

    override suspend fun deleteAssignment(assignmentId: String, fileUrl: String?): Result<Unit> {
        academicsDao.deleteAssignment(assignmentId)
        return firestoreDataSource.deleteAssignment(assignmentId, fileUrl)
    }

    // --- Subjects ---
    override fun observeSubjects(branch: String, semester: Int): Flow<List<Subject>> {
        setupGlobalFirestoreListener("subjects", "branch", branch, "semester", semester) { documents ->
            val subjects = documents.map { doc ->
                SubjectEntity(
                    id = doc.id,
                    subjectName = doc.getString("subjectName") ?: "",
                    facultyName = doc.getString("facultyName") ?: "",
                    credits = doc.getLong("credits")?.toInt() ?: 0,
                    labDetails = doc.getString("labDetails") ?: "",
                    courseDescription = doc.getString("courseDescription") ?: "",
                    syllabusUrl = doc.getString("syllabusUrl") ?: "",
                    referenceBooks = (doc.get("referenceBooks") as? List<String>) ?: emptyList(),
                    branch = doc.getString("branch") ?: branch,
                    semester = doc.getLong("semester")?.toInt() ?: semester
                )
            }
            scope.launch {
                academicsDao.insertSubjects(subjects)
            }
        }
        return academicsDao.getSubjectsForClass(branch, semester).map { list -> list.map { it.toDomain() } }
    }

    
    
    override suspend fun updateSubject(subject: Subject): Result<Unit> {
        val data = mapOf(
            "id" to subject.id,
            "subjectName" to subject.subjectName,
            "facultyName" to subject.facultyName,
            "credits" to subject.credits,
            "labDetails" to subject.labDetails,
            "courseDescription" to subject.courseDescription,
            "syllabusUrl" to subject.syllabusUrl,
            "referenceBooks" to subject.referenceBooks,
            "branch" to subject.branch,
            "semester" to subject.semester
        )
        return firestoreDataSource.updateSubject(data)
    }

    override suspend fun addSubject(subject: Subject): Result<Unit> {
        val data = mapOf(
            "id" to subject.id,
            "subjectName" to subject.subjectName,
            "facultyName" to subject.facultyName,
            "credits" to subject.credits,
            "labDetails" to subject.labDetails,
            "courseDescription" to subject.courseDescription,
            "syllabusUrl" to subject.syllabusUrl,
            "referenceBooks" to subject.referenceBooks,
            "branch" to subject.branch,
            "semester" to subject.semester
        )
        return firestoreDataSource.addSubject(data)
    }

    // --- Exams ---
    override suspend fun deleteSubject(subjectId: String): Result<Unit> {
        academicsDao.deleteSubject(subjectId)
        return try {
            firestore.collection("subjects").document(subjectId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    override fun observeExamSchedules(branch: String, semester: Int): Flow<List<ExamSchedule>> {
        val filterBranch = if (branch.isEmpty()) null else branch
        val filterSemester = if (semester == 0) null else semester
        setupGlobalFirestoreListener("exams", if (filterBranch != null) "branch" else null, filterBranch, if (filterSemester != null) "semester" else null, filterSemester) { documents ->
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
                    branch = doc.getString("branch") ?: branch,
                    semester = doc.getLong("semester")?.toInt() ?: semester,
                    link = doc.getString("link")
                )
            }
            scope.launch {
                academicsDao.insertExamSchedules(exams)
            }
        }
        return if (branch.isEmpty() && semester == 0) {
            academicsDao.getAllExamSchedules().map { list -> list.map { it.toDomain() } }
        } else {
            academicsDao.getExamSchedulesForClass(branch, semester).map { list -> list.map { it.toDomain() } }
        }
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
    private fun setupGlobalFirestoreListener(
        collection: String,
        filterField1: String?,
        filterValue1: Any?,
        filterField2: String?,
        filterValue2: Any?,
        onUpdate: (List<com.google.firebase.firestore.DocumentSnapshot>) -> Unit
    ) {
        val listenerKey = "$collection/$filterField1/$filterValue1/$filterField2/$filterValue2"
        if (activeListeners.containsKey(listenerKey)) return

        var query: com.google.firebase.firestore.Query = firestore.collection(collection)
        if (filterField1 != null && filterValue1 != null) {
            query = query.whereEqualTo(filterField1, filterValue1)
        }
        if (filterField2 != null && filterValue2 != null) {
            query = query.whereEqualTo(filterField2, filterValue2)
        }

        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                return@addSnapshotListener
            }
            if (snapshot != null) {
                onUpdate(snapshot.documents)
            }
        }
        activeListeners[listenerKey] = registration
    }
}
