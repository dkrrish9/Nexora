package com.example.nexora.features.dashboard.data.repository

import com.example.nexora.features.dashboard.data.datasource.MockDashboardDataSource
import com.example.nexora.features.dashboard.domain.model.AnnouncementModel
import com.example.nexora.features.dashboard.domain.model.AssignmentModel
import com.example.nexora.features.dashboard.domain.model.AttendanceModel
import com.example.nexora.features.dashboard.domain.model.ClassModel
import com.example.nexora.features.dashboard.domain.model.EventModel
import com.example.nexora.features.dashboard.domain.model.MessMenuModel
import com.example.nexora.features.dashboard.domain.model.WeatherModel
import com.example.nexora.features.dashboard.domain.repository.DashboardRepository
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DashboardRepositoryImpl @Inject constructor(
    private val mockDataSource: MockDashboardDataSource
) : DashboardRepository {

    // Simulating network delay for realistic loading states
    private val NETWORK_DELAY = 1000L

    override suspend fun getGreeting(): String {
        delay(NETWORK_DELAY)
        return mockDataSource.getGreeting()
    }

    override suspend fun getTodayClasses(): List<ClassModel> {
        delay(NETWORK_DELAY)
        return mockDataSource.getTodayClasses()
    }

    override suspend fun getTodayAssignments(): List<AssignmentModel> {
        delay(NETWORK_DELAY)
        return mockDataSource.getTodayAssignments()
    }

    override suspend fun getAttendance(): AttendanceModel {
        delay(NETWORK_DELAY)
        return mockDataSource.getAttendance()
    }

    override suspend fun getTodayMessMenu(): MessMenuModel {
        delay(NETWORK_DELAY)
        return mockDataSource.getTodayMessMenu()
    }

    override suspend fun getUpcomingEvents(): List<EventModel> {
        delay(NETWORK_DELAY)
        return mockDataSource.getUpcomingEvents()
    }

    override suspend fun getWeather(): WeatherModel {
        delay(NETWORK_DELAY)
        return mockDataSource.getWeather()
    }

    override suspend fun getAnnouncements(): List<AnnouncementModel> {
        delay(NETWORK_DELAY)
        return mockDataSource.getAnnouncements()
    }
}
