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
