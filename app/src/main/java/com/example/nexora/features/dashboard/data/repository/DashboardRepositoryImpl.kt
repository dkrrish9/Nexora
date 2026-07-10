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
import com.example.nexora.features.mess.domain.model.DayOfWeek
import com.example.nexora.features.mess.domain.model.MealType
import com.example.nexora.features.mess.domain.repository.MessRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DashboardRepositoryImpl @Inject constructor(
    private val mockDataSource: MockDashboardDataSource,
    private val messRepository: MessRepository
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
        return try {
            val meals = messRepository.observeWeeklyMenu().first()
            val today = DayOfWeek.valueOf(java.time.LocalDate.now().dayOfWeek.name)
            val todayMeals = meals.filter { it.day == today }
            
            MessMenuModel(
                breakfast = todayMeals.find { it.type == MealType.BREAKFAST }?.foodItems ?: emptyList(),
                lunch = todayMeals.find { it.type == MealType.LUNCH }?.foodItems ?: emptyList(),
                snacks = todayMeals.find { it.type == MealType.SNACKS }?.foodItems ?: emptyList(),
                dinner = todayMeals.find { it.type == MealType.DINNER }?.foodItems ?: emptyList()
            )
        } catch (e: Exception) {
            mockDataSource.getTodayMessMenu()
        }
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
        return try {
            val messAnnouncements = messRepository.observeAnnouncements().first()
            messAnnouncements.map {
                AnnouncementModel(
                    id = it.announcementId,
                    title = it.title,
                    date = java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault()).format(java.util.Date(it.date)),
                    sender = it.postedBy
                )
            }.ifEmpty { mockDataSource.getAnnouncements() }
        } catch (e: Exception) {
            mockDataSource.getAnnouncements()
        }
    }
}
