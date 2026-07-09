package com.example.nexora.features.academics.domain.model

data class Subject(
    val id: String = "",
    val subjectName: String = "",
    val facultyName: String = "",
    val credits: Int = 0,
    val classroom: String = "",
    val labDetails: String = "",
    val courseDescription: String = "",
    val syllabusUrl: String = "",
    val referenceBooks: List<String> = emptyList(),
    val branch: String = "",
    val semester: Int = 1
)
