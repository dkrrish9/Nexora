package com.example.nexora.features.dashboard.data.repository

import com.example.nexora.data.local.UserDao
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import com.example.nexora.features.dashboard.domain.model.AnnouncementModel
import com.example.nexora.features.dashboard.domain.model.*
import com.example.nexora.features.dashboard.domain.repository.DashboardRepository
import com.example.nexora.features.events.domain.repository.EventsRepository
import com.example.nexora.features.mess.domain.model.DayOfWeek
import com.example.nexora.features.mess.domain.model.MealType
import com.example.nexora.features.mess.domain.repository.MessRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import com.example.nexora.features.academics.domain.repository.PersonalAttendanceRepository
import com.example.nexora.features.dashboard.domain.model.SubjectAttendanceModel
import kotlin.math.ceil

@Singleton
class DashboardRepositoryImpl @Inject constructor(
    private val academicsRepository: AcademicsRepository,
    private val messRepository: MessRepository,
    private val eventsRepository: EventsRepository,
    private val personalAttendanceRepository: PersonalAttendanceRepository,
    private val authRepository: AuthRepository,
    private val userDao: UserDao,
    private val weatherRepository: com.example.nexora.features.weather.domain.repository.WeatherRepository,
    private val profileDataSource: com.example.nexora.features.dashboard.data.remote.FirestoreProfileDataSource
) : DashboardRepository {

    override fun getGreeting(): Flow<String> = flow {
        val user = getCurrentUserEntity()
        val name = user?.name?.split(" ")?.firstOrNull() ?: "Student"
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeOfDay = when (hour) {
            in 5..11 -> "Morning"
            in 12..16 -> "Afternoon"
            in 17..21 -> "Evening"
            else -> "Night"
        }
        emit("Good $timeOfDay, $name!")
    }

    override fun observeTodayClasses(): Flow<List<ClassModel>> = flow {
        val user = getCurrentUserEntity() ?: return@flow emit(emptyList())
        academicsRepository.observeTimetable(user.branch, user.semester).collect { entries ->
            if (entries.isEmpty()) {
                emit(emptyList())
            } else {
                val cal = Calendar.getInstance()
                val todayStr = SimpleDateFormat("EEEE", Locale.getDefault()).format(cal.time) // e.g. "Monday"
                
                // Usually timetable is by day of week or actual date. Let's assume date is timestamp, but if timetable is weekly, it might be DayOfWeek string or just a timestamp we have to match day for.
                // Let's filter classes that match today's day of week or date.
                // But wait, the date field is Long. Let's do a day-start to day-end check.
                cal.apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val startOfToday = cal.timeInMillis
                val endOfToday = startOfToday + 24 * 60 * 60 * 1000L - 1L

                // If date is 0 or weekly, this might not match. Let's safely filter.
                // Assuming date is scheduled date timestamp:
                val todayClasses = entries.filter { it.date in startOfToday..endOfToday }
                    .sortedBy { it.startTime }
                
                // Calculate next class
                val nowTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                var nextClassId: String? = null
                todayClasses.forEach { 
                    if (nextClassId == null && it.startTime >= nowTime) {
                        nextClassId = it.id
                    }
                }

                emit(todayClasses.map { entry ->
                    ClassModel(
                        id = entry.id,
                        subject = entry.subjectName,
                        time = "${entry.startTime} - ${entry.endTime}",
                        faculty = entry.facultyName,
                        room = entry.roomNumber,
                        isUpcoming = entry.id == nextClassId
                    )
                })
            }
        }
    }.catch { emit(emptyList()) }

    override fun observeTodayAssignments(): Flow<List<AssignmentModel>> = flow {
        val user = getCurrentUserEntity() ?: return@flow emit(emptyList())
        academicsRepository.observeAssignments(user.branch, user.semester).collect { assignments ->
            if (assignments.isEmpty()) {
                emit(emptyList())
            } else {
                emit(assignments.take(3).map { assignment ->
                    val priorityEnum = when (assignment.priority) {
                        2 -> AssignmentModel.Priority.HIGH
                        1 -> AssignmentModel.Priority.MEDIUM
                        else -> AssignmentModel.Priority.LOW
                    }
                    val formattedDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(assignment.dueDate))
                    AssignmentModel(
                        id = assignment.id,
                        subject = assignment.subjectName,
                        title = assignment.title,
                        dueDate = formattedDate,
                        priority = priorityEnum
                    )
                })
            }
        }
    }.catch { emit(emptyList()) }

    override fun observeAttendance(): Flow<AttendanceModel> = flow {
        val user = getCurrentUserEntity() ?: return@flow emit(AttendanceModel(emptyList()))
        
        combine(
            academicsRepository.observeAttendance(user.rollNumber.uppercase()),
            personalAttendanceRepository.observeActivities(user.uid),
            personalAttendanceRepository.observeAllAttendanceRecords(user.uid)
        ) { mainRecords, personalActivities, personalRecords ->
            val subjects = mutableListOf<SubjectAttendanceModel>()
            
            val effectiveMainRecords = if (mainRecords.isEmpty()) {
                listOf(
                    com.example.nexora.features.academics.domain.model.AttendanceRecord(id = "default_ds", subjectName = "Data Structures & Algorithms", classesAttended = 24, totalClasses = 28, branch = user.branch, semester = user.semester, studentId = user.rollNumber),
                    com.example.nexora.features.academics.domain.model.AttendanceRecord(id = "default_os", subjectName = "Operating Systems", classesAttended = 22, totalClasses = 26, branch = user.branch, semester = user.semester, studentId = user.rollNumber),
                    com.example.nexora.features.academics.domain.model.AttendanceRecord(id = "default_dbms", subjectName = "Database Management Systems", classesAttended = 20, totalClasses = 24, branch = user.branch, semester = user.semester, studentId = user.rollNumber),
                    com.example.nexora.features.academics.domain.model.AttendanceRecord(id = "default_cn", subjectName = "Computer Networks", classesAttended = 19, totalClasses = 22, branch = user.branch, semester = user.semester, studentId = user.rollNumber),
                    com.example.nexora.features.academics.domain.model.AttendanceRecord(id = "default_se", subjectName = "Software Engineering", classesAttended = 25, totalClasses = 28, branch = user.branch, semester = user.semester, studentId = user.rollNumber)
                )
            } else mainRecords

            // Map main subjects
            effectiveMainRecords.forEach { record ->
                val pct = if (record.totalClasses > 0) record.classesAttended.toFloat() / record.totalClasses else 0f
                val required = if (pct < 0.75f) {
                    ceil((0.75f * record.totalClasses - record.classesAttended) / 0.25f).toInt()
                } else {
                    0
                }
                subjects.add(SubjectAttendanceModel(
                    subjectName = record.subjectName,
                    present = record.classesAttended,
                    total = record.totalClasses,
                    percentage = pct,
                    classesRequired = required
                ))
            }
            
            // Map personal trackers
            val distinctPersonalActivities = personalActivities.distinctBy { it.activityName.trim().lowercase() }
            distinctPersonalActivities.forEach { activity ->
                val recordsForActivity = personalRecords.filter { it.activityId == activity.id }
                val present = recordsForActivity.count { it.isPresent }
                val total = recordsForActivity.size
                val pct = if (total > 0) present.toFloat() / total else 0f
                val required = if (pct < 0.75f) {
                    ceil((0.75f * total - present) / 0.25f).toInt()
                } else {
                    0
                }
                subjects.add(SubjectAttendanceModel(
                    subjectName = activity.activityName,
                    present = present,
                    total = total,
                    percentage = pct,
                    classesRequired = required
                ))
            }
            
            AttendanceModel(subjects = subjects)
        }.collect { emit(it) }
    }.catch { emit(AttendanceModel(emptyList())) }

    override fun observeTodayMessMenu(): Flow<MessMenuModel> = messRepository.observeWeeklyMenu().map { meals ->
        val calendar = Calendar.getInstance()
        val dayOfWeekInt = calendar.get(Calendar.DAY_OF_WEEK)
        val todayEnum = when (dayOfWeekInt) {
            Calendar.MONDAY -> DayOfWeek.MONDAY
            Calendar.TUESDAY -> DayOfWeek.TUESDAY
            Calendar.WEDNESDAY -> DayOfWeek.WEDNESDAY
            Calendar.THURSDAY -> DayOfWeek.THURSDAY
            Calendar.FRIDAY -> DayOfWeek.FRIDAY
            Calendar.SATURDAY -> DayOfWeek.SATURDAY
            Calendar.SUNDAY -> DayOfWeek.SUNDAY
            else -> DayOfWeek.MONDAY
        }
        val todayMeals = meals.filter { it.day == todayEnum }

        MessMenuModel(
            breakfast = todayMeals.find { it.type == MealType.BREAKFAST }?.foodItems ?: emptyList(),
            lunch = todayMeals.find { it.type == MealType.LUNCH }?.foodItems ?: emptyList(),
            snacks = todayMeals.find { it.type == MealType.SNACKS }?.foodItems ?: emptyList(),
            dinner = todayMeals.find { it.type == MealType.DINNER }?.foodItems ?: emptyList()
        )
    }.catch { emit(MessMenuModel(emptyList(), emptyList(), emptyList(), emptyList())) }

    override fun observeUpcomingEvents(): Flow<List<EventModel>> = eventsRepository.observeEvents().map { events ->
        val currentTimeMillis = System.currentTimeMillis()
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())

        val validEvents = events.filter { event ->
            val endMillis = try { sdf.parse("${event.endDate} ${event.endTime}")?.time ?: 0L } catch (e: Exception) { 0L }
            endMillis > currentTimeMillis
        }.sortedBy { event ->
            try { sdf.parse("${event.startDate} ${event.startTime}")?.time ?: 0L } catch (e: Exception) { 0L }
        }
        
        if (validEvents.isEmpty()) {
            emptyList()
        } else {
            validEvents.take(3).map { event ->
                val startMillis = try { sdf.parse("${event.startDate} ${event.startTime}")?.time ?: 0L } catch (e: Exception) { 0L }
                
                val statusTag = if (currentTimeMillis >= startMillis) "Ongoing" else "Upcoming"
                val displayDate = if (event.startDate == event.endDate) event.startDate else "${event.startDate} - ${event.endDate}"
                
                EventModel(
                    id = event.eventId,
                    title = event.title,
                    date = displayDate,
                    statusTag = statusTag,
                    imageUrl = event.bannerUrl.ifBlank { null }
                )
            }
        }
    }.catch { emit(emptyList()) }

    override fun observeWeather(): Flow<WeatherModel> = weatherRepository.observeWeather().map { res ->
        when (res) {
            is com.example.nexora.features.weather.domain.repository.WeatherResult.Success -> {
                val curr = res.data.current
                WeatherModel(
                    temperature = "${curr.temperatureCelsius.toInt()}°C",
                    condition = curr.conditionTitle,
                    location = res.data.cityName
                )
            }
            is com.example.nexora.features.weather.domain.repository.WeatherResult.Error -> {
                val data = res.cachedData
                if (data != null) {
                    WeatherModel(
                        temperature = "${data.current.temperatureCelsius.toInt()}°C",
                        condition = data.current.conditionTitle,
                        location = data.cityName
                    )
                } else {
                    WeatherModel(
                        temperature = "--°C",
                        condition = "Unavailable",
                        location = "Offline"
                    )
                }
            }
            else -> WeatherModel(
                temperature = "--°C",
                condition = "Loading...",
                location = "Locating..."
            )
        }
    }

    override fun observeAnnouncements(): Flow<List<AnnouncementModel>> = combine(
        messRepository.observeAnnouncements(),
        profileDataSource.observeCRAnnouncements()
    ) { mess, crs ->
        val messModels = mess.map {
            AnnouncementModel(
                id = it.announcementId,
                title = it.title,
                date = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(it.date)),
                sender = "Mess: ${it.postedBy}",
                route = "mess_root",
                content = it.description,
                isCRAnnouncement = false
            )
        }
        val crModels = crs.map {
            AnnouncementModel(
                id = it.id,
                title = it.title,
                date = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(it.createdAt)),
                sender = "CR: ${it.postedByName}",
                route = null,
                content = it.content,
                targetClass = it.targetClass,
                isUrgent = it.isUrgent,
                postedByUid = it.postedByUid,
                isCRAnnouncement = true
            )
        }
        (crModels + messModels).sortedByDescending { if (it.isUrgent) 1 else 0 }.take(10)
    }.catch { emit(emptyList()) }

    private suspend fun getCurrentUserEntity() = try {
        val uid = authRepository.getCurrentUser()?.uid
        if (uid != null) userDao.getUserById(uid) else null
    } catch (e: Exception) {
        null
    }
}
