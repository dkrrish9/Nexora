package com.example.nexora.features.dashboard.domain.model

data class ClassModel(
    val id: String,
    val subject: String,
    val time: String,
    val faculty: String,
    val room: String,
    val isUpcoming: Boolean = false
)

data class AssignmentModel(
    val id: String,
    val subject: String,
    val title: String,
    val dueDate: String,
    val priority: Priority
) {
    enum class Priority { HIGH, MEDIUM, LOW }
}

data class EventModel(
    val id: String,
    val title: String,
    val date: String,
    val statusTag: String,
    val imageUrl: String? = null // Placeholder for Coil later
)

data class MessMenuModel(
    val breakfast: List<String>,
    val lunch: List<String>,
    val snacks: List<String>,
    val dinner: List<String>
)

data class WeatherModel(
    val temperature: String,
    val condition: String,
    val location: String
)

data class AnnouncementModel(
    val id: String,
    val title: String,
    val date: String,
    val sender: String,
    val route: String? = null,
    val content: String = "",
    val targetClass: String = "",
    val isUrgent: Boolean = false,
    val postedByUid: String = "",
    val isCRAnnouncement: Boolean = false
)

data class SubjectAttendanceModel(
    val subjectName: String,
    val present: Int,
    val total: Int,
    val percentage: Float,
    val classesRequired: Int
)

data class AttendanceModel(
    val subjects: List<SubjectAttendanceModel>
)
