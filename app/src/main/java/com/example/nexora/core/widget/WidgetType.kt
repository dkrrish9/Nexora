package com.example.nexora.core.widget

import android.widget.RemoteViews
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Restaurant
import com.example.nexora.R

enum class WidgetType(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val layoutRes: Int,
    val emptyTextId: Int,
    val containerId: Int,
    val titleId: Int,
    val secondaryTitleId: Int? = null
) {
    CLASSES(
        "Today's Classes",
        "Schedule, rooms, and upcoming lectures",
        Icons.Filled.DateRange,
        R.layout.widget_classes,
        R.id.widget_empty_text,
        R.id.widget_container,
        R.id.widget_day_title,
        R.id.widget_date_title
    ),
    ATTENDANCE(
        "Attendance",
        "Overall and subject-wise attendance stats",
        Icons.Filled.PieChart,
        R.layout.widget_attendance,
        R.id.widget_status_text,
        R.id.widget_container,
        R.id.widget_title,
        R.id.widget_target_text
    ),
    MESS(
        "Mess Menu",
        "Daily meals and active meal highlighting",
        Icons.Filled.Restaurant,
        R.layout.widget_mess,
        R.id.widget_empty_text,
        R.id.widget_container,
        R.id.widget_title
    ),
    ASSIGNMENT(
        "Next Assignment",
        "Upcoming assignment dues and countdowns",
        Icons.Filled.Assignment,
        R.layout.widget_assignment,
        R.id.widget_empty_text,
        R.id.widget_container,
        R.id.widget_title
    );

    fun createRemoteViews(context: android.content.Context): RemoteViews {
        return RemoteViews(context.packageName, layoutRes)
    }
}