package com.example.nexora.features.dashboard.domain.repository

import com.example.nexora.features.dashboard.domain.model.AnnouncementModel
import com.example.nexora.features.dashboard.domain.model.AssignmentModel
import com.example.nexora.features.dashboard.domain.model.AttendanceModel
import com.example.nexora.features.dashboard.domain.model.ClassModel
import com.example.nexora.features.dashboard.domain.model.EventModel
import com.example.nexora.features.dashboard.domain.model.MessMenuModel
import com.example.nexora.features.dashboard.domain.model.WeatherModel
import kotlinx.coroutines.flow.Flow

interface DashboardRepository {
    fun getGreeting(): Flow<String>
    fun observeTodayClasses(): Flow<List<ClassModel>>
    fun observeTodayAssignments(): Flow<List<AssignmentModel>>
    fun observeAttendance(): Flow<AttendanceModel>
    fun observeTodayMessMenu(): Flow<MessMenuModel>
    fun observeUpcomingEvents(): Flow<List<EventModel>>
    fun observeWeather(): Flow<WeatherModel>
    fun observeAnnouncements(): Flow<List<AnnouncementModel>>
}
