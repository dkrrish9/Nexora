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
import androidx.glance.text.TextAlign
import com.example.nexora.MainActivity
import com.example.nexora.core.widget.glance.ClassEntry
import com.example.nexora.core.widget.glance.GlanceTypography
import com.example.nexora.core.widget.glance.NexoraGlanceTheme
import com.example.nexora.core.widget.glance.NexoraWidgetTheme
import com.example.nexora.core.widget.glance.WidgetJsonAdapters
import com.example.nexora.core.widget.glance.WidgetStates
import com.example.nexora.core.widget.glance.WidgetTapActionKey
import android.appwidget.AppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.example.nexora.core.widget.glance.widgetDataStore
import kotlinx.coroutines.flow.firstOrNull

class ClassesGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = try {
            GlanceAppWidgetManager(context).getAppWidgetId(id)
        } catch (_: Exception) {
            AppWidgetManager.INVALID_APPWIDGET_ID
        }

        val configPrefs = context.getSharedPreferences("widget_config_prefs", Context.MODE_PRIVATE)
        val day = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            configPrefs.getString("classes_day_$appWidgetId", "TODAY") ?: "TODAY"
        } else {
            "TODAY"
        }
        val semester = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            configPrefs.getInt("classes_sem_$appWidgetId", WidgetStates.DEFAULT_CLASSES_SEMESTER)
        } else {
            WidgetStates.DEFAULT_CLASSES_SEMESTER
        }

        val prefs = context.widgetDataStore.data.firstOrNull()
        val entriesKey = if (day == "TOMORROW") WidgetStates.ClassesEntriesTomorrowKey else WidgetStates.ClassesEntriesKey
        val entriesJson = prefs?.get(entriesKey) ?: "[]"

        val entries = try {
            WidgetJsonAdapters.classEntryListAdapter.fromJson(entriesJson) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        val clickAction = actionStartActivity<MainActivity>(
            actionParametersOf(WidgetTapActionKey to "timetable")
        )

        provideContent {
            NexoraGlanceTheme {
                ClassesWidgetContent(
                    entries = entries,
                    day = day,
                    semester = semester,
                    onClick = clickAction
                )
            }
        }
    }
}

@Composable
fun ClassesWidgetContent(
    entries: List<ClassEntry>,
    day: String,
    semester: Int,
    onClick: Action
) {
    val dayLabel = when (day) {
        "TODAY" -> "Today"
        "TOMORROW" -> "Tomorrow"
        else -> day
    }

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
                    text = "Today's Classes",
                    style = GlanceTypography.titleLarge.copy(color = GlanceTheme.colors.onSurface),
                    modifier = GlanceModifier.defaultWeight()
                )
                Text(
                    text = "$dayLabel • Sem $semester",
                    style = GlanceTypography.labelSmall.copy(color = GlanceTheme.colors.onSurfaceVariant)
                )
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            if (entries.isEmpty()) {
                Column(
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No classes scheduled",
                        style = GlanceTypography.bodyLarge.copy(color = GlanceTheme.colors.onSurface)
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = "Enjoy your day! 🎉",
                        style = GlanceTypography.bodyMedium.copy(color = GlanceTheme.colors.onSurfaceVariant)
                    )
                }
            } else {
                Column(
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    verticalAlignment = Alignment.Top,
                    horizontalAlignment = Alignment.Start
                ) {
                    entries.take(3).forEachIndexed { index, entry ->
                        if (index > 0) {
                            Spacer(modifier = GlanceModifier.height(6.dp))
                        }
                        ClassRow(entry = entry)
                    }
                }

                Spacer(modifier = GlanceModifier.height(6.dp))
                // Footer
                val upcomingCount = entries.count { it.isUpcoming }
                val footerText = when {
                    upcomingCount == 0 -> "All classes finished"
                    upcomingCount == 1 -> "1 class remaining"
                    else -> "$upcomingCount classes remaining"
                }
                Text(
                    text = footerText,
                    style = GlanceTypography.labelSmall.copy(color = GlanceTheme.colors.onSurfaceVariant)
                )
            }
        }
    }
}

@Composable
fun ClassRow(entry: ClassEntry) {
    val bgColor = if (entry.isUpcoming) {
        GlanceTheme.colors.primaryContainer
    } else {
        GlanceTheme.colors.surfaceVariant
    }
    val textPrimary = if (entry.isUpcoming) GlanceTheme.colors.onPrimaryContainer else GlanceTheme.colors.onSurface
    val textSecondary = if (entry.isUpcoming) GlanceTheme.colors.onPrimaryContainer else GlanceTheme.colors.onSurfaceVariant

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
                    text = entry.subjectName,
                    style = GlanceTypography.bodyLarge.copy(color = textPrimary),
                    modifier = GlanceModifier.defaultWeight()
                )
                Text(
                    text = "${entry.startTime} - ${entry.endTime}",
                    style = GlanceTypography.bodyMedium.copy(color = textPrimary)
                )
            }
            Spacer(modifier = GlanceModifier.height(2.dp))
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.facultyName,
                    style = GlanceTypography.bodyMedium.copy(color = textSecondary),
                    modifier = GlanceModifier.defaultWeight()
                )
                Text(
                    text = entry.roomNumber,
                    style = GlanceTypography.bodyMedium.copy(color = textSecondary)
                )
            }
        }
    }
}