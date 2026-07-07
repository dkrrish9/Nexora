package com.example.nexora.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters

@Entity(tableName = "users")
@TypeConverters(StringListConverter::class)
data class UserEntity(
    @PrimaryKey val uid: String,
    val name: String,
    val email: String,
    val rollNumber: String,
    val branch: String,
    val year: String,
    val section: String,
    val hostelStatus: String,
    val batchId: String,
    val joinedClubIds: List<String>,
    val pendingRoleRequests: List<String>,
    val roles: List<String>
)

class StringListConverter {
    @TypeConverter
    fun fromList(list: List<String>): String = list.joinToString(",")

    @TypeConverter
    fun toList(value: String): List<String> =
        if (value.isBlank()) emptyList() else value.split(",")
}
