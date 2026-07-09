package com.example.nexora.features.academics.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.nexora.features.academics.domain.model.Subject

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val id: String,
    val subjectName: String,
    val facultyName: String,
    val credits: Int,
    val classroom: String,
    val labDetails: String,
    val courseDescription: String,
    val syllabusUrl: String,
    val referenceBooks: List<String>,
    val branch: String,
    val semester: Int
) {
    fun toDomain() = Subject(
        id = id,
        subjectName = subjectName,
        facultyName = facultyName,
        credits = credits,
        classroom = classroom,
        labDetails = labDetails,
        courseDescription = courseDescription,
        syllabusUrl = syllabusUrl,
        referenceBooks = referenceBooks,
        branch = branch,
        semester = semester
    )
}

fun Subject.toEntity() = SubjectEntity(
    id = id,
    subjectName = subjectName,
    facultyName = facultyName,
    credits = credits,
    classroom = classroom,
    labDetails = labDetails,
    courseDescription = courseDescription,
    syllabusUrl = syllabusUrl,
    referenceBooks = referenceBooks,
    branch = branch,
    semester = semester
)
