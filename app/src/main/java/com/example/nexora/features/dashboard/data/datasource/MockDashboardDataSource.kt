package com.example.nexora.features.dashboard.data.datasource

import com.example.nexora.features.dashboard.domain.model.AnnouncementModel
import com.example.nexora.features.dashboard.domain.model.AssignmentModel
import com.example.nexora.features.dashboard.domain.model.AttendanceModel
import com.example.nexora.features.dashboard.domain.model.ClassModel
import com.example.nexora.features.dashboard.domain.model.EventModel
import com.example.nexora.features.dashboard.domain.model.MessMenuModel
import com.example.nexora.features.dashboard.domain.model.WeatherModel
import javax.inject.Inject

class MockDashboardDataSource @Inject constructor() {
    
    fun getGreeting(): String = "Good Morning, Krrish!"

    fun getTodayClasses(): List<ClassModel> = listOf(
        ClassModel("1", "Data Structures", "09:00 AM - 10:30 AM", "Dr. A. Sharma", "Room 302", isUpcoming = false),
        ClassModel("2", "Operating Systems", "11:00 AM - 12:30 PM", "Prof. R. Kumar", "Room 305", isUpcoming = true),
        ClassModel("3", "Machine Learning", "02:00 PM - 03:30 PM", "Dr. S. Singh", "Lab 1", isUpcoming = false)
    )

    fun getTodayAssignments(): List<AssignmentModel> = listOf(
        AssignmentModel("1", "Data Structures", "Implement Red-Black Tree", "Today, 11:59 PM", AssignmentModel.Priority.HIGH),
        AssignmentModel("2", "Operating Systems", "Process Synchronization Lab", "Tomorrow, 10:00 AM", AssignmentModel.Priority.MEDIUM)
    )

    fun getAttendance(): AttendanceModel = AttendanceModel(
        subjects = listOf(
            com.example.nexora.features.dashboard.domain.model.SubjectAttendanceModel(
                subjectName = "Mathematics",
                present = 20,
                total = 25,
                percentage = 0.8f,
                classesRequired = 0
            ),
            com.example.nexora.features.dashboard.domain.model.SubjectAttendanceModel(
                subjectName = "Physics",
                present = 15,
                total = 22,
                percentage = 0.68f,
                classesRequired = 2
            )
        )
    )

    fun getTodayMessMenu(): MessMenuModel = MessMenuModel(
        breakfast = listOf("Aloo Paratha", "Curd", "Tea/Coffee"),
        lunch = listOf("Dal Makhani", "Paneer Butter Masala", "Roti", "Rice"),
        snacks = listOf("Samosa", "Chutney", "Tea"),
        dinner = listOf("Mixed Veg", "Dal Tadka", "Roti", "Rice", "Gulab Jamun")
    )

    fun getUpcomingEvents(): List<EventModel> = listOf(
        EventModel("1", "Tech Symposium 2026", "Tomorrow, 10:00 AM", "Upcoming"),
        EventModel("2", "Hackathon Pitching", "Friday, 02:00 PM", "Upcoming")
    )

    fun getWeather(): WeatherModel = WeatherModel(
        temperature = "28°C",
        condition = "Sunny",
        location = "Lucknow"
    )

    fun getAnnouncements(): List<AnnouncementModel> = listOf(
        AnnouncementModel("1", "Mid-Semester Exams Date Sheet Released", "2 hours ago", "Academic Section"),
        AnnouncementModel("2", "Library will remain closed on Sunday", "5 hours ago", "Chief Librarian")
    )
}
