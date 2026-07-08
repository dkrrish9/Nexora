package com.example.nexora.features.academics.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.nexora.features.academics.domain.model.AttendanceRecord

@Entity(tableName = "attendance_records")
data class AttendanceEntity(
    @PrimaryKey val id: String,
    val subjectName: String,
    val classesAttended: Int,
    val totalClasses: Int,
    val batchId: String,
    val studentId: String
) {
    fun toDomain() = AttendanceRecord(
        id = id,
        subjectName = subjectName,
        classesAttended = classesAttended,
        totalClasses = totalClasses,
        batchId = batchId,
        studentId = studentId
    )
}

fun AttendanceRecord.toEntity() = AttendanceEntity(
    id = id,
    subjectName = subjectName,
    classesAttended = classesAttended,
    totalClasses = totalClasses,
    batchId = batchId,
    studentId = studentId
)
