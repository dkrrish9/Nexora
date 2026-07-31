package com.example.nexora.features.dashboard.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    // --- Skills ---
    @Query("SELECT * FROM skills WHERE userId = :userId")
    fun getSkillsFlow(userId: String): Flow<List<SkillEntity>>

    @Query("SELECT * FROM skills WHERE userId = :userId")
    suspend fun getSkills(userId: String): List<SkillEntity>

    @Upsert
    suspend fun upsertSkill(skill: SkillEntity)

    @Upsert
    suspend fun upsertSkills(skills: List<SkillEntity>)

    @Query("DELETE FROM skills WHERE id = :skillId")
    suspend fun deleteSkill(skillId: String)

    @Query("DELETE FROM skills WHERE userId = :userId")
    suspend fun clearSkillsForUser(userId: String)

    // --- Achievements ---
    @Query("SELECT * FROM achievements WHERE userId = :userId ORDER BY date DESC")
    fun getAchievementsFlow(userId: String): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements WHERE userId = :userId")
    suspend fun getAchievements(userId: String): List<AchievementEntity>

    @Upsert
    suspend fun upsertAchievement(achievement: AchievementEntity)

    @Upsert
    suspend fun upsertAchievements(achievements: List<AchievementEntity>)

    @Query("DELETE FROM achievements WHERE id = :achievementId")
    suspend fun deleteAchievement(achievementId: String)

    // --- Role Requests ---
    @Query("SELECT * FROM role_requests WHERE userId = :userId ORDER BY createdAt DESC")
    fun getRoleRequestsFlow(userId: String): Flow<List<RoleRequestEntity>>

    @Query("SELECT * FROM role_requests ORDER BY createdAt DESC")
    fun getAllRoleRequestsFlow(): Flow<List<RoleRequestEntity>>

    @Upsert
    suspend fun upsertRoleRequest(request: RoleRequestEntity)

    @Upsert
    suspend fun upsertRoleRequests(requests: List<RoleRequestEntity>)

    // --- Privacy Settings ---
    @Query("SELECT * FROM privacy_settings WHERE userId = :userId LIMIT 1")
    fun getPrivacySettingsFlow(userId: String): Flow<PrivacySettingsEntity?>

    @Query("SELECT * FROM privacy_settings WHERE userId = :userId LIMIT 1")
    suspend fun getPrivacySettings(userId: String): PrivacySettingsEntity?

    @Upsert
    suspend fun upsertPrivacySettings(settings: PrivacySettingsEntity)

    // --- Notification Preferences ---
    @Query("SELECT * FROM notification_preferences WHERE userId = :userId LIMIT 1")
    fun getNotificationPreferencesFlow(userId: String): Flow<NotificationPreferencesEntity?>

    @Query("SELECT * FROM notification_preferences WHERE userId = :userId LIMIT 1")
    suspend fun getNotificationPreferences(userId: String): NotificationPreferencesEntity?

    @Upsert
    suspend fun upsertNotificationPreferences(preferences: NotificationPreferencesEntity)

    // --- Linked Accounts ---
    @Query("SELECT * FROM linked_accounts WHERE userId = :userId LIMIT 1")
    fun getLinkedAccountsFlow(userId: String): Flow<LinkedAccountsEntity?>

    @Query("SELECT * FROM linked_accounts WHERE userId = :userId LIMIT 1")
    suspend fun getLinkedAccounts(userId: String): LinkedAccountsEntity?

    @Upsert
    suspend fun upsertLinkedAccounts(accounts: LinkedAccountsEntity)
}
