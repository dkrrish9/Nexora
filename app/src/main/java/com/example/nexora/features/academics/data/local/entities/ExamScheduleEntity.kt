package com.example.nexora.features.academics.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.nexora.features.academics.domain.model.ExamSchedule
import com.example.nexora.features.academics.domain.model.ExamType

@Entity(tableName = "exam_schedules")
data class ExamScheduleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val type: String, // ExamType enum as String
    val subjectName: String,
    val date: Long,
    val time: String,
    val room: String,
    val faculty: String,
    val branch: String,
    val semester: Int,
    val link: String? = null
) {
    fun toDomain() = ExamSchedule(
        id = id,
        title = title,
        type = ExamType.valueOf(type),
        subjectName = subjectName,
        date = date,
        time = time,
        room = room,
        faculty = faculty,
        branch = branch,
        semester = semester,
        link = link
    )
}

fun ExamSchedule.toEntity() = ExamScheduleEntity(
    id = id,
    title = title,
    type = type.name,
    subjectName = subjectName,
    date = date,
    time = time,
    room = room,
    faculty = faculty,
    branch = branch,
    semester = semester,
    link = link
)
