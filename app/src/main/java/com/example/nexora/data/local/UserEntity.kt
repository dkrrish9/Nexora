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
    val personalEmail: String = "",
    val phoneNumber: String = "",
    val rollNumber: String,
    val branch: String,
    val year: String,
    val semester: Int,
    val section: String = "",
    val hostelStatus: String,
    val hostelName: String = "",
    val roomNumber: String = "",
    val gender: String = "",
    val dob: String = "",
    val profilePicUrl: String = "",
    val bannerPicUrl: String = "",
    val batchId: String,
    val joinedClubIds: List<String>,
    val pendingRoleRequests: List<String>,
    val roles: List<String>,
    val bio: String,
    val skills: List<String>,
    val interests: List<String>,
    val techStack: List<String>,
    val githubUrl: String,
    val linkedinUrl: String,
    val contributionScore: Int,
    val communityReputation: Int,
    val badges: List<String>,
    val projects: List<String>
)

class StringListConverter {
    @TypeConverter
    fun fromList(list: List<String>): String = list.joinToString(",")

    @TypeConverter
    fun toList(value: String): List<String> =
        if (value.isBlank()) emptyList() else value.split(",")
}
