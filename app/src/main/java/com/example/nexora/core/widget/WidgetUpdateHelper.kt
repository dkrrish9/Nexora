package com.example.nexora.core.widget

import android.content.Context
import android.util.Log
import com.example.nexora.core.widget.glance.WidgetUpdater
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetUpdaterEntryPoint {
    fun widgetUpdater(): WidgetUpdater
}

fun updateAllWidgets(context: Context) {
    try {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetUpdaterEntryPoint::class.java
        )
        entryPoint.widgetUpdater().refreshAllWidgets()
        Log.d("WidgetUpdateHelper", "Dispatched refreshAllWidgets via Glance WidgetUpdater")
    } catch (e: Exception) {
        Log.e("WidgetUpdateHelper", "Failed to dispatch widget updates", e)
    }
}

fun updateWidgetById(context: Context, appWidgetId: Int) {
    updateAllWidgets(context)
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
