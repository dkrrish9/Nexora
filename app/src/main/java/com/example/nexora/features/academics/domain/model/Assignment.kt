package com.example.nexora.features.academics.domain.model

data class Assignment(
    val id: String = "",
    val subjectName: String = "",
    val title: String = "",
    val description: String = "",
    val dueDate: Long = 0L,
    val priority: Int = 0, // 0 = Low, 1 = Normal, 2 = High
    val uploadedBy: String = "",
    val fileUrl: String = "",
    val branch: String = "",
    val semester: Int = 1
)
