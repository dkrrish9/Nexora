package com.example.nexora.core.widget.glance

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.glance.appwidget.updateAll
import com.example.nexora.core.widget.WidgetPreferenceManager
import com.example.nexora.core.widget.glance.widgets.AssignmentGlanceWidget
import com.example.nexora.core.widget.glance.widgets.AttendanceGlanceWidget
import com.example.nexora.core.widget.glance.widgets.ClassesGlanceWidget
import com.example.nexora.core.widget.glance.widgets.MessGlanceWidget
import com.example.nexora.data.local.UserDao
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.features.academics.domain.model.AttendanceRecord
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import com.example.nexora.features.mess.domain.model.DayOfWeek
import com.example.nexora.features.mess.domain.repository.MessRepository
import com.example.nexora.features.academics.domain.model.TimetableEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WidgetUpdater @Inject constructor(
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: Context,
    private val academicsRepository: AcademicsRepository,
    private val messRepository: MessRepository,
    private val authRepository: AuthRepository,
    private val userDao: UserDao,
    private val widgetPrefManager: WidgetPreferenceManager,
) {

    private val scope = CoroutineScope(Dispatchers.IO)
    private val dataStore = context.widgetDataStore

    fun refreshAllWidgets() {
        scope.launch { refreshAttendanceWidgets() }
        scope.launch { refreshClassesWidgets() }
        scope.launch { refreshMessWidgets() }
        scope.launch { refreshAssignmentWidgets() }
    }

    suspend fun refreshAttendanceWidgets() {
        val currentUser = authRepository.getCurrentUser() ?: return
        val user = userDao.getUserById(currentUser.uid) ?: return

        val records = try {
            academicsRepository.observeSubjects(user.branch, user.semester)
                .combine(academicsRepository.observeAttendance(currentUser.uid)) { subjects, attendanceRecords ->
                    subjects.map { subject ->
                        val record = attendanceRecords.find { it.subjectName == subject.subjectName }
                        record ?: AttendanceRecord(
                            id = "empty_${subject.id}",
                            subjectName = subject.subjectName,
                            classesAttended = 0,
                            totalClasses = 0,
                            branch = user.branch,
                            semester = user.semester,
                            studentId = user.rollNumber
                        )
                    }
                }.firstOrNull() ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        if (records.isEmpty()) return

        val totalAttended = records.sumOf { it.classesAttended }
        val totalClasses = records.sumOf { it.totalClasses }
        val overallPercent = if (totalClasses > 0) {
            (totalAttended.toFloat() / totalClasses.toFloat() * 100).toInt()
        } else 0

        val lowSubjects = records.filter { rec ->
            val p = if (rec.totalClasses > 0) (rec.classesAttended.toFloat() / rec.totalClasses.toFloat() * 100).toInt() else 100
            p < 75
        }.map { it.subjectName }

        val subjectPercentages = records.associate { rec ->
            val p = if (rec.totalClasses > 0) {
                (rec.classesAttended.toFloat() / rec.totalClasses.toFloat() * 100).toInt()
            } else 0
            rec.subjectName to p
        }

        dataStore.edit {
            it[WidgetStates.AttendancePercentKey] = overallPercent
            it[WidgetStates.AttendanceLowSubjectsKey] = WidgetJsonAdapters.stringListAdapter.toJson(lowSubjects)
            it[WidgetStates.AttendanceSubjectPercentagesKey] = WidgetJsonAdapters.stringIntMapAdapter.toJson(subjectPercentages)
        }

        try {
            AttendanceGlanceWidget().updateAll(context)
        } catch (_: Exception) {}
    }

    suspend fun refreshClassesWidgets() {
        val currentUser = authRepository.getCurrentUser() ?: return
        val user = userDao.getUserById(currentUser.uid) ?: return

        val allEntries = try {
            academicsRepository.observeTimetable(user.branch, user.semester, false, false).firstOrNull() ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        val todayCal = Calendar.getInstance()
        val todayDayOfWeek = todayCal.get(Calendar.DAY_OF_WEEK)
        val todayStart = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val todayEnd = todayStart + 24 * 60 * 60 * 1000L - 1L

        val tomorrowCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        val tomorrowDayOfWeek = tomorrowCal.get(Calendar.DAY_OF_WEEK)
        val tomorrowStart = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val tomorrowEnd = tomorrowStart + 24 * 60 * 60 * 1000L - 1L

        val todayEntries = processClassesForDay(
            allEntries = allEntries,
            targetDayOfWeek = todayDayOfWeek,
            targetStartMillis = todayStart,
            targetEndMillis = todayEnd,
            isToday = true
        )

        val tomorrowEntries = processClassesForDay(
            allEntries = allEntries,
            targetDayOfWeek = tomorrowDayOfWeek,
            targetStartMillis = tomorrowStart,
            targetEndMillis = tomorrowEnd,
            isToday = false
        )

        dataStore.edit {
            it[WidgetStates.ClassesEntriesKey] = WidgetJsonAdapters.classEntryListAdapter.toJson(todayEntries)
            it[WidgetStates.ClassesEntriesTomorrowKey] = WidgetJsonAdapters.classEntryListAdapter.toJson(tomorrowEntries)
        }

        try {
            ClassesGlanceWidget().updateAll(context)
        } catch (_: Exception) {}
    }

    private fun processClassesForDay(
        allEntries: List<TimetableEntry>,
        targetDayOfWeek: Int,
        targetStartMillis: Long,
        targetEndMillis: Long,
        isToday: Boolean
    ): List<ClassEntry> {
        val dayClasses = allEntries.filter { entry ->
            if (entry.date > 0L) {
                if (entry.date in targetStartMillis..targetEndMillis) {
                    return@filter true
                }
                val entryCal = Calendar.getInstance().apply { timeInMillis = entry.date }
                entryCal.get(Calendar.DAY_OF_WEEK) == targetDayOfWeek
            } else {
                false
            }
        }.sortedBy { it.startTime }

        val now = System.currentTimeMillis()
        val parseFormats = listOf(
            SimpleDateFormat("hh:mm a", Locale.getDefault()),
            SimpleDateFormat("h:mm a", Locale.getDefault()),
            SimpleDateFormat("HH:mm", Locale.getDefault())
        )

        return dayClasses.map { entry ->
            var classEndTimeMillis = 0L
            for (format in parseFormats) {
                try {
                    val timeDate = format.parse(entry.endTime)
                    if (timeDate != null) {
                        val timeCal = Calendar.getInstance().apply { time = timeDate }
                        val classCal = Calendar.getInstance().apply {
                            timeInMillis = targetStartMillis
                            set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY))
                            set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE))
                            set(Calendar.SECOND, 0)
                        }
                        classEndTimeMillis = classCal.timeInMillis
                        break
                    }
                } catch (_: Exception) {}
            }

            ClassEntry(
                subjectName = entry.subjectName,
                facultyName = entry.facultyName.ifBlank { "Faculty TBA" },
                startTime = entry.startTime,
                endTime = entry.endTime,
                roomNumber = if (entry.roomNumber.isNotBlank()) "Room ${entry.roomNumber}" else "Classroom",
                isUpcoming = if (isToday) (classEndTimeMillis > now) else true
            )
        }
    }

    suspend fun refreshMessWidgets() {
        val cal = Calendar.getInstance()
        val dayOfWeekInt = cal.get(Calendar.DAY_OF_WEEK)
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

        val allMeals = try {
            messRepository.observeWeeklyMenu().firstOrNull() ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        val todayMeals = allMeals.filter { it.day == todayEnum }

        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val activeMealType = when (hour) {
            in 7..10 -> "BREAKFAST"
            in 11..15 -> "LUNCH"
            in 16..18 -> "SNACKS"
            in 19..22 -> "DINNER"
            else -> ""
        }

        val meals = todayMeals.map { meal ->
            MealEntry(
                type = meal.type.name,
                foodItems = meal.foodItems?.joinToString(", ") ?: "Not Available",
                isActive = meal.type.name == activeMealType,
                isVeg = meal.isVeg
            )
        }

        dataStore.edit {
            it[WidgetStates.MessMealsKey] = WidgetJsonAdapters.mealEntryListAdapter.toJson(meals)
        }

        try {
            MessGlanceWidget().updateAll(context)
        } catch (_: Exception) {}
    }

    suspend fun refreshAssignmentWidgets() {
        val currentUser = authRepository.getCurrentUser() ?: return
        val user = userDao.getUserById(currentUser.uid) ?: return

        val classAssignments = try {
            academicsRepository.observeAssignments(user.branch, user.semester, false).firstOrNull() ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
        val globalAssignments = try {
            academicsRepository.observeAssignments(user.branch, user.semester, true).firstOrNull() ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        val allAssignments = (classAssignments + globalAssignments).distinctBy { it.id }

        val now = System.currentTimeMillis()
        val pendingAssignments = allAssignments.filter { it.dueDate >= (now - 12 * 60 * 60 * 1000) }.sortedBy { it.dueDate }

        if (pendingAssignments.isEmpty()) {
            dataStore.edit {
                it[WidgetStates.AssignmentNextKey] = ""
            }
            try {
                AssignmentGlanceWidget().updateAll(context)
            } catch (_: Exception) {}
            return
        }

        val nearest = pendingAssignments.first()
        val diffMillis = nearest.dueDate - now
        val daysLeft = (diffMillis / (24 * 60 * 60 * 1000)).toInt()

        val priorityColor = when {
            daysLeft <= 1 -> 0xFFF44336 // Red
            daysLeft <= 3 -> 0xFFFF9800 // Orange
            else -> 0xFF4CAF50 // Green
        }

        val dateFormat = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
        val dueDateStr = "Due: ${dateFormat.format(java.util.Date(nearest.dueDate))}"

        val assignmentEntry = AssignmentEntry(
            subjectName = nearest.subjectName,
            title = nearest.title,
            daysLeft = daysLeft,
            dueDate = dueDateStr,
            priorityColor = priorityColor
        )

        updateAssignmentWidgetWith(assignmentEntry)
    }

    suspend fun updateAssignmentWidgetWith(assignment: AssignmentEntry?) {
        dataStore.edit {
            it[WidgetStates.AssignmentNextKey] = if (assignment != null) {
                WidgetJsonAdapters.assignmentEntryAdapter.toJson(assignment)
            } else ""
        }
        try {
            AssignmentGlanceWidget().updateAll(context)
        } catch (_: Exception) {}
    }
}