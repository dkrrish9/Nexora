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

class AttendanceWidgetProvider : AppWidgetProvider() {

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )
        val academicsRepository = entryPoint.academicsRepository()
        val authRepository = entryPoint.authRepository()
        val widgetPrefManager = entryPoint.widgetPreferenceManager()

        appWidgetIds.forEach { appWidgetId ->
            scope.launch {
                try {
                    val views = RemoteViews(context.packageName, R.layout.widget_attendance)

                    // Widget Click Intent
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
                        views.setTextViewText(R.id.widget_status_text, "Please login")
                        appWidgetManager.updateAppWidget(appWidgetId, views)
                        return@launch
                    }

                    // Configuration check
                    val prefs = context.getSharedPreferences("widget_config_prefs", Context.MODE_PRIVATE)
                    val configType = prefs.getString("attendance_type_$appWidgetId", "OVERALL") // OVERALL or SUBJECT
                    val configSubject = prefs.getString("attendance_subject_$appWidgetId", "")

                    val records = academicsRepository.observeAttendance(currentUser.uid).first()

                    if (records.isEmpty()) {
                        views.setViewVisibility(R.id.widget_attendance_percentage, View.GONE)
                        views.setViewVisibility(R.id.widget_subjects_label, View.GONE)
                        views.setViewVisibility(R.id.widget_subjects_list, View.GONE)
                        views.setTextViewText(R.id.widget_status_text, "No records found")
                        appWidgetManager.updateAppWidget(appWidgetId, views)
                        return@launch
                    }

                    val targetPercentage = 75 // Default IIT/IIIT requirement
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
                                percent >= targetPercentage -> Color.parseColor("#4CAF50") // Green
                                percent >= (targetPercentage - 5) -> Color.parseColor("#FF9800") // Orange
                                else -> Color.parseColor("#F44336") // Red
                            }
                            val status = if (percent >= targetPercentage) "On Track" else "Below Target"

                            views.setTextColor(R.id.widget_attendance_percentage, color)
                            views.setTextViewText(R.id.widget_status_text, status)
                            views.setTextColor(R.id.widget_status_text, color)
                            views.setInt(R.id.widget_progress_bar, "setBackgroundColor", color)

                            // Hide below requirement list for specific subject view
                            views.setViewVisibility(R.id.widget_subjects_label, View.GONE)
                            views.setViewVisibility(R.id.widget_subjects_list, View.GONE)
                        } else {
                            views.setTextViewText(R.id.widget_status_text, "Subject not found")
                        }
                    } else {
                        // OVERALL Attendance
                        var totalAttended = 0
                        var totalClasses = 0
                        val belowTargetSubjects = mutableListOf<String>()

                        records.forEach { record ->
                            totalAttended += record.classesAttended
                            totalClasses += record.totalClasses

                            val subjectPercent = if (record.totalClasses > 0) {
                                (record.classesAttended.toFloat() / record.totalClasses.toFloat() * 100).toInt()
                            } else 100
                            if (subjectPercent < targetPercentage) {
                                belowTargetSubjects.add(record.subjectName)
                            }
                        }

                        val overallPercent = if (totalClasses > 0) {
                            (totalAttended.toFloat() / totalClasses.toFloat() * 100).toInt()
                        } else 0

                        views.setViewVisibility(R.id.widget_attendance_percentage, View.VISIBLE)
                        views.setTextViewText(R.id.widget_title, "Overall Attendance")
                        views.setTextViewText(R.id.widget_attendance_percentage, "$overallPercent%")

                        val color = when {
                            overallPercent >= targetPercentage -> Color.parseColor("#4CAF50") // Green
                            overallPercent >= (targetPercentage - 5) -> Color.parseColor("#FF9800") // Orange
                            else -> Color.parseColor("#F44336") // Red
                        }
                        val status = if (overallPercent >= targetPercentage) "On Track" else "Below Target"

                        views.setTextColor(R.id.widget_attendance_percentage, color)
                        views.setTextViewText(R.id.widget_status_text, status)
                        views.setTextColor(R.id.widget_status_text, color)
                        views.setInt(R.id.widget_progress_bar, "setBackgroundColor", color)

                        if (belowTargetSubjects.isNotEmpty()) {
                            views.setViewVisibility(R.id.widget_subjects_label, View.VISIBLE)
                            views.setViewVisibility(R.id.widget_subjects_list, View.VISIBLE)
                            views.setTextViewText(R.id.widget_subjects_list, belowTargetSubjects.joinToString(", "))
                        } else {
                            views.setViewVisibility(R.id.widget_subjects_label, View.GONE)
                            views.setViewVisibility(R.id.widget_subjects_list, View.GONE)
                        }
                    }

                    // Apply layouts configuration colors
                    applyWidgetTheme(
                        context = context,
                        views = views,
                        widgetPrefManager = widgetPrefManager,
                        containerId = R.id.widget_container,
                        textViewsToColor = listOf(R.id.widget_title, R.id.widget_target_text),
                        secondaryTextViewsToColor = listOf(R.id.widget_subjects_label, R.id.widget_subjects_list)
                    )

                    appWidgetManager.updateAppWidget(appWidgetId, views)
                } catch (e: Exception) {
                    Log.e("AttendanceWidgetProvider", "Error updating widget $appWidgetId", e)
                }
            }
        }
    }
}
