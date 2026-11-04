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
import com.example.nexora.core.widget.glance.NexoraGlanceTheme
import com.example.nexora.core.widget.glance.NexoraWidgetTheme
import com.example.nexora.core.widget.glance.WidgetJsonAdapters
import com.example.nexora.core.widget.glance.WidgetStates
import com.example.nexora.core.widget.glance.WidgetTapActionKey
import android.appwidget.AppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.example.nexora.core.widget.glance.widgetDataStore
import kotlinx.coroutines.flow.firstOrNull

class AttendanceGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = try {
            GlanceAppWidgetManager(context).getAppWidgetId(id)
        } catch (_: Exception) {
            AppWidgetManager.INVALID_APPWIDGET_ID
        }

        val configPrefs = context.getSharedPreferences("widget_config_prefs", Context.MODE_PRIVATE)
        val mode = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            configPrefs.getString("attendance_type_$appWidgetId", "OVERALL") ?: "OVERALL"
        } else {
            "OVERALL"
        }
        val selectedSubject = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            configPrefs.getString("attendance_subject_$appWidgetId", "") ?: ""
        } else {
            ""
        }

        val prefs = context.widgetDataStore.data.firstOrNull()
        val overallPercent = prefs?.get(WidgetStates.AttendancePercentKey) ?: WidgetStates.DEFAULT_ATTENDANCE_PERCENT
        val lowSubjectsJson = prefs?.get(WidgetStates.AttendanceLowSubjectsKey) ?: "[]"
        val target = prefs?.get(WidgetStates.AttendanceTargetKey) ?: WidgetStates.DEFAULT_ATTENDANCE_TARGET
        val subjectPercentagesJson = prefs?.get(WidgetStates.AttendanceSubjectPercentagesKey) ?: "{}"

        val subjectPercentages = try {
            WidgetJsonAdapters.stringIntMapAdapter.fromJson(subjectPercentagesJson) ?: emptyMap()
        } catch (_: Exception) {
            emptyMap()
        }

        // Null means the subject was not found in the map (data not loaded yet),
        // vs 0 which means the subject exists but has 0% attendance.
        val subjectPercentOrNull: Int? = if (selectedSubject.isNotBlank()) {
            subjectPercentages[selectedSubject]
        } else null

        val lowSubjects = try {
            WidgetJsonAdapters.stringListAdapter.fromJson(lowSubjectsJson) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        val clickAction = actionStartActivity<MainActivity>(
            actionParametersOf(WidgetTapActionKey to "attendance")
        )

        provideContent {
            NexoraGlanceTheme {
                AttendanceWidgetContent(
                    overallPercent = overallPercent,
                    lowSubjects = lowSubjects,
                    target = target,
                    mode = mode,
                    selectedSubject = selectedSubject,
                    subjectPercentOrNull = subjectPercentOrNull,
                    onClick = clickAction
                )
            }
        }
    }
}

@Composable
fun AttendanceWidgetContent(
    overallPercent: Int,
    lowSubjects: List<String>,
    target: Int,
    mode: String,
    selectedSubject: String,
    subjectPercentOrNull: Int?,   // null = subject not yet in data map
    onClick: Action
) {
    val showSubject = mode == "SUBJECT" && selectedSubject.isNotBlank()
    val dataReady = !showSubject || subjectPercentOrNull != null
    val displayPercent = when {
        showSubject && subjectPercentOrNull != null -> subjectPercentOrNull
        showSubject -> 0  // subject mode but data not loaded yet
        else -> overallPercent
    }
    val displayTitle = if (showSubject) selectedSubject else "Overall Attendance"

    val progressColor = when {
        !dataReady -> NexoraWidgetTheme.Warning
        displayPercent >= target -> NexoraWidgetTheme.Success
        displayPercent >= target - 5 -> NexoraWidgetTheme.Warning
        else -> NexoraWidgetTheme.Error
    }
    val statusText = when {
        !dataReady -> "Loading..."
        displayPercent >= target -> "On Track"
        else -> "Below Target"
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
                    text = displayTitle,
                    style = GlanceTypography.titleLarge.copy(color = GlanceTheme.colors.onSurface),
                    modifier = GlanceModifier.defaultWeight()
                )
                Text(
                    text = "Target: $target%",
                    style = GlanceTypography.labelSmall.copy(color = GlanceTheme.colors.onSurfaceVariant)
                )
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            // Percentage & Status
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (dataReady) "$displayPercent%" else "–%",
                    style = GlanceTypography.numberLarge.copy(color = progressColor)
                )
                Spacer(modifier = GlanceModifier.width(12.dp))
                Column {
                    Text(
                        text = statusText,
                        style = GlanceTypography.titleMedium.copy(color = progressColor)
                    )
                    Text(
                        text = when {
                            !dataReady -> "Tap to open app & sync"
                            displayPercent >= target -> "Above ${target}% target"
                            else -> "Needs attention"
                        },
                        style = GlanceTypography.labelSmall.copy(color = GlanceTheme.colors.onSurfaceVariant)
                    )
                }
            }

            // Low subjects list (only in OVERALL mode)
            if (lowSubjects.isNotEmpty() && !showSubject) {
                Spacer(modifier = GlanceModifier.height(8.dp))
                Text(
                    text = "Below target: ${lowSubjects.take(3).joinToString(", ")}",
                    style = GlanceTypography.bodyMedium.copy(color = NexoraWidgetTheme.Error)
                )
            }
        }
    }
}