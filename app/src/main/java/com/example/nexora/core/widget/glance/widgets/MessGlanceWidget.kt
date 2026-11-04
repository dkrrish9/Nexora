package com.example.nexora.core.widget.glance.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.Action
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.Text
import com.example.nexora.MainActivity
import com.example.nexora.core.widget.glance.GlanceTypography
import com.example.nexora.core.widget.glance.MealEntry
import com.example.nexora.core.widget.glance.NexoraGlanceTheme
import com.example.nexora.core.widget.glance.NexoraWidgetTheme
import com.example.nexora.core.widget.glance.WidgetJsonAdapters
import com.example.nexora.core.widget.glance.WidgetStates
import com.example.nexora.core.widget.glance.WidgetTapActionKey
import android.appwidget.AppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.example.nexora.core.widget.glance.widgetDataStore
import kotlinx.coroutines.flow.firstOrNull

class MessGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = try {
            GlanceAppWidgetManager(context).getAppWidgetId(id)
        } catch (_: Exception) {
            AppWidgetManager.INVALID_APPWIDGET_ID
        }

        val configPrefs = context.getSharedPreferences("widget_config_prefs", Context.MODE_PRIVATE)
        val vegOnly = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            configPrefs.getBoolean("mess_veg_only_$appWidgetId", WidgetStates.DEFAULT_MESS_VEG_ONLY)
        } else {
            WidgetStates.DEFAULT_MESS_VEG_ONLY
        }

        val prefs = context.widgetDataStore.data.firstOrNull()
        val mealsJson = prefs?.get(WidgetStates.MessMealsKey) ?: "[]"

        val rawMeals = try {
            WidgetJsonAdapters.mealEntryListAdapter.fromJson(mealsJson) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        val meals = if (vegOnly) rawMeals.filter { it.isVeg } else rawMeals

        val clickAction = actionStartActivity<MainActivity>(
            actionParametersOf(WidgetTapActionKey to "mess")
        )

        provideContent {
            NexoraGlanceTheme {
                MessWidgetContent(
                    meals = meals,
                    vegOnly = vegOnly,
                    onClick = clickAction
                )
            }
        }
    }
}

@Composable
fun MessWidgetContent(
    meals: List<MealEntry>,
    vegOnly: Boolean,
    onClick: Action
) {
    val mealOrder = listOf("BREAKFAST", "LUNCH", "SNACKS", "DINNER")
    val mealMap = meals.associateBy { it.type }

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .padding(12.dp)
            .cornerRadius(16.dp)
            .background(GlanceTheme.colors.surface)
            .clickable(onClick)
    ) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.Top,
            horizontalAlignment = Alignment.Start
        ) {
            // Header
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mess Menu",
                    style = GlanceTypography.titleLarge.copy(color = GlanceTheme.colors.onSurface),
                    modifier = GlanceModifier.defaultWeight()
                )
                if (vegOnly) {
                    Text(
                        text = "🥦 Veg Only",
                        style = GlanceTypography.labelSmall.copy(color = NexoraWidgetTheme.Success)
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            if (meals.isEmpty()) {
                Column(
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mess menu unavailable for today",
                        style = GlanceTypography.bodyMedium.copy(color = GlanceTheme.colors.onSurfaceVariant)
                    )
                }
            } else {
                Column(
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    verticalAlignment = Alignment.Top,
                    horizontalAlignment = Alignment.Start
                ) {
                    mealOrder.forEachIndexed { index, mealType ->
                        val meal = mealMap[mealType]
                        if (meal != null) {
                            if (index > 0) {
                                Spacer(modifier = GlanceModifier.height(6.dp))
                            }
                            MealRow(meal = meal)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MealRow(meal: MealEntry) {
    val bgColor = if (meal.isActive) {
        GlanceTheme.colors.primaryContainer
    } else {
        GlanceTheme.colors.surfaceVariant
    }
    val textPrimary = if (meal.isActive) GlanceTheme.colors.onPrimaryContainer else GlanceTheme.colors.onSurface
    val textSecondary = if (meal.isActive) GlanceTheme.colors.onPrimaryContainer else GlanceTheme.colors.onSurfaceVariant

    val mealLabel = when (meal.type) {
        "BREAKFAST" -> "Breakfast"
        "LUNCH" -> "Lunch"
        "SNACKS" -> "Snacks"
        "DINNER" -> "Dinner"
        else -> meal.type
    }

    Box(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(8.dp)
            .cornerRadius(8.dp)
            .background(bgColor)
    ) {
        Column(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = mealLabel,
                    style = GlanceTypography.bodyMedium.copy(color = textSecondary),
                    modifier = GlanceModifier.defaultWeight()
                )
                if (meal.isActive) {
                    Text(
                        text = "Now",
                        style = GlanceTypography.labelSmall.copy(color = NexoraWidgetTheme.Success)
                    )
                }
            }
            Spacer(modifier = GlanceModifier.height(2.dp))
            Text(
                text = meal.foodItems,
                style = GlanceTypography.bodyLarge.copy(color = textPrimary)
            )
        }
    }
}
