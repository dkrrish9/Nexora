package com.example.nexora.core.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.util.Log
import android.view.View
import android.widget.RemoteViews
import com.example.nexora.MainActivity
import com.example.nexora.R
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ClassesWidgetProvider : AppWidgetProvider() {

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )
        val academicsRepository = entryPoint.academicsRepository()
        val authRepository = entryPoint.authRepository()
        val userDao = entryPoint.userDao()
        val widgetPrefManager = entryPoint.widgetPreferenceManager()

        appWidgetIds.forEach { appWidgetId ->
            scope.launch {
                try {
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
                        views.setTextViewText(R.id.widget_empty_text, "Please login to Nexora")
                        appWidgetManager.updateAppWidget(appWidgetId, views)
                        return@launch
                    }

                    val user = userDao.getUserById(currentUser.uid)
                    if (user == null) {
                        views.setViewVisibility(R.id.class_list_container, View.GONE)
                        views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
                        views.setTextViewText(R.id.widget_empty_text, "No profile found")
                        appWidgetManager.updateAppWidget(appWidgetId, views)
                        return@launch
                    }

                    val prefs = context.getSharedPreferences("widget_config_prefs", Context.MODE_PRIVATE)
                    val targetDay = prefs.getString("classes_day_$appWidgetId", "TODAY")
                    val targetSem = prefs.getInt("classes_sem_$appWidgetId", user.semester)

                    val cal = Calendar.getInstance()
                    if (targetDay == "TOMORROW") {
                        cal.add(Calendar.DAY_OF_YEAR, 1)
                    }
                    val dayFormatted = SimpleDateFormat("EEEE", Locale.getDefault()).format(cal.time)

                    views.setTextViewText(R.id.widget_day_title, dayFormatted)
                    views.setTextViewText(R.id.widget_date_title, if (targetDay == "TOMORROW") "Tomorrow" else "Today")

                    cal.set(Calendar.HOUR_OF_DAY, 0)
                    cal.set(Calendar.MINUTE, 0)
                    cal.set(Calendar.SECOND, 0)
                    cal.set(Calendar.MILLISECOND, 0)
                    val startOfTargetDay = cal.timeInMillis

                    val allEntries = academicsRepository.observeTimetable(user.branch, targetSem).first()
                    val todayClasses = allEntries.filter { entry -> entry.date == startOfTargetDay }.sortedBy { entry -> entry.startTime }

                    views.removeAllViews(R.id.class_list_container)

                    if (todayClasses.isEmpty()) {
                        views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
                        views.setTextViewText(R.id.widget_empty_text, "No Classes Today\nEnjoy your day!")
                        views.setTextViewText(R.id.widget_footer_text, "Free Day")
                    } else {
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

                        // Resolve appearance once outside the loop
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
                            row.setTextViewText(R.id.class_faculty, entry.facultyName)
                            row.setTextViewText(R.id.class_time, "${entry.startTime} - ${entry.endTime}")
                            row.setTextViewText(R.id.class_room, entry.roomNumber)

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
                } catch (e: Exception) {
                    Log.e("ClassesWidgetProvider", "Error updating widget $appWidgetId", e)
                }
            }
        }
    }
}
