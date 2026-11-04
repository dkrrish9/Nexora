package com.example.nexora.core.widget

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Restaurant

enum class WidgetType(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    CLASSES(
        "Today's Classes",
        "Schedule, rooms, and upcoming lectures",
        Icons.Filled.DateRange
    ),
    ATTENDANCE(
        "Attendance",
        "Overall and subject-wise attendance stats",
        Icons.Filled.PieChart
    ),
    MESS(
        "Mess Menu",
        "Daily meals and active meal highlighting",
        Icons.Filled.Restaurant
    ),
    ASSIGNMENT(
        "Next Assignment",
        "Upcoming assignment dues and countdowns",
        Icons.Filled.Assignment
    )
}