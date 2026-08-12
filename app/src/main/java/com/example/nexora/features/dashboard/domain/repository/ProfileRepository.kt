package com.example.nexora.features.dashboard.domain.repository

import android.net.Uri
import com.example.nexora.data.model.User
import com.example.nexora.features.dashboard.domain.model.*
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    // --- Skills ---
    fun observeSkills(userId: String): Flow<List<Skill>>
    suspend fun getSkillsRemote(userId: String): Result<List<Skill>>
    suspend fun refreshSkills(userId: String): Result<Unit>
    suspend fun saveSkill(skill: Skill): Result<Unit>
    suspend fun deleteSkill(userId: String, skillId: String): Result<Unit>

    // --- Achievements ---
    fun observeAchievements(userId: String): Flow<List<Achievement>>
    suspend fun getAchievementsRemote(userId: String): Result<List<Achievement>>
    suspend fun refreshAchievements(userId: String): Result<Unit>
    suspend fun saveAchievement(achievement: Achievement, certificateImageUri: Uri? = null, certificatePdfUri: Uri? = null): Result<Unit>
    suspend fun deleteAchievement(userId: String, achievementId: String): Result<Unit>

    // --- Role Requests ---
    fun observeRoleRequests(userId: String): Flow<List<RoleRequest>>
    fun observeAllRoleRequests(): Flow<List<RoleRequest>>
    suspend fun submitRoleRequest(request: RoleRequest, documentUri: Uri? = null): Result<Unit>
    suspend fun getAllRoleRequests(): Result<List<RoleRequest>>
    suspend fun updateRoleRequestStatus(requestId: String, status: RoleRequestStatus, reviewerUid: String = "developer"): Result<Unit>

    // --- Privacy Settings ---
    fun observePrivacySettings(userId: String): Flow<PrivacySettings>
    suspend fun getPrivacySettingsRemote(userId: String): Result<PrivacySettings>
    suspend fun updatePrivacySettings(settings: PrivacySettings): Result<Unit>

    // --- Notification Preferences ---
    fun observeNotificationPreferences(userId: String): Flow<NotificationPreferences>
    suspend fun updateNotificationPreferences(preferences: NotificationPreferences): Result<Unit>

    // --- Linked Accounts ---
    fun observeLinkedAccounts(userId: String): Flow<LinkedAccounts>
    suspend fun getLinkedAccountsRemote(userId: String): Result<LinkedAccounts>
    suspend fun updateLinkedAccounts(accounts: LinkedAccounts): Result<Unit>

    // --- Profile Picture Upload ---
    suspend fun uploadProfilePicture(userId: String, imageUri: Uri): Result<String>
    suspend fun uploadBannerPicture(userId: String, imageUri: Uri): Result<String>

    // --- User Profile Update ---
    suspend fun updatePersonalDetails(
        user: User,
        personalEmail: String,
        phoneNumber: String,
        gender: String,
        dob: String,
        hostelStatus: String,
        hostelName: String,
        roomNumber: String,
        bio: String
    ): Result<Unit>

    // --- CR Announcements ---
    suspend fun createCRAnnouncement(announcement: com.example.nexora.features.dashboard.domain.model.CRAnnouncement): Result<com.example.nexora.features.dashboard.domain.model.CRAnnouncement>
    fun observeCRAnnouncements(): Flow<List<com.example.nexora.features.dashboard.domain.model.CRAnnouncement>>
    suspend fun deleteCRAnnouncement(announcementId: String): Result<Unit>
}
