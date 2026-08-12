package com.example.nexora.features.dashboard.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "skills")
data class SkillEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val category: String,
    val proficiency: String
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val category: String,
    val description: String,
    val date: String,
    val certificateImageUrl: String,
    val certificatePdfUrl: String,
    val issuedBy: String
)

@Entity(tableName = "role_requests")
data class RoleRequestEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String,
    val requestedRole: String,
    val organization: String,
    val reason: String,
    val supportingDocumentUrl: String,
    val status: String,
    val createdAt: Long,
    val reviewedAt: Long? = null,
    val reviewedBy: String? = null
)

@Entity(tableName = "privacy_settings")
data class PrivacySettingsEntity(
    @PrimaryKey val userId: String,
    val showSkills: Boolean,
    val showAchievements: Boolean,
    val showPhoneNumber: Boolean,
    val showEmail: Boolean,
    val showCommunityProfile: Boolean,
    val showLinkedAccounts: Boolean = true,
    val isPublicProfile: Boolean = true
)

@Entity(tableName = "notification_preferences")
data class NotificationPreferencesEntity(
    @PrimaryKey val userId: String,
    val assignments: Boolean,
    val exams: Boolean,
    val events: Boolean,
    val clubs: Boolean,
    val community: Boolean,
    val marketplace: Boolean,
    val lostAndFound: Boolean,
    val placement: Boolean,
    val generalAnnouncements: Boolean
)

@Entity(tableName = "linked_accounts")
data class LinkedAccountsEntity(
    @PrimaryKey val userId: String,
    val githubUrl: String,
    val linkedinUrl: String,
    val portfolioUrl: String,
    val leetcodeUrl: String,
    val codeforcesUrl: String,
    val codechefUrl: String,
    val hackerrankUrl: String
)
