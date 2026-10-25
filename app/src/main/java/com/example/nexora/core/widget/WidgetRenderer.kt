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
import com.example.nexora.features.academics.domain.model.AttendanceRecord
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import com.example.nexora.features.mess.domain.model.DayOfWeek
import com.example.nexora.features.mess.domain.model.MealType
import com.example.nexora.features.mess.domain.repository.MessRepository
import com.example.nexora.data.local.UserDao
import com.example.nexora.data.repository.AuthRepository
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
import java.util.concurrent.ConcurrentHashMap

object WidgetRenderer {

    private val scope = CoroutineScope(Dispatchers.IO)
    // Track which widget IDs are currently rendering (thread-safe)
    private val renderingInProgress = ConcurrentHashMap<Int, Boolean>()

    fun renderWidgets(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
        widgetType: WidgetType,
        pendingResult: BroadcastReceiver.PendingResult? = null
    ) {
        if (appWidgetIds.isEmpty()) {
            pendingResult?.finish()
            return
        }

        scope.launch {
            try {
                for (appWidgetId in appWidgetIds) {
                    renderSingleWidget(context, appWidgetManager, appWidgetId, widgetType)
                }
            } catch (e: Exception) {
                Log.e("WidgetRenderer", "Fatal error rendering widgets batch", e)
            } finally {
                try {
                    pendingResult?.finish()
                } catch (e: Exception) {
                    Log.e("WidgetRenderer", "Error finishing pendingResult", e)
                }
            }
        }
    }

    fun renderWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        widgetType: WidgetType,
        pendingResult: BroadcastReceiver.PendingResult? = null
    ) {
        renderWidgets(context, appWidgetManager, intArrayOf(appWidgetId), widgetType, pendingResult)
    }

    private suspend fun renderSingleWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        widgetType: WidgetType
    ) {
        Log.d("WidgetRenderer", "renderSingleWidget called for widgetId=$appWidgetId, type=$widgetType")
        if (renderingInProgress.putIfAbsent(appWidgetId, true) != null) {
            Log.w("WidgetRenderer", "Render already in progress for widget $appWidgetId, skipping duplicate")
            return
        }

        Log.d("WidgetRenderer", "Starting render for widgetId=$appWidgetId")
        try {
            val entryPoint = try {
                Log.d("WidgetRenderer", "Attempting Hilt EntryPoint access for $appWidgetId")
                EntryPointAccessors.fromApplication(
                    context.applicationContext,
                    WidgetEntryPoint::class.java
                )
            } catch (e: Exception) {
                Log.e("WidgetRenderer", "Hilt EntryPoint access failed for $appWidgetId", e)
                showErrorState(context, appWidgetManager, appWidgetId, widgetType, "Widget service unavailable")
                return
            }
            Log.d("WidgetRenderer", "Hilt EntryPoint SUCCESS for $appWidgetId")

            val academicsRepository = entryPoint.academicsRepository()
            val messRepository = entryPoint.messRepository()
            val authRepository = entryPoint.authRepository()
            val userDao = entryPoint.userDao()
            val widgetPrefManager = entryPoint.widgetPreferenceManager()
            Log.d("WidgetRenderer", "All repositories obtained for $appWidgetId")

            val prefs = context.getSharedPreferences("widget_config_prefs", Context.MODE_PRIVATE)
            val savedTypeName = prefs.getString("widget_type_$appWidgetId", null)
            val effectiveType = if (savedTypeName != null) {
                try {
                    WidgetType.valueOf(savedTypeName)
                } catch (e: Exception) {
                    widgetType
                }
            } else {
                widgetType
            }
            Log.d("WidgetRenderer", "Effective type=$effectiveType for $appWidgetId")

            when (effectiveType) {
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
            Log.e("WidgetRenderer", "Fatal error rendering widget $appWidgetId", e)
            showErrorState(context, appWidgetManager, appWidgetId, widgetType, "Unable to load widget data")
        } finally {
            renderingInProgress.remove(appWidgetId)
            Log.d("WidgetRenderer", "Finished render for widgetId=$appWidgetId")
        }
    }

    private fun showLoadingState(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        type: WidgetType
    ) {
        try {
            val views = type.createRemoteViews(context)

            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(type.containerId, pendingIntent)

            when (type) {
                WidgetType.CLASSES -> {
                    views.setViewVisibility(R.id.class_list_container, View.GONE)
                    views.setViewVisibility(type.emptyTextId, View.VISIBLE)
                    views.setTextViewText(type.titleId, "Nexora")
                    views.setTextViewText(type.secondaryTitleId ?: R.id.widget_date_title, "Updating...")
                    views.setTextViewText(type.emptyTextId, "Syncing schedule...")
                    views.setTextViewText(R.id.widget_footer_text, "Please wait")
                }
                WidgetType.ATTENDANCE -> {
                    views.setViewVisibility(R.id.widget_attendance_percentage, View.GONE)
                    views.setViewVisibility(R.id.widget_subjects_label, View.GONE)
                    views.setViewVisibility(R.id.widget_subjects_list, View.GONE)
                    views.setViewVisibility(R.id.widget_progress_bar, View.GONE)
                    views.setTextViewText(type.titleId, "Attendance")
                    views.setTextViewText(type.emptyTextId, "Syncing stats...")
                }
                WidgetType.MESS -> {
                    views.setViewVisibility(R.id.meals_container, View.GONE)
                    views.setViewVisibility(type.emptyTextId, View.VISIBLE)
                    views.setTextViewText(type.titleId, "Today's Mess Menu")
                    views.setTextViewText(type.emptyTextId, "Syncing menu...")
                }
                WidgetType.ASSIGNMENT -> {
                    views.setViewVisibility(R.id.assignment_content, View.GONE)
                    views.setViewVisibility(type.emptyTextId, View.VISIBLE)
                    views.setTextViewText(type.titleId, "Next Assignment")
                    views.setTextViewText(type.emptyTextId, "Syncing assignments...")
                }
            }

            views.setInt(type.containerId, "setBackgroundResource", R.drawable.widget_bg_dark)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        } catch (e: Exception) {
            Log.e("WidgetRenderer", "Error showing loading state for $appWidgetId", e)
        }
    }

    private suspend fun showErrorState(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        type: WidgetType,
        message: String
    ) {
        try {
            val views = type.createRemoteViews(context)

            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(type.containerId, pendingIntent)

            when (type) {
                WidgetType.CLASSES -> {
                    views.setViewVisibility(R.id.class_list_container, View.GONE)
                    views.setViewVisibility(type.emptyTextId, View.VISIBLE)
                    views.setTextViewText(type.titleId, "Nexora Widget")
                    views.setTextViewText(type.secondaryTitleId ?: R.id.widget_date_title, "Tap to Sync")
                    views.setTextViewText(type.emptyTextId, "$message\nTap to refresh")
                    views.setTextViewText(R.id.widget_footer_text, "Offline Cache Mode")
                }
                WidgetType.ATTENDANCE -> {
                    views.setViewVisibility(R.id.widget_attendance_percentage, View.GONE)
                    views.setViewVisibility(R.id.widget_subjects_label, View.GONE)
                    views.setViewVisibility(R.id.widget_subjects_list, View.GONE)
                    views.setViewVisibility(R.id.widget_progress_bar, View.GONE)
                    views.setTextViewText(type.titleId, "Attendance")
                    views.setTextViewText(type.emptyTextId, "$message\nTap to refresh")
                }
                WidgetType.MESS -> {
                    views.setViewVisibility(R.id.meals_container, View.GONE)
                    views.setViewVisibility(type.emptyTextId, View.VISIBLE)
                    views.setTextViewText(type.titleId, "Mess Menu")
                    views.setTextViewText(type.emptyTextId, "$message\nTap to refresh")
                }
                WidgetType.ASSIGNMENT -> {
                    views.setViewVisibility(R.id.assignment_content, View.GONE)
                    views.setViewVisibility(type.emptyTextId, View.VISIBLE)
                    views.setTextViewText(type.titleId, "Next Assignment")
                    views.setTextViewText(type.emptyTextId, "$message\nTap to refresh")
                }
            }

            try {
                val entryPoint = EntryPointAccessors.fromApplication(
                    context.applicationContext,
                    WidgetEntryPoint::class.java
                )
                val widgetPrefManager = entryPoint.widgetPreferenceManager()
                applyWidgetTheme(context, views, widgetPrefManager, type)
            } catch (e: Exception) {
                Log.w("WidgetRenderer", "Using fallback theme in showErrorState", e)
                views.setInt(type.containerId, "setBackgroundResource", R.drawable.widget_bg_dark)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        } catch (e: Exception) {
            Log.e("WidgetRenderer", "Failed to show error state for widget $appWidgetId", e)
        }
    }

    private suspend fun renderClassesWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        academicsRepository: AcademicsRepository,
        authRepository: AuthRepository,
        userDao: UserDao,
        widgetPrefManager: WidgetPreferenceManager,
        prefs: android.content.SharedPreferences
    ) {
        Log.d("WidgetRenderer", "renderClassesWidget START for $appWidgetId")
        val views = WidgetType.CLASSES.createRemoteViews(context)

        val pendingIntent = PendingIntent.getActivity(
            context,
            appWidgetId,
            Intent(context, MainActivity::class.java).apply {
                putExtra("WIDGET_TAP_ACTION", "timetable")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(WidgetType.CLASSES.containerId, pendingIntent)

        val currentUser = authRepository.getCurrentUser()
        if (currentUser == null) {
            setNotSignedInState(views, widgetPrefManager, WidgetType.CLASSES)
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        val user = userDao.getUserById(currentUser.uid)
        if (user == null || user.branch.isBlank()) {
            setProfileSetupState(views, widgetPrefManager, WidgetType.CLASSES)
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
            Log.w("WidgetRenderer", "Timetable fetch timeout/error", e)
            emptyList()
        }

        val todayClasses = allEntries.filter { entry ->
            if (entry.date == 0L) return@filter true
            val entryCal = Calendar.getInstance().apply { timeInMillis = entry.date }
            entryCal.get(Calendar.DAY_OF_WEEK) == targetDayOfWeek
        }.sortedBy { it.startTime }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            views.removeAllViews(R.id.class_list_container)
        }

        if (todayClasses.isEmpty()) {
            views.setViewVisibility(R.id.class_list_container, View.GONE)
            views.setViewVisibility(WidgetType.CLASSES.emptyTextId, View.VISIBLE)
            views.setTextViewText(WidgetType.CLASSES.emptyTextId, "No classes scheduled today\nEnjoy your day!")
            views.setTextViewText(R.id.widget_footer_text, "Free Day")
        } else {
            views.setViewVisibility(R.id.class_list_container, View.VISIBLE)
            views.setViewVisibility(WidgetType.CLASSES.emptyTextId, View.GONE)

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
                if (isUpcoming) remaining++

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

        applyWidgetTheme(context, views, widgetPrefManager, WidgetType.CLASSES)
        appWidgetManager.updateAppWidget(appWidgetId, views)
        Log.d("WidgetRenderer", "renderClassesWidget COMPLETE for $appWidgetId")
    }

    private suspend fun renderAttendanceWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        academicsRepository: AcademicsRepository,
        authRepository: AuthRepository,
        userDao: UserDao,
        widgetPrefManager: WidgetPreferenceManager,
        prefs: android.content.SharedPreferences
    ) {
        Log.d("WidgetRenderer", "renderAttendanceWidget START for $appWidgetId")
        val views = WidgetType.ATTENDANCE.createRemoteViews(context)

        val pendingIntent = PendingIntent.getActivity(
            context,
            appWidgetId,
            Intent(context, MainActivity::class.java).apply {
                putExtra("WIDGET_TAP_ACTION", "attendance")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(WidgetType.ATTENDANCE.containerId, pendingIntent)

        val currentUser = authRepository.getCurrentUser()
        if (currentUser == null) {
            setNotSignedInState(views, widgetPrefManager, WidgetType.ATTENDANCE)
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        val user = userDao.getUserById(currentUser.uid)
        if (user == null || user.branch.isBlank()) {
            setProfileSetupState(views, widgetPrefManager, WidgetType.ATTENDANCE)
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
                }.first()
            } ?: emptyList()
        } catch (e: Exception) {
            Log.w("WidgetRenderer", "Attendance fetch timeout/error", e)
            emptyList()
        }

        if (records.isEmpty()) {
            views.setViewVisibility(R.id.widget_attendance_percentage, View.GONE)
            views.setViewVisibility(R.id.widget_subjects_label, View.GONE)
            views.setViewVisibility(R.id.widget_subjects_list, View.GONE)
            views.setViewVisibility(R.id.widget_progress_bar, View.GONE)
            views.setTextViewText(WidgetType.ATTENDANCE.titleId, "Attendance")
            views.setTextViewText(WidgetType.ATTENDANCE.emptyTextId, "Attendance data unavailable")
            applyWidgetTheme(context, views, widgetPrefManager, WidgetType.ATTENDANCE)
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
                views.setViewVisibility(R.id.widget_progress_bar, View.VISIBLE)
                views.setTextViewText(WidgetType.ATTENDANCE.titleId, "Attendance: ${record.subjectName}")
                views.setTextViewText(R.id.widget_attendance_percentage, "$percent%")

                val color = when {
                    percent >= targetPercentage -> Color.parseColor("#4CAF50")
                    percent >= (targetPercentage - 5) -> Color.parseColor("#FF9800")
                    else -> Color.parseColor("#F44336")
                }
                val status = if (percent >= targetPercentage) "On Track" else "Below Target"

                views.setTextColor(R.id.widget_attendance_percentage, color)
                views.setTextViewText(WidgetType.ATTENDANCE.emptyTextId, status)
                views.setTextColor(WidgetType.ATTENDANCE.emptyTextId, color)
                views.setInt(R.id.widget_progress_bar, "setBackgroundColor", color)

                views.setViewVisibility(R.id.widget_subjects_label, View.GONE)
                views.setViewVisibility(R.id.widget_subjects_list, View.GONE)
            } else {
                views.setTextViewText(WidgetType.ATTENDANCE.emptyTextId, "Subject record not found")
            }
        } else {
            val totalAttended = records.sumOf { it.classesAttended }
            val totalClasses = records.sumOf { it.totalClasses }
            val overallPercent = if (totalClasses > 0) {
                (totalAttended.toFloat() / totalClasses.toFloat() * 100).toInt()
            } else 0

            views.setViewVisibility(R.id.widget_attendance_percentage, View.VISIBLE)
            views.setViewVisibility(R.id.widget_progress_bar, View.VISIBLE)
            views.setTextViewText(WidgetType.ATTENDANCE.titleId, "Overall Attendance")
            views.setTextViewText(R.id.widget_attendance_percentage, "$overallPercent%")

            val color = when {
                overallPercent >= targetPercentage -> Color.parseColor("#4CAF50")
                overallPercent >= (targetPercentage - 5) -> Color.parseColor("#FF9800")
                else -> Color.parseColor("#F44336")
            }
            val status = if (overallPercent >= targetPercentage) "On Track" else "Below Target"

            views.setTextColor(R.id.widget_attendance_percentage, color)
            views.setTextViewText(WidgetType.ATTENDANCE.emptyTextId, status)
            views.setTextColor(WidgetType.ATTENDANCE.emptyTextId, color)
            views.setInt(R.id.widget_progress_bar, "setBackgroundColor", color)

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

        applyWidgetTheme(context, views, widgetPrefManager, WidgetType.ATTENDANCE)
        appWidgetManager.updateAppWidget(appWidgetId, views)
        Log.d("WidgetRenderer", "renderAttendanceWidget COMPLETE for $appWidgetId")
    }

    private suspend fun renderMessWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        messRepository: MessRepository,
        authRepository: AuthRepository,
        userDao: UserDao,
        widgetPrefManager: WidgetPreferenceManager,
        prefs: android.content.SharedPreferences
    ) {
        Log.d("WidgetRenderer", "renderMessWidget START for $appWidgetId")
        val views = WidgetType.MESS.createRemoteViews(context)

        val pendingIntent = PendingIntent.getActivity(
            context,
            appWidgetId,
            Intent(context, MainActivity::class.java).apply {
                putExtra("WIDGET_TAP_ACTION", "mess")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(WidgetType.MESS.containerId, pendingIntent)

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
            Log.w("WidgetRenderer", "Mess menu fetch timeout/error", e)
            emptyList()
        }

        var todayMeals = allMeals.filter { it.day == todayEnum }

        if (vegOnly) {
            todayMeals = todayMeals.filter { it.isVeg }
        }

        if (todayMeals.isEmpty()) {
            views.setViewVisibility(R.id.meals_container, View.GONE)
            views.setViewVisibility(WidgetType.MESS.emptyTextId, View.VISIBLE)
            views.setTextViewText(WidgetType.MESS.titleId, "Mess Menu")
            views.setTextViewText(WidgetType.MESS.emptyTextId, "Mess menu unavailable for today")
            applyWidgetTheme(context, views, widgetPrefManager, WidgetType.MESS)
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        views.setViewVisibility(R.id.meals_container, View.VISIBLE)
        views.setViewVisibility(WidgetType.MESS.emptyTextId, View.GONE)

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

        applyWidgetTheme(context, views, widgetPrefManager, WidgetType.MESS)
        appWidgetManager.updateAppWidget(appWidgetId, views)
        Log.d("WidgetRenderer", "renderMessWidget COMPLETE for $appWidgetId")
    }

    private suspend fun renderAssignmentWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        academicsRepository: AcademicsRepository,
        authRepository: AuthRepository,
        userDao: UserDao,
        widgetPrefManager: WidgetPreferenceManager,
        prefs: android.content.SharedPreferences
    ) {
        Log.d("WidgetRenderer", "renderAssignmentWidget START for $appWidgetId")
        val views = WidgetType.ASSIGNMENT.createRemoteViews(context)

        val pendingIntent = PendingIntent.getActivity(
            context,
            appWidgetId,
            Intent(context, MainActivity::class.java).apply {
                putExtra("WIDGET_TAP_ACTION", "assignments")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(WidgetType.ASSIGNMENT.containerId, pendingIntent)

        val currentUser = authRepository.getCurrentUser()
        if (currentUser == null) {
            setNotSignedInState(views, widgetPrefManager, WidgetType.ASSIGNMENT)
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        val user = userDao.getUserById(currentUser.uid)
        if (user == null || user.branch.isBlank()) {
            setProfileSetupState(views, widgetPrefManager, WidgetType.ASSIGNMENT)
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        val allAssignments = try {
            withTimeoutOrNull(3000L) {
                academicsRepository.observeAssignments(user.branch, user.semester).first()
            } ?: emptyList()
        } catch (e: Exception) {
            Log.w("WidgetRenderer", "Assignments fetch timeout/error", e)
            emptyList()
        }

        val now = System.currentTimeMillis()
        val pendingAssignments = allAssignments.filter { it.dueDate >= (now - 12 * 60 * 60 * 1000) }.sortedBy { it.dueDate }

        if (pendingAssignments.isEmpty()) {
            views.setViewVisibility(R.id.assignment_content, View.GONE)
            views.setViewVisibility(WidgetType.ASSIGNMENT.emptyTextId, View.VISIBLE)
            views.setTextViewText(WidgetType.ASSIGNMENT.titleId, "Next Assignment")
            views.setTextViewText(WidgetType.ASSIGNMENT.emptyTextId, "No pending assignments\nGreat Job!")
        } else {
            views.setViewVisibility(R.id.assignment_content, View.VISIBLE)
            views.setViewVisibility(WidgetType.ASSIGNMENT.emptyTextId, View.GONE)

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

        applyWidgetTheme(context, views, widgetPrefManager, WidgetType.ASSIGNMENT)
        appWidgetManager.updateAppWidget(appWidgetId, views)
        Log.d("WidgetRenderer", "renderAssignmentWidget COMPLETE for $appWidgetId")
    }

    private suspend fun setNotSignedInState(views: RemoteViews, widgetPrefManager: WidgetPreferenceManager, type: WidgetType = WidgetType.CLASSES) {
        when (type) {
            WidgetType.CLASSES -> {
                views.setViewVisibility(R.id.class_list_container, View.GONE)
                views.setViewVisibility(type.emptyTextId, View.VISIBLE)
                views.setTextViewText(type.titleId, "Nexora")
                views.setTextViewText(type.secondaryTitleId ?: R.id.widget_date_title, "Guest")
                views.setTextViewText(type.emptyTextId, "Sign in to Nexora\nto view your schedule")
                views.setTextViewText(R.id.widget_footer_text, "Tap to Sign In")
            }
            WidgetType.ATTENDANCE -> {
                views.setViewVisibility(R.id.widget_attendance_percentage, View.GONE)
                views.setViewVisibility(R.id.widget_subjects_label, View.GONE)
                views.setViewVisibility(R.id.widget_subjects_list, View.GONE)
                views.setViewVisibility(R.id.widget_progress_bar, View.GONE)
                views.setTextViewText(type.titleId, "Attendance")
                views.setTextViewText(type.emptyTextId, "Sign in required")
            }
            WidgetType.MESS -> {
                views.setViewVisibility(R.id.meals_container, View.GONE)
                views.setViewVisibility(type.emptyTextId, View.VISIBLE)
                views.setTextViewText(type.titleId, "Mess Menu")
                views.setTextViewText(type.emptyTextId, "Sign in to Nexora\nto view menu")
            }
            WidgetType.ASSIGNMENT -> {
                views.setViewVisibility(R.id.assignment_content, View.GONE)
                views.setViewVisibility(type.emptyTextId, View.VISIBLE)
                views.setTextViewText(type.titleId, "Next Assignment")
                views.setTextViewText(type.emptyTextId, "Sign in to Nexora\nto view assignments")
            }
        }
        applyWidgetTheme(views = views, widgetPrefManager = widgetPrefManager, type = type)
    }

    private suspend fun setProfileSetupState(views: RemoteViews, widgetPrefManager: WidgetPreferenceManager, type: WidgetType = WidgetType.CLASSES) {
        when (type) {
            WidgetType.CLASSES -> {
                views.setViewVisibility(R.id.class_list_container, View.GONE)
                views.setViewVisibility(type.emptyTextId, View.VISIBLE)
                views.setTextViewText(type.titleId, "Nexora")
                views.setTextViewText(type.secondaryTitleId ?: R.id.widget_date_title, "Setup")
                views.setTextViewText(type.emptyTextId, "Profile setup required\nOpen Nexora app")
                views.setTextViewText(R.id.widget_footer_text, "Tap to setup")
            }
            WidgetType.ATTENDANCE -> {
                views.setViewVisibility(R.id.widget_attendance_percentage, View.GONE)
                views.setViewVisibility(R.id.widget_subjects_label, View.GONE)
                views.setViewVisibility(R.id.widget_subjects_list, View.GONE)
                views.setViewVisibility(R.id.widget_progress_bar, View.GONE)
                views.setTextViewText(type.titleId, "Attendance")
                views.setTextViewText(type.emptyTextId, "Profile setup required")
            }
            WidgetType.MESS -> {
                views.setViewVisibility(R.id.meals_container, View.GONE)
                views.setViewVisibility(type.emptyTextId, View.VISIBLE)
                views.setTextViewText(type.titleId, "Mess Menu")
                views.setTextViewText(type.emptyTextId, "Profile setup required")
            }
            WidgetType.ASSIGNMENT -> {
                views.setViewVisibility(R.id.assignment_content, View.GONE)
                views.setViewVisibility(type.emptyTextId, View.VISIBLE)
                views.setTextViewText(type.titleId, "Next Assignment")
                views.setTextViewText(type.emptyTextId, "Profile setup required")
            }
        }
        applyWidgetTheme(views = views, widgetPrefManager = widgetPrefManager, type = type)
    }

    private suspend fun applyWidgetTheme(
        context: Context? = null,
        views: RemoteViews,
        widgetPrefManager: WidgetPreferenceManager,
        type: WidgetType
    ) {
        val appearance = widgetPrefManager.appearance.first()
        val isDark = when (appearance) {
            "DARK" -> true
            "LIGHT" -> false
            else -> {
                context?.let {
                    val nightModeFlags = it.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
                    nightModeFlags == android.content.res.Configuration.UI_MODE_NIGHT_YES
                } ?: false
            }
        }

        val bgRes = if (isDark) R.drawable.widget_bg_dark else R.drawable.widget_bg_light
        views.setInt(type.containerId, "setBackgroundResource", bgRes)

        val textPrimary = if (isDark) Color.WHITE else Color.parseColor("#1E1E1E")
        val textSecondary = if (isDark) Color.parseColor("#B3B3B3") else Color.parseColor("#757575")

        views.setTextColor(type.titleId, textPrimary)
        type.secondaryTitleId?.let { views.setTextColor(it, textSecondary) }
        views.setTextColor(type.emptyTextId, textSecondary)

        when (type) {
            WidgetType.CLASSES -> {
                views.setTextColor(R.id.widget_footer_text, textSecondary)
            }
            WidgetType.ATTENDANCE -> {
                views.setTextColor(R.id.widget_target_text, textSecondary)
                views.setTextColor(R.id.widget_subjects_label, textSecondary)
                views.setTextColor(R.id.widget_subjects_list, textPrimary)
            }
            WidgetType.MESS -> {
                views.setTextColor(R.id.label_breakfast, textPrimary)
                views.setTextColor(R.id.label_lunch, textPrimary)
                views.setTextColor(R.id.label_snacks, textPrimary)
                views.setTextColor(R.id.label_dinner, textPrimary)
                views.setTextColor(R.id.menu_breakfast, textSecondary)
                views.setTextColor(R.id.menu_lunch, textSecondary)
                views.setTextColor(R.id.menu_snacks, textSecondary)
                views.setTextColor(R.id.menu_dinner, textSecondary)
            }
            WidgetType.ASSIGNMENT -> {
                views.setTextColor(R.id.assignment_subject, textPrimary)
                views.setTextColor(R.id.assignment_title, textSecondary)
                views.setTextColor(R.id.assignment_due, textSecondary)
            }
        }
    }
}