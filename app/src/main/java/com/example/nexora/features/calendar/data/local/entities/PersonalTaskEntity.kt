package com.example.nexora.features.calendar.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.nexora.features.calendar.domain.model.PersonalTask

@Entity(tableName = "personal_tasks")
data class PersonalTaskEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val description: String,
    val date: Long,
    val startTime: String?,
    val endTime: String?,
    val reminderTime: Long?,
    val isCompleted: Boolean
) {
    fun toDomain() = PersonalTask(
        id = id,
        userId = userId,
        title = title,
        description = description,
        date = date,
        startTime = startTime,
        endTime = endTime,
        reminderTime = reminderTime,
        isCompleted = isCompleted
    )

    companion object {
        fun fromDomain(task: PersonalTask) = PersonalTaskEntity(
            id = task.id,
            userId = task.userId,
            title = task.title,
            description = task.description,
            date = task.date,
            startTime = task.startTime,
            endTime = task.endTime,
            reminderTime = task.reminderTime,
            isCompleted = task.isCompleted
        )
    }
}
