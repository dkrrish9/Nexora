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
import java.util.Date
import java.util.Locale

class AssignmentWidgetProvider : AppWidgetProvider() {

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
                    val views = RemoteViews(context.packageName, R.layout.widget_assignment)

                    // Widget Click Intent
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
                        views.setTextViewText(R.id.widget_empty_text, "Please login to Nexora")
                        appWidgetManager.updateAppWidget(appWidgetId, views)
                        return@launch
                    }

                    val user = userDao.getUserById(currentUser.uid)
                    if (user == null) {
                        views.setViewVisibility(R.id.assignment_content, View.GONE)
                        views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
                        views.setTextViewText(R.id.widget_empty_text, "No profile found")
                        appWidgetManager.updateAppWidget(appWidgetId, views)
                        return@launch
                    }

                    // Query Assignments
                    val allAssignments = academicsRepository.observeAssignments(user.branch, user.semester).first()

                    val now = System.currentTimeMillis()
                    // Filter pending ones
                    val pendingAssignments = allAssignments.filter { it.dueDate >= (now - 12 * 60 * 60 * 1000) }.sortedBy { it.dueDate }

                    if (pendingAssignments.isEmpty()) {
                        views.setViewVisibility(R.id.assignment_content, View.GONE)
                        views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
                        views.setTextViewText(R.id.widget_empty_text, "No Pending Assignments\nGreat Job!")
                    } else {
                        views.setViewVisibility(R.id.assignment_content, View.VISIBLE)
                        views.setViewVisibility(R.id.widget_empty_text, View.GONE)

                        val nearest = pendingAssignments.first()

                        views.setTextViewText(R.id.assignment_subject, nearest.subjectName)
                        views.setTextViewText(R.id.assignment_title, nearest.title)

                        // Calculate remaining days
                        val diffMillis = nearest.dueDate - now
                        val daysLeft = (diffMillis / (24 * 60 * 60 * 1000)).toInt()

                        val daysLeftText = when {
                            daysLeft <= 0 -> "Due Today"
                            daysLeft == 1 -> "Due Tomorrow"
                            else -> "$daysLeft Days Left"
                        }
                        views.setTextViewText(R.id.assignment_days, daysLeftText)

                        val formattedDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(nearest.dueDate))
                        views.setTextViewText(R.id.assignment_due, "Due: $formattedDate")

                        // Priority styling
                        val priorityText = when (nearest.priority) {
                            2 -> "High"
                            1 -> "Normal"
                            else -> "Low"
                        }
                        views.setTextViewText(R.id.assignment_priority, priorityText)

                        val priorityColor = when (nearest.priority) {
                            2 -> Color.parseColor("#F44336") // Red
                            1 -> Color.parseColor("#FF9800") // Orange
                            else -> Color.parseColor("#4CAF50") // Green
                        }
                        views.setTextColor(R.id.assignment_priority, priorityColor)
                    }

                    // Apply styles
                    applyWidgetTheme(
                        context = context,
                        views = views,
                        widgetPrefManager = widgetPrefManager,
                        containerId = R.id.widget_container,
                        textViewsToColor = listOf(R.id.widget_title, R.id.assignment_subject, R.id.assignment_days),
                        secondaryTextViewsToColor = listOf(R.id.assignment_title, R.id.assignment_due, R.id.widget_empty_text)
                    )

                    appWidgetManager.updateAppWidget(appWidgetId, views)
                } catch (e: Exception) {
                    Log.e("AssignmentWidgetProvider", "Error updating widget $appWidgetId", e)
                }
            }
        }
    }
}
