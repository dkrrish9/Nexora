package com.example.nexora.features.academics.domain.model

data class AttendanceRecord(
    val id: String = "",
    val subjectName: String = "",
    val classesAttended: Int = 0,
    val totalClasses: Int = 0,
    val branch: String = "",
    val semester: Int = 1,
    val studentId: String = "" // if we want to store student specific attendance
)
