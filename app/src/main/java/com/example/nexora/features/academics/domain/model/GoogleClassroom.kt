package com.example.nexora.features.academics.domain.model


enum class AssignmentStatus {
    PENDING,
    COMPLETED,
    MISSED,
    TURNED_IN_LATE,
    GRADED,
    UNKNOWN
}

data class GoogleClassroomCourse(
    val id: String,
    val name: String,
    val descriptionHeading: String? = null,
    val courseState: String,
    val alternateLink: String
)

data class GoogleClassroomAssignment(
    val id: String,
    val courseId: String,
    val title: String,
    val description: String?,
    val state: String,
    val alternateLink: String,
    val creationTime: String,
    val updateTime: String,
    val dueDate: String? = null,
    val dueTime: String? = null,
    val status: AssignmentStatus = AssignmentStatus.UNKNOWN
)
