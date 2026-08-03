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
import com.example.nexora.features.mess.domain.model.DayOfWeek
import com.example.nexora.features.mess.domain.model.MealType
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

class MessWidgetProvider : AppWidgetProvider() {

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )
        val messRepository = entryPoint.messRepository()
        val widgetPrefManager = entryPoint.widgetPreferenceManager()

        appWidgetIds.forEach { appWidgetId ->
            scope.launch {
                try {
                    val views = RemoteViews(context.packageName, R.layout.widget_mess)

                    // Click Intent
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

                    // Get today's day of week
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

                    // Configuration check
                    val prefs = context.getSharedPreferences("widget_config_prefs", Context.MODE_PRIVATE)
                    val vegOnly = prefs.getBoolean("mess_veg_only_$appWidgetId", false)

                    val allMeals = messRepository.observeWeeklyMenu().first()
                    var todayMeals = allMeals.filter { it.day == todayEnum }
                    
                    if (vegOnly) {
                        todayMeals = todayMeals.filter { it.isVeg }
                    }

                    if (todayMeals.isEmpty()) {
                        views.setViewVisibility(R.id.meals_container, View.GONE)
                        views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
                        appWidgetManager.updateAppWidget(appWidgetId, views)
                        return@launch
                    }

                    views.setViewVisibility(R.id.meals_container, View.VISIBLE)
                    views.setViewVisibility(R.id.widget_empty_text, View.GONE)

                    // Initialize meals text
                    val breakfast = todayMeals.firstOrNull { it.type == MealType.BREAKFAST }?.foodItems?.joinToString(", ") ?: "Not Available"
                    val lunch = todayMeals.firstOrNull { it.type == MealType.LUNCH }?.foodItems?.joinToString(", ") ?: "Not Available"
                    val snacks = todayMeals.firstOrNull { it.type == MealType.SNACKS }?.foodItems?.joinToString(", ") ?: "Not Available"
                    val dinner = todayMeals.firstOrNull { it.type == MealType.DINNER }?.foodItems?.joinToString(", ") ?: "Not Available"

                    views.setTextViewText(R.id.menu_breakfast, breakfast)
                    views.setTextViewText(R.id.menu_lunch, lunch)
                    views.setTextViewText(R.id.menu_snacks, snacks)
                    views.setTextViewText(R.id.menu_dinner, dinner)

                    // Highlight current meal
                    val hour = calendar.get(Calendar.HOUR_OF_DAY)
                    val activeMealType = when (hour) {
                        in 6..10 -> MealType.BREAKFAST
                        in 11..15 -> MealType.LUNCH
                        in 16..18 -> MealType.SNACKS
                        in 19..23 -> MealType.DINNER
                        else -> null
                    }

                    val appearance = widgetPrefManager.appearance.first()
                    val isDark = when (appearance) {
                        "DARK" -> true
                        "LIGHT" -> false
                        else -> {
                            val nightModeFlags = context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
                            nightModeFlags == android.content.res.Configuration.UI_MODE_NIGHT_YES
                        }
                    }

                    val activeBg = if (isDark) R.drawable.widget_item_bg_dark else R.drawable.widget_item_bg_light
                    
                    // Reset containers
                    views.setInt(R.id.container_breakfast, "setBackgroundResource", 0)
                    views.setInt(R.id.container_lunch, "setBackgroundResource", 0)
                    views.setInt(R.id.container_snacks, "setBackgroundResource", 0)
                    views.setInt(R.id.container_dinner, "setBackgroundResource", 0)

                    // Highlight active
                    when (activeMealType) {
                        MealType.BREAKFAST -> {
                            views.setInt(R.id.container_breakfast, "setBackgroundResource", activeBg)
                        }
                        MealType.LUNCH -> {
                            views.setInt(R.id.container_lunch, "setBackgroundResource", activeBg)
                        }
                        MealType.SNACKS -> {
                            views.setInt(R.id.container_snacks, "setBackgroundResource", activeBg)
                        }
                        MealType.DINNER -> {
                            views.setInt(R.id.container_dinner, "setBackgroundResource", activeBg)
                        }
                        else -> {}
                    }

                    // Apply layout colors and theme options
                    applyWidgetTheme(
                        context = context,
                        views = views,
                        widgetPrefManager = widgetPrefManager,
                        containerId = R.id.widget_container,
                        textViewsToColor = listOf(R.id.widget_title, R.id.label_breakfast, R.id.label_lunch, R.id.label_snacks, R.id.label_dinner),
                        secondaryTextViewsToColor = listOf(R.id.menu_breakfast, R.id.menu_lunch, R.id.menu_snacks, R.id.menu_dinner, R.id.widget_empty_text)
                    )

                    appWidgetManager.updateAppWidget(appWidgetId, views)
                } catch (e: Exception) {
                    Log.e("MessWidgetProvider", "Error updating widget $appWidgetId", e)
                }
            }
        }
    }
}
