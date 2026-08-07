package com.example.nexora.features.calendar.data.repository

import com.example.nexora.features.calendar.domain.repository.CalendarRepository
import com.example.nexora.features.calendar.domain.model.*
import com.example.nexora.features.calendar.data.local.dao.CalendarDao
import com.example.nexora.features.calendar.data.local.entities.*
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import com.example.nexora.features.events.domain.repository.EventsRepository
import com.google.firebase.firestore.FirebaseFirestore
import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.WorkManager
import com.example.nexora.data.local.PendingSyncDao
import com.example.nexora.data.local.PendingSyncEntity
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalendarRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val academicsRepository: AcademicsRepository,
    private val eventsRepository: EventsRepository,
    private val calendarDao: CalendarDao,
    private val firestore: FirebaseFirestore,
    private val pendingSyncDao: PendingSyncDao
) : CalendarRepository {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private suspend inline fun <reified T> queueAction(actionType: String, data: T) {
        val serialized = moshi.adapter(T::class.java).toJson(data)
        pendingSyncDao.insertAction(
            PendingSyncEntity(
                actionType = actionType,
                serializedData = serialized
            )
        )
        triggerImmediateSync()
    }

    private fun triggerImmediateSync() {
        try {
            val workManager = WorkManager.getInstance(context)
            val oneTimeRequest = androidx.work.OneTimeWorkRequestBuilder<com.example.nexora.core.sync.SyncWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            workManager.enqueue(oneTimeRequest)
        } catch (e: Exception) {
            Log.e("CalendarRepository", "Failed to trigger WorkManager", e)
        }
    }

    private val scope = CoroutineScope(Dispatchers.IO)
    private val activeListeners = mutableMapOf<String, com.google.firebase.firestore.ListenerRegistration>()

    override fun observeCalendar(branch: String, semester: Int, userId: String): Flow<List<CalendarItem>> {
        val timetableFlow = academicsRepository.observeTimetable(branch, semester)
        val assignmentsFlow = academicsRepository.observeAssignments(branch, semester)
        val examsFlow = academicsRepository.observeExamSchedules(branch, semester)
        val eventsFlow = eventsRepository.observeEvents()

        startHolidaySyncListener()
        startPersonalTaskSyncListener(userId)

        val holidaysFlow = calendarDao.observeHolidays().map { list -> list.map { it.toDomain() } }
        val tasksFlow = calendarDao.observePersonalTasks(userId).map { list -> list.map { it.toDomain() } }

        return combine(
            timetableFlow,
            assignmentsFlow,
            examsFlow,
            eventsFlow,
            holidaysFlow,
            tasksFlow
        ) { array ->
            val timetable = array[0] as List<com.example.nexora.features.academics.domain.model.TimetableEntry>
            val assignments = array[1] as List<com.example.nexora.features.academics.domain.model.Assignment>
            val exams = array[2] as List<com.example.nexora.features.academics.domain.model.ExamSchedule>
            val events = array[3] as List<com.example.nexora.features.events.domain.model.Event>
            val holidays = array[4] as List<Holiday>
            val tasks = array[5] as List<PersonalTask>

            val items = mutableListOf<CalendarItem>()

            // 1. Classes
            timetable.forEach { entry ->
                items.add(
                    CalendarItem(
                        id = "class_${entry.id}",
                        title = entry.subjectName,
                        description = "Faculty: ${entry.facultyName}",
                        date = getStartOfDay(entry.date),
                        startTime = entry.startTime,
                        endTime = entry.endTime,
                        type = CalendarItemType.CLASS,
                        sourceId = entry.id,
                        sourceModule = "timetable",
                        isAllDay = false,
                        venue = entry.roomNumber,
                        subject = entry.subjectName
                    )
                )
            }

            // 2. Assignments
            assignments.forEach { entry ->
                val statusStr = if (entry.dueDate < System.currentTimeMillis()) "Overdue" else "Pending"
                items.add(
                    CalendarItem(
                        id = "assignment_${entry.id}",
                        title = entry.title,
                        description = entry.description.ifEmpty { "Assignment for ${entry.subjectName}" },
                        date = getStartOfDay(entry.dueDate),
                        startTime = "11:59 PM",
                        endTime = "",
                        type = CalendarItemType.ASSIGNMENT,
                        sourceId = entry.id,
                        sourceModule = "assignments",
                        isAllDay = false,
                        priority = entry.priority,
                        status = statusStr,
                        subject = entry.subjectName
                    )
                )
            }

            // 3. Exams
            exams.forEach { entry ->
                items.add(
                    CalendarItem(
                        id = "exam_${entry.id}",
                        title = "${entry.subjectName} (${entry.type.name.replace("_", " ")})",
                        description = "Invigilator: ${entry.faculty}",
                        date = getStartOfDay(entry.date),
                        startTime = entry.time.split("-").firstOrNull()?.trim() ?: "09:00 AM",
                        endTime = entry.time.split("-").lastOrNull()?.trim() ?: "",
                        type = CalendarItemType.EXAM,
                        sourceId = entry.id,
                        sourceModule = "exams",
                        isAllDay = false,
                        venue = entry.room,
                        subject = entry.subjectName
                    )
                )
            }

            // 4. Events
            events.forEach { entry ->
                val dateLong = parseEventDate(entry.startDate)
                items.add(
                    CalendarItem(
                        id = "event_${entry.eventId}",
                        title = entry.title,
                        description = entry.description,
                        date = dateLong,
                        startTime = entry.startTime,
                        endTime = entry.endTime,
                        type = CalendarItemType.EVENT,
                        sourceId = entry.eventId,
                        sourceModule = "events",
                        isAllDay = false,
                        venue = entry.venue,
                        organizer = entry.organizer
                    )
                )
            }

            // 5. Holidays
            holidays.forEach { entry ->
                items.add(
                    CalendarItem(
                        id = "holiday_${entry.id}",
                        title = entry.name,
                        description = entry.description,
                        date = getStartOfDay(entry.date),
                        startTime = "",
                        endTime = "",
                        type = CalendarItemType.HOLIDAY,
                        sourceId = entry.id,
                        sourceModule = "holidays",
                        isAllDay = true
                    )
                )
            }

            // 6. Personal Tasks
            tasks.forEach { entry ->
                items.add(
                    CalendarItem(
                        id = "task_${entry.id}",
                        title = entry.title,
                        description = entry.description,
                        date = getStartOfDay(entry.date),
                        startTime = entry.startTime ?: "",
                        endTime = entry.endTime ?: "",
                        type = CalendarItemType.PERSONAL_TASK,
                        sourceId = entry.id,
                        sourceModule = "personal_tasks",
                        isAllDay = entry.startTime.isNullOrBlank(),
                        status = if (entry.isCompleted) "Completed" else "Pending"
                    )
                )
            }

            items
        }
    }

    override fun observeHolidays(): Flow<List<Holiday>> {
        startHolidaySyncListener()
        return calendarDao.observeHolidays().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun saveHoliday(holiday: Holiday): Result<Unit> = runCatching {
        var finalHoliday = holiday
        if (holiday.id.isBlank()) {
            val newRef = firestore.collection("holidays").document()
            finalHoliday = holiday.copy(id = newRef.id)
        }
        val data = mapOf(
            "id" to finalHoliday.id,
            "name" to finalHoliday.name,
            "date" to finalHoliday.date,
            "description" to finalHoliday.description
        )
        // Update local first for instant offline response
        calendarDao.insertHolidays(listOf(HolidayEntity.fromDomain(finalHoliday)))
        // Update remote
        firestore.collection("holidays").document(finalHoliday.id).set(data).await()
    }

    override suspend fun deleteHoliday(holidayId: String): Result<Unit> = runCatching {
        calendarDao.deleteHoliday(holidayId)
        firestore.collection("holidays").document(holidayId).delete().await()
    }

    override fun observePersonalTasks(userId: String): Flow<List<PersonalTask>> {
        startPersonalTaskSyncListener(userId)
        return calendarDao.observePersonalTasks(userId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun savePersonalTask(task: PersonalTask): Result<Unit> = runCatching {
        var finalTask = task
        if (task.id.isBlank()) {
            val newId = firestore.collection("personal_tasks").document().id
            finalTask = task.copy(id = newId)
        }
        calendarDao.insertPersonalTask(PersonalTaskEntity.fromDomain(finalTask))
        queueAction("CREATE_CALENDAR_TASK", finalTask)
    }

    override suspend fun deletePersonalTask(taskId: String): Result<Unit> = runCatching {
        calendarDao.deletePersonalTaskById(taskId)
        queueAction("DELETE_CALENDAR_TASK", taskId)
    }

    private fun startHolidaySyncListener() {
        val listenerKey = "holidays"
        if (activeListeners.containsKey(listenerKey)) return

        val registration = firestore.collection("holidays")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val holidays = snapshot.documents.map { doc ->
                        HolidayEntity(
                            id = doc.id,
                            name = doc.getString("name") ?: "",
                            date = doc.getLong("date") ?: 0L,
                            description = doc.getString("description") ?: ""
                        )
                    }
                    scope.launch {
                        calendarDao.clearHolidays()
                        calendarDao.insertHolidays(holidays)
                    }
                }
            }
        activeListeners[listenerKey] = registration
    }

    private fun startPersonalTaskSyncListener(userId: String) {
        val listenerKey = "personal_tasks_$userId"
        if (activeListeners.containsKey(listenerKey)) return

        val registration = firestore.collection("personal_tasks")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val tasks = snapshot.documents.map { doc ->
                        PersonalTaskEntity(
                            id = doc.id,
                            userId = doc.getString("userId") ?: userId,
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            date = doc.getLong("date") ?: 0L,
                            startTime = doc.getString("startTime"),
                            endTime = doc.getString("endTime"),
                            reminderTime = doc.getLong("reminderTime"),
                            isCompleted = doc.getBoolean("isCompleted") ?: false
                        )
                    }
                    scope.launch {
                        calendarDao.clearPersonalTasksForUser(userId)
                        calendarDao.insertHolidays(emptyList()) // Trigger DB update if needed
                        tasks.forEach { calendarDao.insertPersonalTask(it) }
                    }
                }
            }
        activeListeners[listenerKey] = registration
    }

    private fun getStartOfDay(timeMillis: Long): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = timeMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    private fun parseEventDate(dateStr: String): Long {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdf.parse(dateStr)
            getStartOfDay(date?.time ?: 0L)
        } catch (e: Exception) {
            0L
        }
    }
}
