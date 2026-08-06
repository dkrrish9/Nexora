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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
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
                val cal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val startOfToday = cal.timeInMillis

                val filtered = entries.filter { it.date == startOfToday }
                    .ifEmpty { entries.take(3) }

                emit(filtered.map { entry ->
                    ClassModel(
                        id = entry.id,
                        subject = entry.subjectName,
                        time = "${entry.startTime} - ${entry.endTime}",
                        faculty = entry.facultyName,
                        room = entry.roomNumber,
                        isUpcoming = true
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
        val currentUser = authRepository.getCurrentUser() ?: return@flow emit(AttendanceModel(0f, 0, 0, 0.75f))
        academicsRepository.observeAttendance(currentUser.uid).collect { records ->
            if (records.isEmpty()) {
                emit(AttendanceModel(0f, 0, 0, 0.75f))
            } else {
                var attended = 0
                var total = 0
                records.forEach {
                    attended += it.classesAttended
                    total += it.totalClasses
                }
                val pct = if (total > 0) attended.toFloat() / total.toFloat() else 0f
                emit(AttendanceModel(
                    percentage = pct,
                    present = attended,
                    absent = (total - attended).coerceAtLeast(0),
                    targetPercentage = 0.75f
                ))
            }
        }
    }.catch { emit(AttendanceModel(0f, 0, 0, 0.75f)) }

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
    }.catch { emit(emptyList()) }

    override fun observeWeather(): Flow<WeatherModel> = flow {
        emit(WeatherModel(
            temperature = "28°C",
            condition = "Partly Cloudy",
            location = "Lucknow"
        ))
    }

    override fun observeAnnouncements(): Flow<List<AnnouncementModel>> = messRepository.observeAnnouncements().map { messAnnouncements ->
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
    }.catch { emit(emptyList()) }

    private suspend fun getCurrentUserEntity() = try {
        val uid = authRepository.getCurrentUser()?.uid
        if (uid != null) userDao.getUserById(uid) else null
    } catch (e: Exception) {
        null
    }
}
