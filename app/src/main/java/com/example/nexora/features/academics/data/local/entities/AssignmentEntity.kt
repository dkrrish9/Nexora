package com.example.nexora.features.academics.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.nexora.features.academics.domain.model.Assignment

@Entity(tableName = "assignments")
data class AssignmentEntity(
    @PrimaryKey val id: String,
    val subjectName: String,
    val title: String,
    val description: String,
    val dueDate: Long,
    val priority: Int,
    val uploadedBy: String,
    val fileUrl: String,
    val branch: String,
    val semester: Int
) {
    fun toDomain() = Assignment(
        id = id,
        subjectName = subjectName,
        title = title,
        description = description,
        dueDate = dueDate,
        priority = priority,
        uploadedBy = uploadedBy,
        fileUrl = fileUrl,
        branch = branch,
        semester = semester
    )
}

fun Assignment.toEntity() = AssignmentEntity(
    id = id,
    subjectName = subjectName,
    title = title,
    description = description,
    dueDate = dueDate,
    priority = priority,
    uploadedBy = uploadedBy,
    fileUrl = fileUrl,
    branch = branch,
    semester = semester
)
