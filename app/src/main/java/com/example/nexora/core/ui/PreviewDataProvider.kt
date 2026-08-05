package com.example.nexora.core.ui

import com.example.nexora.data.model.User
import com.example.nexora.features.dashboard.domain.model.*

object PreviewDataProvider {
    val sampleUser = User(
        uid = "preview_user_1",
        name = "Preview Student",
        email = "student@nexora.edu",
        rollNumber = "21CSE001",
        branch = "CSE",
        year = "3rd",
        semester = 5,
        roles = listOf("Student")
    )

    val sampleWeather = WeatherModel(
        temperature = "28°C",
        condition = "Partly Cloudy",
        location = "Lucknow"
    )

    val sampleAttendance = AttendanceModel(
        percentage = 0.88f,
        present = 44,
        absent = 6,
        targetPercentage = 0.75f
    )
}
