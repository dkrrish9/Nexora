package com.example.nexora.features.academics.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.nexora.features.academics.domain.model.TimetableEntry

@Entity(tableName = "timetable_entries")
data class TimetableEntity(
    @PrimaryKey val id: String,
    val subjectName: String,
    val facultyName: String,
    val roomNumber: String,
    val dayOfWeek: Int,
    val startTime: String,
    val endTime: String,
    val isLab: Boolean,
    val branch: String,
    val semester: Int
) {
    fun toDomain() = TimetableEntry(
        id = id,
        subjectName = subjectName,
        facultyName = facultyName,
        roomNumber = roomNumber,
        dayOfWeek = dayOfWeek,
        startTime = startTime,
        endTime = endTime,
        isLab = isLab,
        branch = branch,
        semester = semester
    )
}

fun TimetableEntry.toEntity() = TimetableEntity(
    id = id,
    subjectName = subjectName,
    facultyName = facultyName,
    roomNumber = roomNumber,
    dayOfWeek = dayOfWeek,
    startTime = startTime,
    endTime = endTime,
    isLab = isLab,
    branch = branch,
    semester = semester
)
