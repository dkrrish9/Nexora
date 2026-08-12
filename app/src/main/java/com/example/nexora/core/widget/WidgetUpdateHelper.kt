package com.example.nexora.core.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log

fun updateAllWidgets(context: Context) {
    try {
        val manager = AppWidgetManager.getInstance(context)
        
        val classesComponentName = ComponentName(context, ClassesWidgetProvider::class.java)
        val classesIds = manager.getAppWidgetIds(classesComponentName)
        if (classesIds.isNotEmpty()) {
            val intent = Intent(context, ClassesWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, classesIds)
            }
            context.sendBroadcast(intent)
        }

        val attendanceComponentName = ComponentName(context, AttendanceWidgetProvider::class.java)
        val attendanceIds = manager.getAppWidgetIds(attendanceComponentName)
        if (attendanceIds.isNotEmpty()) {
            val intent = Intent(context, AttendanceWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, attendanceIds)
            }
            context.sendBroadcast(intent)
        }

        val messComponentName = ComponentName(context, MessWidgetProvider::class.java)
        val messIds = manager.getAppWidgetIds(messComponentName)
        if (messIds.isNotEmpty()) {
            val intent = Intent(context, MessWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, messIds)
            }
            context.sendBroadcast(intent)
        }

        val assignmentComponentName = ComponentName(context, AssignmentWidgetProvider::class.java)
        val assignmentIds = manager.getAppWidgetIds(assignmentComponentName)
        if (assignmentIds.isNotEmpty()) {
            val intent = Intent(context, AssignmentWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, assignmentIds)
            }
            context.sendBroadcast(intent)
        }
        
        Log.d("WidgetUpdateHelper", "Dispatched updates to active home screen widgets")
    } catch (e: Exception) {
        Log.e("WidgetUpdateHelper", "Failed to dispatch widget updates", e)
    }
}

fun updateWidgetById(context: Context, appWidgetId: Int) {
    try {
        val manager = AppWidgetManager.getInstance(context)
        val info = manager.getAppWidgetInfo(appWidgetId)
        val providerClass = info?.provider?.className ?: ""

        val defaultType = when {
            providerClass.contains("Attendance") -> WidgetType.ATTENDANCE
            providerClass.contains("Mess") -> WidgetType.MESS
            providerClass.contains("Assignment") -> WidgetType.ASSIGNMENT
            else -> WidgetType.CLASSES
        }

        WidgetContentRenderer.renderWidget(
            context = context,
            appWidgetManager = manager,
            appWidgetId = appWidgetId,
            defaultType = defaultType,
            pendingResult = null
        )
    } catch (e: Exception) {
        Log.e("WidgetUpdateHelper", "Failed to update single widget: $appWidgetId", e)
    }
}

fun cleanupWidgetPreferences(context: Context, appWidgetIds: IntArray) {
    try {
        val prefs = context.getSharedPreferences("widget_config_prefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        appWidgetIds.forEach { id ->
            editor.remove("widget_type_$id")
            editor.remove("classes_day_$id")
            editor.remove("classes_sem_$id")
            editor.remove("attendance_type_$id")
            editor.remove("attendance_subject_$id")
            editor.remove("mess_veg_only_$id")
        }
        editor.apply()
        Log.d("WidgetUpdateHelper", "Cleaned up widget preferences for IDs: ${appWidgetIds.joinToString()}")
    } catch (e: Exception) {
        Log.e("WidgetUpdateHelper", "Failed to cleanup widget preferences", e)
    }
}
