package com.example.nexora.features.dashboard.domain.repository

import com.example.nexora.features.dashboard.domain.model.AnnouncementModel
import com.example.nexora.features.dashboard.domain.model.AssignmentModel
import com.example.nexora.features.dashboard.domain.model.AttendanceModel
import com.example.nexora.features.dashboard.domain.model.ClassModel
import com.example.nexora.features.dashboard.domain.model.EventModel
import com.example.nexora.features.dashboard.domain.model.MessMenuModel
import com.example.nexora.features.dashboard.domain.model.WeatherModel

interface DashboardRepository {
    suspend fun getGreeting(): String
    suspend fun getTodayClasses(): List<ClassModel>
    suspend fun getTodayAssignments(): List<AssignmentModel>
    suspend fun getAttendance(): AttendanceModel
    suspend fun getTodayMessMenu(): MessMenuModel
    suspend fun getUpcomingEvents(): List<EventModel>
    suspend fun getWeather(): WeatherModel
    suspend fun getAnnouncements(): List<AnnouncementModel>
}
