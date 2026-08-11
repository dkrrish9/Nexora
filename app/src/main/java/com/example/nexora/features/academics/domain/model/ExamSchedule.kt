package com.example.nexora.features.academics.domain.model

data class ExamSchedule(
    val id: String = "",
    val title: String = "",
    val type: ExamType = ExamType.MID_SEM,
    val subjectName: String = "",
    val date: Long = 0L,
    val time: String = "",
    val room: String = "",
    val faculty: String = "",
    val branch: String = "",
    val semester: Int = 1,
    val link: String? = null
)

enum class ExamType {
    MID_SEM,
    END_SEM,
    PRACTICAL,
    QUIZ
}
