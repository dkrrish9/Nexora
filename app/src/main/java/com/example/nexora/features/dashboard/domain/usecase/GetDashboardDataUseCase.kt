package com.example.nexora.features.dashboard.domain.usecase

import com.example.nexora.features.dashboard.domain.model.AnnouncementModel
import com.example.nexora.features.dashboard.domain.model.AssignmentModel
import com.example.nexora.features.dashboard.domain.model.AttendanceModel
import com.example.nexora.features.dashboard.domain.model.ClassModel
import com.example.nexora.features.dashboard.domain.model.EventModel
import com.example.nexora.features.dashboard.domain.model.MessMenuModel
import com.example.nexora.features.dashboard.domain.model.WeatherModel
import com.example.nexora.features.dashboard.domain.repository.DashboardRepository
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.data.repository.UserRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

data class DashboardData(
    val greeting: String,
    val classes: List<ClassModel>,
    val assignments: List<AssignmentModel>,
    val attendance: AttendanceModel,
    val messMenu: MessMenuModel,
    val events: List<EventModel>,
    val weather: WeatherModel,
    val announcements: List<AnnouncementModel>
)

class GetDashboardDataUseCase @Inject constructor(
    private val repository: DashboardRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(): Result<DashboardData> = coroutineScope {
        try {
            val userDeferred = async {
                val uid = authRepository.getCurrentUser()?.uid
                if (uid != null) userRepository.getUser(uid) else null
            }
            val greetingDeferred = async { repository.getGreeting() }
            val classesDeferred = async { repository.getTodayClasses() }
            val assignmentsDeferred = async { repository.getTodayAssignments() }
            val attendanceDeferred = async { repository.getAttendance() }
            val messDeferred = async { repository.getTodayMessMenu() }
            val eventsDeferred = async { repository.getUpcomingEvents() }
            val weatherDeferred = async { repository.getWeather() }
            val announcementsDeferred = async { repository.getAnnouncements() }

            val user = userDeferred.await()
            val firstName = user?.name?.split(" ")?.firstOrNull() ?: "Student"
            val realGreeting = "Good Morning, $firstName!"

            val data = DashboardData(
                greeting = realGreeting,
                classes = classesDeferred.await(),
                assignments = assignmentsDeferred.await(),
                attendance = attendanceDeferred.await(),
                messMenu = messDeferred.await(),
                events = eventsDeferred.await(),
                weather = weatherDeferred.await(),
                announcements = announcementsDeferred.await()
            )
            Result.success(data)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
