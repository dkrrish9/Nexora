package com.example.nexora.core.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.util.Log

class ClassesWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("ClassesWidgetProvider", "onReceive: action=${intent.action}, component=${intent.component}")
        super.onReceive(context, intent)
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        Log.d("ClassesWidgetProvider", "onUpdate called for ids: ${appWidgetIds.joinToString()}")
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        if (appWidgetIds.isEmpty()) return
        val pendingResult = goAsync()
        Log.d("ClassesWidgetProvider", "Calling renderWidgets for ${appWidgetIds.joinToString()}")
        WidgetRenderer.renderWidgets(
            context = context,
            appWidgetManager = appWidgetManager,
            appWidgetIds = appWidgetIds,
            widgetType = WidgetType.CLASSES,
            pendingResult = pendingResult
        )
    }

    override fun onEnabled(context: Context) {
        Log.d("ClassesWidgetProvider", "onEnabled")
        super.onEnabled(context)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        Log.d("ClassesWidgetProvider", "onDeleted for ${appWidgetIds.joinToString()}")
        super.onDeleted(context, appWidgetIds)
        cleanupWidgetPreferences(context, appWidgetIds)
    }
}