package com.example.nexora.features.dashboard.data.repository

import com.example.nexora.data.local.UserDao
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import com.example.nexora.features.dashboard.domain.model.AnnouncementModel
import com.example.nexora.features.dashboard.domain.model.AssignmentModel
import com.example.nexora.features.dashboard.domain.model.AttendanceModel
import com.example.nexora.features.dashboard.domain.model.ClassModel
import com.example.nexora.features.dashboard.domain.model.EventModel
import com.example.nexora.features.dashboard.domain.model.MessMenuModel
import com.example.nexora.features.dashboard.domain.model.WeatherModel
import com.example.nexora.features.dashboard.domain.repository.DashboardRepository
import com.example.nexora.features.events.domain.repository.EventsRepository
import com.example.nexora.features.mess.domain.model.DayOfWeek
import com.example.nexora.features.mess.domain.model.MealType
import com.example.nexora.features.mess.domain.repository.MessRepository
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DashboardRepositoryImpl @Inject constructor(
    private val academicsRepository: AcademicsRepository,
    private val messRepository: MessRepository,
    private val eventsRepository: EventsRepository,
    private val authRepository: AuthRepository,
    private val userDao: UserDao
) : DashboardRepository {

    override suspend fun getGreeting(): String {
        val user = getCurrentUserEntity()
        val name = user?.name?.split(" ")?.firstOrNull() ?: "Student"
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeOfDay = when (hour) {
            in 5..11 -> "Morning"
            in 12..16 -> "Afternoon"
            in 17..21 -> "Evening"
            else -> "Night"
        }
        return "Good $timeOfDay, $name!"
    }

    override suspend fun getTodayClasses(): List<ClassModel> {
        return try {
            val user = getCurrentUserEntity() ?: return emptyList()
            val entries = academicsRepository.observeTimetable(user.branch, user.semester).first()
            if (entries.isEmpty()) {
                emptyList()
            } else {
                val cal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val startOfToday = cal.timeInMillis

                val filtered = entries.filter { it.date == startOfToday }
                    .ifEmpty { entries.take(3) }

                filtered.map { entry ->
                    ClassModel(
                        id = entry.id,
                        subject = entry.subjectName,
                        time = "${entry.startTime} - ${entry.endTime}",
                        faculty = entry.facultyName,
                        room = entry.roomNumber,
                        isUpcoming = true
                    )
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getTodayAssignments(): List<AssignmentModel> {
        return try {
            val user = getCurrentUserEntity() ?: return emptyList()
            val assignments = academicsRepository.observeAssignments(user.branch, user.semester).first()
            if (assignments.isEmpty()) {
                emptyList()
            } else {
                assignments.take(3).map { assignment ->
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
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getAttendance(): AttendanceModel {
        return try {
            val currentUser = authRepository.getCurrentUser() ?: return AttendanceModel(0f, 0, 0, 0.75f)
            val records = academicsRepository.observeAttendance(currentUser.uid).first()
            if (records.isEmpty()) {
                AttendanceModel(0f, 0, 0, 0.75f)
            } else {
                var attended = 0
                var total = 0
                records.forEach {
                    attended += it.classesAttended
                    total += it.totalClasses
                }
                val pct = if (total > 0) attended.toFloat() / total.toFloat() else 0f
                AttendanceModel(
                    percentage = pct,
                    present = attended,
                    absent = (total - attended).coerceAtLeast(0),
                    targetPercentage = 0.75f
                )
            }
        } catch (e: Exception) {
            AttendanceModel(0f, 0, 0, 0.75f)
        }
    }

    override suspend fun getTodayMessMenu(): MessMenuModel {
        return try {
            val meals = messRepository.observeWeeklyMenu().first()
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
        } catch (e: Exception) {
            MessMenuModel(emptyList(), emptyList(), emptyList(), emptyList())
        }
    }

    override suspend fun getUpcomingEvents(): List<EventModel> {
        return try {
            val events = eventsRepository.observeEvents().first()
            if (events.isEmpty()) {
                emptyList()
            } else {
                events.take(3).map { event ->
                    EventModel(
                        id = event.eventId,
                        title = event.title,
                        date = event.date,
                        imageUrl = event.bannerUrl.ifBlank { null }
                    )
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getWeather(): WeatherModel {
        return WeatherModel(
            temperature = "28°C",
            condition = "Partly Cloudy",
            location = "Lucknow"
        )
    }

    override suspend fun getAnnouncements(): List<AnnouncementModel> {
        return try {
            val messAnnouncements = messRepository.observeAnnouncements().first()
            if (messAnnouncements.isNotEmpty()) {
                messAnnouncements.map {
                    AnnouncementModel(
                        id = it.announcementId,
                        title = it.title,
                        date = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(it.date)),
                        sender = it.postedBy
                    )
                }
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private suspend fun getCurrentUserEntity() = try {
        val uid = authRepository.getCurrentUser()?.uid
        if (uid != null) userDao.getUserById(uid) else null
    } catch (e: Exception) {
        null
    }
}
