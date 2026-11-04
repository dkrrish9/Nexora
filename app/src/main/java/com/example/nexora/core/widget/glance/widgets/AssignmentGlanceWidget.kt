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
import com.example.nexora.core.widget.glance.AssignmentEntry
import com.example.nexora.core.widget.glance.GlanceTypography
import com.example.nexora.core.widget.glance.NexoraGlanceTheme
import com.example.nexora.core.widget.glance.NexoraWidgetTheme
import com.example.nexora.core.widget.glance.WidgetJsonAdapters
import com.example.nexora.core.widget.glance.WidgetStates
import com.example.nexora.core.widget.glance.WidgetTapActionKey
import com.example.nexora.core.widget.glance.widgetDataStore
import kotlinx.coroutines.flow.firstOrNull

class AssignmentGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = context.widgetDataStore.data.firstOrNull()
        val assignmentJson = prefs?.get(WidgetStates.AssignmentNextKey) ?: ""

        val assignment = if (assignmentJson.isNotBlank()) {
            try {
                WidgetJsonAdapters.assignmentEntryAdapter.fromJson(assignmentJson)
            } catch (_: Exception) {
                null
            }
        } else null

        val clickAction = actionStartActivity<MainActivity>(
            actionParametersOf(WidgetTapActionKey to "assignments")
        )

        provideContent {
            NexoraGlanceTheme {
                AssignmentWidgetContent(
                    assignment = assignment,
                    onClick = clickAction
                )
            }
        }
    }
}

@Composable
fun AssignmentWidgetContent(
    assignment: AssignmentEntry?,
    onClick: Action
) {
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
            Text(
                text = "Next Assignment",
                style = GlanceTypography.titleLarge.copy(color = GlanceTheme.colors.onSurface)
            )

            Spacer(modifier = GlanceModifier.height(8.dp))

            if (assignment == null) {
                Column(
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "No pending assignments",
                        style = GlanceTypography.bodyLarge.copy(color = GlanceTheme.colors.onSurface)
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = "Great Job! 🎉",
                        style = GlanceTypography.bodyMedium.copy(color = NexoraWidgetTheme.Success)
                    )
                }
            } else {
                val badgeColor = when {
                    assignment.daysLeft <= 1 -> NexoraWidgetTheme.Error
                    assignment.daysLeft <= 3 -> NexoraWidgetTheme.Warning
                    else -> NexoraWidgetTheme.Success
                }

                val daysLeftText = when {
                    assignment.daysLeft <= 0 -> "Due Today"
                    assignment.daysLeft == 1 -> "1 day left"
                    else -> "${assignment.daysLeft} days left"
                }

                Column(
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    verticalAlignment = Alignment.Top,
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = assignment.subjectName,
                            style = GlanceTypography.titleMedium.copy(color = GlanceTheme.colors.onSurface),
                            modifier = GlanceModifier.defaultWeight()
                        )
                        Text(
                            text = daysLeftText,
                            style = GlanceTypography.labelSmall.copy(color = badgeColor)
                        )
                    }

                    Spacer(modifier = GlanceModifier.height(4.dp))

                    Text(
                        text = assignment.title,
                        style = GlanceTypography.bodyMedium.copy(color = GlanceTheme.colors.onSurfaceVariant)
                    )

                    Spacer(modifier = GlanceModifier.height(4.dp))

                    Text(
                        text = assignment.dueDate,
                        style = GlanceTypography.labelSmall.copy(color = GlanceTheme.colors.onSurfaceVariant)
                    )
                }

                Spacer(modifier = GlanceModifier.height(4.dp))

                val urgencyLabel = if (assignment.daysLeft <= 1) "Urgent" else "Pending"
                Text(
                    text = urgencyLabel,
                    style = GlanceTypography.labelSmall.copy(color = badgeColor)
                )
            }
        }
    }
}