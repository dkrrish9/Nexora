package com.example.nexora.features.academics.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.nexora.features.academics.domain.model.Grade

@Entity(tableName = "grades")
data class GradeEntity(
    @PrimaryKey val id: String,
    val subjectName: String,
    val credits: Int,
    val gradeValue: Float,
    val semester: Int
) {
    fun toDomain() = Grade(
        id = id,
        subjectName = subjectName,
        credits = credits,
        gradeValue = gradeValue,
        semester = semester
    )
}

fun Grade.toEntity() = GradeEntity(
    id = id,
    subjectName = subjectName,
    credits = credits,
    gradeValue = gradeValue,
    semester = semester
)
