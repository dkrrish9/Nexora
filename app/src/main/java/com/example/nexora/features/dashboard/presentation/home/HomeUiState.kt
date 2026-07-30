package com.example.nexora.features.dashboard.presentation.home

import com.example.nexora.features.dashboard.domain.model.AnnouncementModel
import com.example.nexora.features.dashboard.domain.model.AssignmentModel
import com.example.nexora.features.dashboard.domain.model.AttendanceModel
import com.example.nexora.features.dashboard.domain.model.ClassModel
import com.example.nexora.features.dashboard.domain.model.EventModel
import com.example.nexora.features.dashboard.domain.model.MessMenuModel
import com.example.nexora.features.dashboard.domain.model.WeatherModel

data class HomeUiState(
    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val greeting: String = "",
    val classes: List<ClassModel> = emptyList(),
    val assignments: List<AssignmentModel> = emptyList(),
    val attendance: AttendanceModel? = null,
    val messMenu: MessMenuModel? = null,
    val events: List<EventModel> = emptyList(),
    val weather: WeatherModel? = null,
    val announcements: List<AnnouncementModel> = emptyList(),
    val isDeveloper: Boolean = false,
    val hasImportantBadge: Boolean = false,
    val unreadNotificationsCount: Int = 0
)
