package com.example.nexora.core.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.util.Log
import android.view.View
import android.widget.RemoteViews
import com.example.nexora.MainActivity
import com.example.nexora.R
import com.example.nexora.features.mess.domain.model.DayOfWeek
import com.example.nexora.features.mess.domain.model.MealType
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object WidgetContentRenderer {

    private val scope = CoroutineScope(Dispatchers.IO)

    fun renderWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        defaultType: WidgetType,
        pendingResult: BroadcastReceiver.PendingResult?
    ) {
        // Step 1: Immediately render styled loading state so Launcher placeholder is replaced instantly
        showLoadingState(context, appWidgetManager, appWidgetId, defaultType)

        scope.launch {
            try {
                val entryPoint = EntryPointAccessors.fromApplication(
                    context.applicationContext,
                    WidgetEntryPoint::class.java
                )
                val academicsRepository = entryPoint.academicsRepository()
                val messRepository = entryPoint.messRepository()
                val authRepository = entryPoint.authRepository()
                val userDao = entryPoint.userDao()
                val widgetPrefManager = entryPoint.widgetPreferenceManager()

                val prefs = context.getSharedPreferences("widget_config_prefs", Context.MODE_PRIVATE)
                val savedTypeName = prefs.getString("widget_type_$appWidgetId", null)
                val widgetType = if (savedTypeName != null) {
                    try {
                        WidgetType.valueOf(savedTypeName)
                    } catch (e: Exception) {
                        defaultType
                    }
                } else {
                    defaultType
                }

                when (widgetType) {
                    WidgetType.CLASSES -> renderClassesWidget(
                        context, appWidgetManager, appWidgetId, academicsRepository, authRepository, userDao, widgetPrefManager, prefs
                    )
                    WidgetType.ATTENDANCE -> renderAttendanceWidget(
                        context, appWidgetManager, appWidgetId, academicsRepository, authRepository, userDao, widgetPrefManager, prefs
                    )
                    WidgetType.MESS -> renderMessWidget(
                        context, appWidgetManager, appWidgetId, messRepository, authRepository, userDao, widgetPrefManager, prefs
                    )
                    WidgetType.ASSIGNMENT -> renderAssignmentWidget(
                        context, appWidgetManager, appWidgetId, academicsRepository, authRepository, userDao, widgetPrefManager, prefs
                    )
                }
            } catch (e: Exception) {
                Log.e("WidgetContentRenderer", "Fatal error rendering widget $appWidgetId", e)
                showErrorState(context, appWidgetManager, appWidgetId, "Unable to load widget data")
            } finally {
                try {
                    pendingResult?.finish()
                } catch (e: Exception) {
                    Log.e("WidgetContentRenderer", "Error finishing pendingResult for $appWidgetId", e)
                }
            }
        }
    }

    private fun showLoadingState(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        type: WidgetType
    ) {
        try {
            val layoutId = when (type) {
                WidgetType.CLASSES -> R.layout.widget_classes
                WidgetType.ATTENDANCE -> R.layout.widget_attendance
                WidgetType.MESS -> R.layout.widget_mess
                WidgetType.ASSIGNMENT -> R.layout.widget_assignment
            }
            val views = RemoteViews(context.packageName, layoutId)

            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

            when (type) {
                WidgetType.CLASSES -> {
                    views.setViewVisibility(R.id.class_list_container, View.GONE)
                    views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
                    views.setTextViewText(R.id.widget_day_title, "Nexora")
                    views.setTextViewText(R.id.widget_date_title, "Updating...")
                    views.setTextViewText(R.id.widget_empty_text, "Syncing schedule...")
                    views.setTextViewText(R.id.widget_footer_text, "Please wait")
                }
                WidgetType.ATTENDANCE -> {
                    views.setViewVisibility(R.id.widget_attendance_percentage, View.GONE)
                    views.setViewVisibility(R.id.widget_subjects_label, View.GONE)
                    views.setViewVisibility(R.id.widget_subjects_list, View.GONE)
                    views.setTextViewText(R.id.widget_title, "Attendance")
                    views.setTextViewText(R.id.widget_status_text, "Syncing stats...")
                }
                WidgetType.MESS -> {
                    views.setViewVisibility(R.id.meals_container, View.GONE)
                    views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
                    views.setTextViewText(R.id.widget_title, "Today's Mess Menu")
                    views.setTextViewText(R.id.widget_empty_text, "Syncing menu...")
                }
                WidgetType.ASSIGNMENT -> {
                    views.setViewVisibility(R.id.assignment_content, View.GONE)
                    views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
                    views.setTextViewText(R.id.widget_title, "Next Assignment")
                    views.setTextViewText(R.id.widget_empty_text, "Syncing assignments...")
                }
            }

            views.setInt(R.id.widget_container, "setBackgroundResource", R.drawable.widget_bg_dark)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        } catch (e: Exception) {
            Log.e("WidgetContentRenderer", "Error showing loading state for $appWidgetId", e)
        }
    }

    private suspend fun renderClassesWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        academicsRepository: com.example.nexora.features.academics.domain.repository.AcademicsRepository,
        authRepository: com.example.nexora.data.repository.AuthRepository,
        userDao: com.example.nexora.data.local.UserDao,
        widgetPrefManager: WidgetPreferenceManager,
        prefs: android.content.SharedPreferences
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_classes)

        val pendingIntent = PendingIntent.getActivity(
            context,
            appWidgetId,
            Intent(context, MainActivity::class.java).apply {
                putExtra("WIDGET_TAP_ACTION", "timetable")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

        val currentUser = authRepository.getCurrentUser()
        if (currentUser == null) {
            views.setViewVisibility(R.id.class_list_container, View.GONE)
            views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
            views.setTextViewText(R.id.widget_day_title, "Nexora")
            views.setTextViewText(R.id.widget_date_title, "Guest")
            views.setTextViewText(R.id.widget_empty_text, "Sign in to Nexora\nto view your schedule")
            views.setTextViewText(R.id.widget_footer_text, "Tap to Sign In")
            applyWidgetTheme(context, views, widgetPrefManager, R.id.widget_container, listOf(R.id.widget_day_title), listOf(R.id.widget_date_title, R.id.widget_empty_text, R.id.widget_footer_text))
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        val user = userDao.getUserById(currentUser.uid)
        if (user == null || user.branch.isBlank()) {
            views.setViewVisibility(R.id.class_list_container, View.GONE)
            views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
            views.setTextViewText(R.id.widget_day_title, "Nexora")
            views.setTextViewText(R.id.widget_date_title, "Setup")
            views.setTextViewText(R.id.widget_empty_text, "Profile setup required\nOpen Nexora app")
            views.setTextViewText(R.id.widget_footer_text, "Tap to setup")
            applyWidgetTheme(context, views, widgetPrefManager, R.id.widget_container, listOf(R.id.widget_day_title), listOf(R.id.widget_date_title, R.id.widget_empty_text, R.id.widget_footer_text))
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        val targetDay = prefs.getString("classes_day_$appWidgetId", "TODAY")
        val targetSem = prefs.getInt("classes_sem_$appWidgetId", user.semester)

        val cal = Calendar.getInstance()
        if (targetDay == "TOMORROW") {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        val dayFormatted = SimpleDateFormat("EEEE", Locale.getDefault()).format(cal.time)

        views.setTextViewText(R.id.widget_day_title, dayFormatted)
        views.setTextViewText(R.id.widget_date_title, if (targetDay == "TOMORROW") "Tomorrow" else "Today")

        val targetDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)

        val allEntries = try {
            withTimeoutOrNull(3000L) {
                academicsRepository.observeTimetable(user.branch, targetSem).first()
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        val todayClasses = allEntries.filter { entry ->
            if (entry.date == 0L) return@filter true
            val entryCal = Calendar.getInstance().apply { timeInMillis = entry.date }
            entryCal.get(Calendar.DAY_OF_WEEK) == targetDayOfWeek
        }.sortedBy { entry -> entry.startTime }

        views.removeAllViews(R.id.class_list_container)

        if (todayClasses.isEmpty()) {
            views.setViewVisibility(R.id.class_list_container, View.GONE)
            views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
            views.setTextViewText(R.id.widget_empty_text, "No classes scheduled today\nEnjoy your day!")
            views.setTextViewText(R.id.widget_footer_text, "Free Day")
        } else {
            views.setViewVisibility(R.id.class_list_container, View.VISIBLE)
            views.setViewVisibility(R.id.widget_empty_text, View.GONE)

            val now = System.currentTimeMillis()
            var remaining = 0
            val parseFormats = listOf(
                SimpleDateFormat("hh:mm a", Locale.getDefault()),
                SimpleDateFormat("h:mm a", Locale.getDefault()),
                SimpleDateFormat("HH:mm", Locale.getDefault())
            )

            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT)
            val isSmall = minHeight < 110

            val classesToDisplay = if (isSmall) todayClasses.take(1) else todayClasses

            val appearance = widgetPrefManager.appearance.first()
            val isDark = when (appearance) {
                "DARK" -> true
                "LIGHT" -> false
                else -> {
                    val nightModeFlags = context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
                    nightModeFlags == android.content.res.Configuration.UI_MODE_NIGHT_YES
                }
            }

            for (entry in classesToDisplay) {
                var classEndTimeMillis = 0L
                for (format in parseFormats) {
                    try {
                        val timeDate = format.parse(entry.endTime)
                        if (timeDate != null) {
                            val classCal = Calendar.getInstance().apply { timeInMillis = entry.date }
                            val timeCal = Calendar.getInstance().apply { time = timeDate }
                            classCal.set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY))
                            classCal.set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE))
                            classEndTimeMillis = classCal.timeInMillis
                            break
                        }
                    } catch (_: Exception) {}
                }

                val row = RemoteViews(context.packageName, R.layout.widget_class_row)
                row.setTextViewText(R.id.class_subject, entry.subjectName)
                row.setTextViewText(R.id.class_faculty, entry.facultyName.ifBlank { "Faculty TBA" })
                row.setTextViewText(R.id.class_time, "${entry.startTime} - ${entry.endTime}")
                row.setTextViewText(R.id.class_room, if (entry.roomNumber.isNotBlank()) "Room ${entry.roomNumber}" else "Classroom")

                val isUpcoming = classEndTimeMillis > now
                if (isUpcoming) {
                    remaining++
                }

                val rowBg = if (isDark) R.drawable.widget_item_bg_dark else R.drawable.widget_item_bg_light
                row.setInt(R.id.class_row_root, "setBackgroundResource", rowBg)

                val textPrimary = if (isDark) Color.WHITE else Color.parseColor("#1E1E1E")
                val textSecondary = if (isDark) Color.parseColor("#B3B3B3") else Color.parseColor("#757575")
                row.setTextColor(R.id.class_subject, textPrimary)
                row.setTextColor(R.id.class_time, textPrimary)
                row.setTextColor(R.id.class_faculty, textSecondary)
                row.setTextColor(R.id.class_room, textSecondary)

                views.addView(R.id.class_list_container, row)
            }

            val footerText = when {
                remaining == 0 -> "All classes finished"
                remaining == 1 -> "1 class remaining"
                else -> "$remaining classes remaining"
            }
            views.setTextViewText(R.id.widget_footer_text, footerText)
        }

        applyWidgetTheme(
            context = context,
            views = views,
            widgetPrefManager = widgetPrefManager,
            containerId = R.id.widget_container,
            textViewsToColor = listOf(R.id.widget_day_title),
            secondaryTextViewsToColor = listOf(R.id.widget_date_title, R.id.widget_footer_text, R.id.widget_empty_text)
        )

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private suspend fun renderAttendanceWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        academicsRepository: com.example.nexora.features.academics.domain.repository.AcademicsRepository,
        authRepository: com.example.nexora.data.repository.AuthRepository,
        userDao: com.example.nexora.data.local.UserDao,
        widgetPrefManager: WidgetPreferenceManager,
        prefs: android.content.SharedPreferences
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_attendance)

        val pendingIntent = PendingIntent.getActivity(
            context,
            appWidgetId,
            Intent(context, MainActivity::class.java).apply {
                putExtra("WIDGET_TAP_ACTION", "attendance")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

        val currentUser = authRepository.getCurrentUser()
        if (currentUser == null) {
            views.setViewVisibility(R.id.widget_attendance_percentage, View.GONE)
            views.setViewVisibility(R.id.widget_subjects_label, View.GONE)
            views.setViewVisibility(R.id.widget_subjects_list, View.GONE)
            views.setTextViewText(R.id.widget_title, "Attendance")
            views.setTextViewText(R.id.widget_status_text, "Sign in required")
            applyWidgetTheme(context, views, widgetPrefManager, R.id.widget_container, listOf(R.id.widget_title, R.id.widget_target_text), listOf(R.id.widget_status_text))
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        val user = userDao.getUserById(currentUser.uid)
        if (user == null || user.branch.isBlank()) {
            views.setViewVisibility(R.id.widget_attendance_percentage, View.GONE)
            views.setViewVisibility(R.id.widget_subjects_label, View.GONE)
            views.setViewVisibility(R.id.widget_subjects_list, View.GONE)
            views.setTextViewText(R.id.widget_title, "Attendance")
            views.setTextViewText(R.id.widget_status_text, "Profile setup required")
            applyWidgetTheme(context, views, widgetPrefManager, R.id.widget_container, listOf(R.id.widget_title, R.id.widget_target_text), listOf(R.id.widget_status_text))
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        val configType = prefs.getString("attendance_type_$appWidgetId", "OVERALL")
        val configSubject = prefs.getString("attendance_subject_$appWidgetId", "")

        val records = try {
            withTimeoutOrNull(3000L) {
                val subjectsFlow = academicsRepository.observeSubjects(user.branch, user.semester)
                val attendanceFlow = academicsRepository.observeAttendance(currentUser.uid)
                kotlinx.coroutines.flow.combine(subjectsFlow, attendanceFlow) { subjects, records ->
                    subjects.map { subject ->
                        val record = records.find { it.subjectName == subject.subjectName }
                        record ?: com.example.nexora.features.academics.domain.model.AttendanceRecord(
                            id = "empty_${subject.id}",
                            subjectName = subject.subjectName,
                            classesAttended = 0,
                            totalClasses = 0,
                            branch = user.branch,
                            semester = user.semester,
                            studentId = user.rollNumber
                        )
                    }
                }.first()
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        if (records.isEmpty()) {
            views.setViewVisibility(R.id.widget_attendance_percentage, View.GONE)
            views.setViewVisibility(R.id.widget_subjects_label, View.GONE)
            views.setViewVisibility(R.id.widget_subjects_list, View.GONE)
            views.setTextViewText(R.id.widget_title, "Attendance")
            views.setTextViewText(R.id.widget_status_text, "Attendance data unavailable")
            applyWidgetTheme(context, views, widgetPrefManager, R.id.widget_container, listOf(R.id.widget_title, R.id.widget_target_text), listOf(R.id.widget_status_text))
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        val targetPercentage = 75
        views.setTextViewText(R.id.widget_target_text, "Target: $targetPercentage%")

        if (configType == "SUBJECT" && !configSubject.isNullOrBlank()) {
            val record = records.firstOrNull { it.subjectName.equals(configSubject, ignoreCase = true) }
            if (record != null) {
                val percent = if (record.totalClasses > 0) {
                    (record.classesAttended.toFloat() / record.totalClasses.toFloat() * 100).toInt()
                } else 0

                views.setViewVisibility(R.id.widget_attendance_percentage, View.VISIBLE)
                views.setTextViewText(R.id.widget_title, "Attendance: ${record.subjectName}")
                views.setTextViewText(R.id.widget_attendance_percentage, "$percent%")

                val color = when {
                    percent >= targetPercentage -> Color.parseColor("#4CAF50")
                    percent >= (targetPercentage - 5) -> Color.parseColor("#FF9800")
                    else -> Color.parseColor("#F44336")
                }
                val status = if (percent >= targetPercentage) "On Track" else "Below Target"

                views.setTextColor(R.id.widget_attendance_percentage, color)
                views.setTextViewText(R.id.widget_status_text, status)
                views.setTextColor(R.id.widget_status_text, color)

                views.setViewVisibility(R.id.widget_subjects_label, View.GONE)
                views.setViewVisibility(R.id.widget_subjects_list, View.GONE)
            } else {
                views.setTextViewText(R.id.widget_status_text, "Subject record not found")
            }
        } else {
            // OVERALL
            val totalAttended = records.sumOf { it.classesAttended }
            val totalClasses = records.sumOf { it.totalClasses }
            val overallPercent = if (totalClasses > 0) {
                (totalAttended.toFloat() / totalClasses.toFloat() * 100).toInt()
            } else 0

            views.setViewVisibility(R.id.widget_attendance_percentage, View.VISIBLE)
            views.setTextViewText(R.id.widget_title, "Overall Attendance")
            views.setTextViewText(R.id.widget_attendance_percentage, "$overallPercent%")

            val color = when {
                overallPercent >= targetPercentage -> Color.parseColor("#4CAF50")
                overallPercent >= (targetPercentage - 5) -> Color.parseColor("#FF9800")
                else -> Color.parseColor("#F44336")
            }
            val status = if (overallPercent >= targetPercentage) "On Track" else "Below Target"

            views.setTextColor(R.id.widget_attendance_percentage, color)
            views.setTextViewText(R.id.widget_status_text, status)
            views.setTextColor(R.id.widget_status_text, color)

            val lowAttendanceSubjects = records.filter { rec ->
                val p = if (rec.totalClasses > 0) (rec.classesAttended.toFloat() / rec.totalClasses.toFloat() * 100).toInt() else 100
                p < targetPercentage
            }.map { it.subjectName }

            if (lowAttendanceSubjects.isNotEmpty()) {
                views.setViewVisibility(R.id.widget_subjects_label, View.VISIBLE)
                views.setViewVisibility(R.id.widget_subjects_list, View.VISIBLE)
                views.setTextViewText(R.id.widget_subjects_label, "Below Target:")
                views.setTextViewText(R.id.widget_subjects_list, lowAttendanceSubjects.joinToString(", "))
            } else {
                views.setViewVisibility(R.id.widget_subjects_label, View.GONE)
                views.setViewVisibility(R.id.widget_subjects_list, View.GONE)
            }
        }

        applyWidgetTheme(
            context = context,
            views = views,
            widgetPrefManager = widgetPrefManager,
            containerId = R.id.widget_container,
            textViewsToColor = listOf(R.id.widget_title, R.id.widget_target_text),
            secondaryTextViewsToColor = listOf(R.id.widget_subjects_label, R.id.widget_subjects_list)
        )

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private suspend fun renderMessWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        messRepository: com.example.nexora.features.mess.domain.repository.MessRepository,
        authRepository: com.example.nexora.data.repository.AuthRepository,
        userDao: com.example.nexora.data.local.UserDao,
        widgetPrefManager: WidgetPreferenceManager,
        prefs: android.content.SharedPreferences
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_mess)

        val pendingIntent = PendingIntent.getActivity(
            context,
            appWidgetId,
            Intent(context, MainActivity::class.java).apply {
                putExtra("WIDGET_TAP_ACTION", "mess")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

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

        val vegOnly = prefs.getBoolean("mess_veg_only_$appWidgetId", false)

        val allMeals = try {
            withTimeoutOrNull(3000L) {
                messRepository.observeWeeklyMenu().first()
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        var todayMeals = allMeals.filter { it.day == todayEnum }

        if (vegOnly) {
            todayMeals = todayMeals.filter { it.isVeg }
        }

        if (todayMeals.isEmpty()) {
            views.setViewVisibility(R.id.meals_container, View.GONE)
            views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
            views.setTextViewText(R.id.widget_title, "Mess Menu")
            views.setTextViewText(R.id.widget_empty_text, "Mess menu unavailable for today")
            applyWidgetTheme(context, views, widgetPrefManager, R.id.widget_container, listOf(R.id.widget_title), listOf(R.id.widget_empty_text))
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        views.setViewVisibility(R.id.meals_container, View.VISIBLE)
        views.setViewVisibility(R.id.widget_empty_text, View.GONE)

        val breakfast = todayMeals.firstOrNull { it.type == MealType.BREAKFAST }?.foodItems?.joinToString(", ") ?: "Not Available"
        val lunch = todayMeals.firstOrNull { it.type == MealType.LUNCH }?.foodItems?.joinToString(", ") ?: "Not Available"
        val snacks = todayMeals.firstOrNull { it.type == MealType.SNACKS }?.foodItems?.joinToString(", ") ?: "Not Available"
        val dinner = todayMeals.firstOrNull { it.type == MealType.DINNER }?.foodItems?.joinToString(", ") ?: "Not Available"

        views.setTextViewText(R.id.menu_breakfast, breakfast)
        views.setTextViewText(R.id.menu_lunch, lunch)
        views.setTextViewText(R.id.menu_snacks, snacks)
        views.setTextViewText(R.id.menu_dinner, dinner)

        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val activeMealType = when (hour) {
            in 7..10 -> MealType.BREAKFAST
            in 11..15 -> MealType.LUNCH
            in 16..18 -> MealType.SNACKS
            in 19..22 -> MealType.DINNER
            else -> null
        }

        views.setInt(R.id.container_breakfast, "setBackgroundColor", Color.TRANSPARENT)
        views.setInt(R.id.container_lunch, "setBackgroundColor", Color.TRANSPARENT)
        views.setInt(R.id.container_snacks, "setBackgroundColor", Color.TRANSPARENT)
        views.setInt(R.id.container_dinner, "setBackgroundColor", Color.TRANSPARENT)

        val activeHighlightColor = Color.parseColor("#334CAF50")
        when (activeMealType) {
            MealType.BREAKFAST -> views.setInt(R.id.container_breakfast, "setBackgroundColor", activeHighlightColor)
            MealType.LUNCH -> views.setInt(R.id.container_lunch, "setBackgroundColor", activeHighlightColor)
            MealType.SNACKS -> views.setInt(R.id.container_snacks, "setBackgroundColor", activeHighlightColor)
            MealType.DINNER -> views.setInt(R.id.container_dinner, "setBackgroundColor", activeHighlightColor)
            else -> {}
        }

        applyWidgetTheme(
            context = context,
            views = views,
            widgetPrefManager = widgetPrefManager,
            containerId = R.id.widget_container,
            textViewsToColor = listOf(R.id.widget_title, R.id.label_breakfast, R.id.label_lunch, R.id.label_snacks, R.id.label_dinner),
            secondaryTextViewsToColor = listOf(R.id.menu_breakfast, R.id.menu_lunch, R.id.menu_snacks, R.id.menu_dinner, R.id.widget_empty_text)
        )

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private suspend fun renderAssignmentWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        academicsRepository: com.example.nexora.features.academics.domain.repository.AcademicsRepository,
        authRepository: com.example.nexora.data.repository.AuthRepository,
        userDao: com.example.nexora.data.local.UserDao,
        widgetPrefManager: WidgetPreferenceManager,
        prefs: android.content.SharedPreferences
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_assignment)

        val pendingIntent = PendingIntent.getActivity(
            context,
            appWidgetId,
            Intent(context, MainActivity::class.java).apply {
                putExtra("WIDGET_TAP_ACTION", "assignments")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

        val currentUser = authRepository.getCurrentUser()
        if (currentUser == null) {
            views.setViewVisibility(R.id.assignment_content, View.GONE)
            views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
            views.setTextViewText(R.id.widget_title, "Next Assignment")
            views.setTextViewText(R.id.widget_empty_text, "Sign in to Nexora\nto view assignments")
            applyWidgetTheme(context, views, widgetPrefManager, R.id.widget_container, listOf(R.id.widget_title), listOf(R.id.widget_empty_text))
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        val user = userDao.getUserById(currentUser.uid)
        if (user == null || user.branch.isBlank()) {
            views.setViewVisibility(R.id.assignment_content, View.GONE)
            views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
            views.setTextViewText(R.id.widget_title, "Next Assignment")
            views.setTextViewText(R.id.widget_empty_text, "Profile setup required")
            applyWidgetTheme(context, views, widgetPrefManager, R.id.widget_container, listOf(R.id.widget_title), listOf(R.id.widget_empty_text))
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        val allAssignments = try {
            withTimeoutOrNull(3000L) {
                academicsRepository.observeAssignments(user.branch, user.semester).first()
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        val now = System.currentTimeMillis()
        val pendingAssignments = allAssignments.filter { it.dueDate >= (now - 12 * 60 * 60 * 1000) }.sortedBy { it.dueDate }

        if (pendingAssignments.isEmpty()) {
            views.setViewVisibility(R.id.assignment_content, View.GONE)
            views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
            views.setTextViewText(R.id.widget_title, "Next Assignment")
            views.setTextViewText(R.id.widget_empty_text, "No pending assignments\nGreat Job!")
        } else {
            views.setViewVisibility(R.id.assignment_content, View.VISIBLE)
            views.setViewVisibility(R.id.widget_empty_text, View.GONE)

            val nearest = pendingAssignments.first()

            views.setTextViewText(R.id.assignment_subject, nearest.subjectName)
            views.setTextViewText(R.id.assignment_title, nearest.title)

            val diffMillis = nearest.dueDate - now
            val daysLeft = (diffMillis / (24 * 60 * 60 * 1000)).toInt()

            val daysLeftText = when {
                daysLeft <= 0 -> "Due Today"
                daysLeft == 1 -> "Due Tomorrow"
                else -> "$daysLeft Days Left"
            }
            views.setTextViewText(R.id.assignment_days, daysLeftText)

            val dateFormat = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
            views.setTextViewText(R.id.assignment_due, "Due: ${dateFormat.format(Date(nearest.dueDate))}")

            val priorityColor = when {
                daysLeft <= 1 -> Color.parseColor("#F44336")
                daysLeft <= 3 -> Color.parseColor("#FF9800")
                else -> Color.parseColor("#4CAF50")
            }
            views.setTextColor(R.id.assignment_days, priorityColor)
            views.setTextViewText(R.id.assignment_priority, if (daysLeft <= 1) "Urgent" else "Pending")
            views.setTextColor(R.id.assignment_priority, priorityColor)
        }

        applyWidgetTheme(
            context = context,
            views = views,
            widgetPrefManager = widgetPrefManager,
            containerId = R.id.widget_container,
            textViewsToColor = listOf(R.id.widget_title, R.id.assignment_subject, R.id.assignment_days),
            secondaryTextViewsToColor = listOf(R.id.assignment_title, R.id.assignment_due, R.id.widget_empty_text)
        )

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun showErrorState(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, message: String) {
        try {
            val views = RemoteViews(context.packageName, R.layout.widget_classes)
            views.setViewVisibility(R.id.class_list_container, View.GONE)
            views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
            views.setTextViewText(R.id.widget_day_title, "Nexora Widget")
            views.setTextViewText(R.id.widget_date_title, "Tap to Sync")
            views.setTextViewText(R.id.widget_empty_text, "$message\nTap to refresh")
            views.setTextViewText(R.id.widget_footer_text, "Offline Cache Mode")

            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        } catch (e: Exception) {
            Log.e("WidgetContentRenderer", "Failed to show error state for widget $appWidgetId", e)
        }
    }
}
