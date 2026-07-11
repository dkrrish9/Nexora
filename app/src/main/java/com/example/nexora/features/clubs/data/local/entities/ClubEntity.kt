package com.example.nexora.features.clubs.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.nexora.features.clubs.domain.model.RecruitmentStatus

@Entity(tableName = "clubs")
data class ClubEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val parentOrganization: String?,
    val description: String,
    val vision: String,
    val mission: String,
    val bannerUrl: String,
    val logoUrl: String,
    val facultyCoordinatorName: String,
    val facultyCoordinatorEmail: String,
    val contactEmail: String,
    val socialLinks: String, // Stored as JSON string
    val recruitmentStatus: RecruitmentStatus,
    val membersCount: Int
)
