package com.example.nexora.features.calendar.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.nexora.features.calendar.domain.model.Holiday

@Entity(tableName = "holidays")
data class HolidayEntity(
    @PrimaryKey val id: String,
    val name: String,
    val date: Long,
    val description: String
) {
    fun toDomain() = Holiday(
        id = id,
        name = name,
        date = date,
        description = description
    )

    companion object {
        fun fromDomain(holiday: Holiday) = HolidayEntity(
            id = holiday.id,
            name = holiday.name,
            date = holiday.date,
            description = holiday.description
        )
    }
}
