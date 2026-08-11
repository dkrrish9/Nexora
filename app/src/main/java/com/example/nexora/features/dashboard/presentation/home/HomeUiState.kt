package com.example.nexora.features.dashboard.presentation.home

import com.example.nexora.features.dashboard.domain.model.AnnouncementModel
import com.example.nexora.features.dashboard.domain.model.AssignmentModel
import com.example.nexora.features.dashboard.domain.model.AttendanceModel
import com.example.nexora.features.dashboard.domain.model.ClassModel
import com.example.nexora.features.dashboard.domain.model.EventModel
import com.example.nexora.features.dashboard.domain.model.MessMenuModel
import com.example.nexora.features.dashboard.domain.model.WeatherModel

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class HomeUiState(
    val greeting: String = "",
    val isDeveloper: Boolean = false,
    val isCR: Boolean = false,
    val currentUserName: String = "Class Representative",
    val hasImportantBadge: Boolean = false,
    val unreadNotificationsCount: Int = 0,
    val weather: WidgetState<WeatherModel> = WidgetState.Loading,
    val announcements: WidgetState<ImmutableList<AnnouncementModel>> = WidgetState.Loading,
    val classes: WidgetState<ImmutableList<ClassModel>> = WidgetState.Loading,
    val assignments: WidgetState<ImmutableList<AssignmentModel>> = WidgetState.Loading,
    val attendance: WidgetState<AttendanceModel> = WidgetState.Loading,
    val messMenu: WidgetState<MessMenuModel> = WidgetState.Loading,
    val events: WidgetState<ImmutableList<EventModel>> = WidgetState.Loading
)
