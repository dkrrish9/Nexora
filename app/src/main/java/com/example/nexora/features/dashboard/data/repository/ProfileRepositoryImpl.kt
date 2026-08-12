package com.example.nexora.features.dashboard.data.repository

import android.net.Uri
import com.example.nexora.data.local.UserDao
import com.example.nexora.data.model.User
import com.example.nexora.data.remote.FirestoreUserDataSource
import com.example.nexora.data.repository.toDomain
import com.example.nexora.data.repository.toEntity
import com.example.nexora.features.dashboard.data.local.*
import com.example.nexora.features.dashboard.data.remote.FirestoreProfileDataSource
import com.example.nexora.features.dashboard.domain.model.*
import com.example.nexora.features.dashboard.domain.repository.ProfileRepository
import com.example.nexora.features.resources.data.remote.CloudinaryUploadService
import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.WorkManager
import com.example.nexora.data.local.PendingSyncDao
import com.example.nexora.data.local.PendingSyncEntity
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val profileDao: ProfileDao,
    private val userDao: UserDao,
    private val firestoreUserDataSource: FirestoreUserDataSource,
    private val firestoreProfileDataSource: FirestoreProfileDataSource,
    private val cloudinaryUploadService: CloudinaryUploadService,
    private val pendingSyncDao: PendingSyncDao
) : ProfileRepository {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private suspend inline fun <reified T> queueAction(actionType: String, data: T) {
        val serialized = moshi.adapter(T::class.java).toJson(data)
        pendingSyncDao.insertAction(
            PendingSyncEntity(
                actionType = actionType,
                serializedData = serialized
            )
        )
        triggerImmediateSync()
    }

    private fun triggerImmediateSync() {
        try {
            val workManager = WorkManager.getInstance(context)
            val oneTimeRequest = androidx.work.OneTimeWorkRequestBuilder<com.example.nexora.core.sync.SyncWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            workManager.enqueue(oneTimeRequest)
        } catch (e: Exception) {
            Log.e("ProfileRepository", "Failed to trigger WorkManager", e)
        }
    }

    // --- Skills ---
    override fun observeSkills(userId: String): Flow<List<Skill>> {
        return profileDao.getSkillsFlow(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getSkillsRemote(userId: String): Result<List<Skill>> {
        return try {
            val remote = firestoreProfileDataSource.getSkills(userId)
            Result.success(remote)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun refreshSkills(userId: String): Result<Unit> {
        return try {
            val remoteSkills = firestoreProfileDataSource.getSkills(userId)
            profileDao.clearSkillsForUser(userId)
            profileDao.upsertSkills(remoteSkills.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveSkill(skill: Skill): Result<Unit> {
        return try {
            firestoreProfileDataSource.saveSkill(skill)
            profileDao.upsertSkill(skill.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteSkill(userId: String, skillId: String): Result<Unit> {
        return try {
            firestoreProfileDataSource.deleteSkill(userId, skillId)
            profileDao.deleteSkill(skillId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Achievements ---
    override fun observeAchievements(userId: String): Flow<List<Achievement>> {
        return profileDao.getAchievementsFlow(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getAchievementsRemote(userId: String): Result<List<Achievement>> {
        return try {
            val remote = firestoreProfileDataSource.getAchievements(userId)
            Result.success(remote)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun refreshAchievements(userId: String): Result<Unit> {
        return try {
            val remote = firestoreProfileDataSource.getAchievements(userId)
            profileDao.upsertAchievements(remote.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveAchievement(
        achievement: Achievement,
        certificateImageUri: Uri?,
        certificatePdfUri: Uri?
    ): Result<Unit> {
        return try {
            var imageUrl = achievement.certificateImageUrl
            var pdfUrl = achievement.certificatePdfUrl

            if (certificateImageUri != null) {
                val uploadRes = cloudinaryUploadService.uploadFile(certificateImageUri)
                if (uploadRes.isSuccess) {
                    imageUrl = uploadRes.getOrNull()?.secureUrl ?: imageUrl
                }
            }

            if (certificatePdfUri != null) {
                val uploadRes = cloudinaryUploadService.uploadFile(certificatePdfUri)
                if (uploadRes.isSuccess) {
                    pdfUrl = uploadRes.getOrNull()?.secureUrl ?: pdfUrl
                }
            }

            val finalAchievement = achievement.copy(
                certificateImageUrl = imageUrl,
                certificatePdfUrl = pdfUrl
            )

            firestoreProfileDataSource.saveAchievement(finalAchievement)
            profileDao.upsertAchievement(finalAchievement.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteAchievement(userId: String, achievementId: String): Result<Unit> {
        return try {
            firestoreProfileDataSource.deleteAchievement(userId, achievementId)
            profileDao.deleteAchievement(achievementId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private val coroutineScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.SupervisorJob())

    // --- Role Requests ---
    private val activeRoleListeners = mutableMapOf<String, com.google.firebase.firestore.ListenerRegistration>()

    override fun observeRoleRequests(userId: String): Flow<List<RoleRequest>> {
        if (!activeRoleListeners.containsKey(userId)) {
            val listener = firestoreProfileDataSource.observeRoleRequestsForUser(userId) { list ->
                coroutineScope.launch {
                    profileDao.upsertRoleRequests(list.map { it.toEntity() })
                }
            }
            activeRoleListeners[userId] = listener
        }
        return profileDao.getRoleRequestsFlow(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeAllRoleRequests(): Flow<List<RoleRequest>> = kotlinx.coroutines.flow.callbackFlow {
        val listener = firestoreProfileDataSource.observeAllRoleRequests { list ->
            coroutineScope.launch {
                profileDao.upsertRoleRequests(list.map { it.toEntity() })
            }
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    override suspend fun submitRoleRequest(request: RoleRequest, documentUri: Uri?): Result<Unit> {
        return try {
            var docUrl = request.supportingDocumentUrl
            if (documentUri != null) {
                val uploadRes = cloudinaryUploadService.uploadFile(documentUri)
                if (uploadRes.isSuccess) {
                    docUrl = uploadRes.getOrNull()?.secureUrl ?: docUrl
                }
            }
            val existingRemoteRequests = firestoreProfileDataSource.getRoleRequestsForUser(request.userId)
            val hasPendingOrApproved = existingRemoteRequests.any { 
                it.requestedRole.equals(request.requestedRole, ignoreCase = true) && 
                (it.status == RoleRequestStatus.PENDING || it.status == RoleRequestStatus.APPROVED)
            }
            if (hasPendingOrApproved) {
                return Result.failure(IllegalStateException("A pending or approved request for this role already exists."))
            }

            val finalRequest = request.copy(supportingDocumentUrl = docUrl)
            val created = firestoreProfileDataSource.createRoleRequest(finalRequest)
            profileDao.upsertRoleRequest(created.toEntity())
            
            // Update pendingRoleRequests list in User doc
            val userEntity = userDao.getUserById(request.userId)
            if (userEntity != null) {
                val updatedPending = userEntity.pendingRoleRequests + created.requestedRole
                val updatedUser = userEntity.copy(pendingRoleRequests = updatedPending.distinct())
                userDao.upsertUser(updatedUser)
                firestoreUserDataSource.saveUser(updatedUser.toDomain())
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    override suspend fun getAllRoleRequests(): Result<List<RoleRequest>> {
        return try {
            val list = firestoreProfileDataSource.getAllRoleRequests()
            profileDao.upsertRoleRequests(list.map { it.toEntity() })
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateRoleRequestStatus(requestId: String, status: RoleRequestStatus, reviewerUid: String): Result<Unit> {
        return try {
            firestoreProfileDataSource.updateRoleRequestStatus(requestId, status, reviewerUid)
            // also update local cache
            val localList = firestoreProfileDataSource.getAllRoleRequests()
            profileDao.upsertRoleRequests(localList.map { it.toEntity() })
            
            // Update local User cache
            val snap = firestoreProfileDataSource.getRoleRequestById(requestId)
            if (snap != null) {
                val userId = snap.userId
                val userEntity = userDao.getUserById(userId)
                if (userEntity != null) {
                    val pending = userEntity.pendingRoleRequests.filter { it != snap.requestedRole }
                    val roles = if (status == RoleRequestStatus.APPROVED && !userEntity.roles.contains(snap.requestedRole)) {
                        userEntity.roles + snap.requestedRole
                    } else {
                        userEntity.roles
                    }
                    userDao.upsertUser(userEntity.copy(roles = roles, pendingRoleRequests = pending))
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    // --- Privacy Settings ---
    override fun observePrivacySettings(userId: String): Flow<PrivacySettings> {
        return profileDao.getPrivacySettingsFlow(userId).map { entity ->
            entity?.toDomain() ?: PrivacySettings(userId = userId)
        }
    }

    override suspend fun getPrivacySettingsRemote(userId: String): Result<PrivacySettings> {
        return try {
            val remote = firestoreProfileDataSource.getPrivacySettings(userId)
            Result.success(remote)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePrivacySettings(settings: PrivacySettings): Result<Unit> {
        return try {
            profileDao.upsertPrivacySettings(settings.toEntity())
            queueAction("UPDATE_PRIVACY_SETTINGS", settings)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Notification Preferences ---
    override fun observeNotificationPreferences(userId: String): Flow<NotificationPreferences> {
        return profileDao.getNotificationPreferencesFlow(userId).map { entity ->
            entity?.toDomain() ?: NotificationPreferences(userId = userId)
        }
    }

    override suspend fun updateNotificationPreferences(preferences: NotificationPreferences): Result<Unit> {
        return try {
            profileDao.upsertNotificationPreferences(preferences.toEntity())
            queueAction("UPDATE_NOTIFICATION_PREFERENCES", preferences)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Linked Accounts ---
    override fun observeLinkedAccounts(userId: String): Flow<LinkedAccounts> {
        return profileDao.getLinkedAccountsFlow(userId).map { entity ->
            entity?.toDomain() ?: LinkedAccounts(userId = userId)
        }
    }

    override suspend fun getLinkedAccountsRemote(userId: String): Result<LinkedAccounts> {
        return try {
            val remote = firestoreProfileDataSource.getLinkedAccounts(userId)
            Result.success(remote)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateLinkedAccounts(accounts: LinkedAccounts): Result<Unit> {
        return try {
            firestoreProfileDataSource.saveLinkedAccounts(accounts)
            profileDao.upsertLinkedAccounts(accounts.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Profile Picture Upload ---
    override suspend fun uploadProfilePicture(userId: String, imageUri: Uri): Result<String> {
        return try {
            val uploadRes = cloudinaryUploadService.uploadFile(imageUri)
            val secureUrl = uploadRes.getOrNull()?.secureUrl ?: throw Exception("Image upload failed")
            
            val localUser = userDao.getUserById(userId)
            if (localUser != null) {
                val updated = localUser.copy(profilePicUrl = secureUrl)
                userDao.upsertUser(updated)
                firestoreUserDataSource.saveUser(updated.toDomain())
            }
            Result.success(secureUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun uploadBannerPicture(userId: String, imageUri: Uri): Result<String> {
        return try {
            val uploadRes = cloudinaryUploadService.uploadFile(imageUri)
            val secureUrl = uploadRes.getOrNull()?.secureUrl ?: throw Exception("Banner upload failed")
            
            val localUser = userDao.getUserById(userId)
            if (localUser != null) {
                val updated = localUser.copy(bannerPicUrl = secureUrl)
                userDao.upsertUser(updated)
                firestoreUserDataSource.saveUser(updated.toDomain())
            }
            Result.success(secureUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- User Profile Update ---
    override suspend fun updatePersonalDetails(
        user: User,
        personalEmail: String,
        phoneNumber: String,
        gender: String,
        dob: String,
        hostelStatus: String,
        hostelName: String,
        roomNumber: String,
        bio: String
    ): Result<Unit> {
        return try {
            val updatedUser = user.copy(
                personalEmail = personalEmail,
                phoneNumber = phoneNumber,
                gender = gender,
                dob = dob,
                hostelStatus = hostelStatus,
                hostelName = hostelName,
                roomNumber = roomNumber,
                bio = bio
            )
            userDao.upsertUser(updatedUser.toEntity())
            queueAction("EDIT_PROFILE", updatedUser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createCRAnnouncement(announcement: com.example.nexora.features.dashboard.domain.model.CRAnnouncement): Result<com.example.nexora.features.dashboard.domain.model.CRAnnouncement> {
        return firestoreProfileDataSource.createCRAnnouncement(announcement)
    }

    override fun observeCRAnnouncements(): Flow<List<com.example.nexora.features.dashboard.domain.model.CRAnnouncement>> {
        return firestoreProfileDataSource.observeCRAnnouncements()
    }

    override suspend fun deleteCRAnnouncement(announcementId: String): Result<Unit> {
        return firestoreProfileDataSource.deleteCRAnnouncement(announcementId)
    }
}

// --- Mappers ---
fun Skill.toEntity() = SkillEntity(
    id = id,
    userId = userId,
    name = name,
    category = category.name,
    proficiency = proficiency.name
)

fun SkillEntity.toDomain() = Skill(
    id = id,
    userId = userId,
    name = name,
    category = try { SkillCategory.valueOf(category) } catch (e: Exception) { SkillCategory.OTHER },
    proficiency = try { SkillProficiency.valueOf(proficiency) } catch (e: Exception) { SkillProficiency.BEGINNER }
)

fun Achievement.toEntity() = AchievementEntity(
    id = id,
    userId = userId,
    title = title,
    category = category.name,
    description = description,
    date = date,
    certificateImageUrl = certificateImageUrl,
    certificatePdfUrl = certificatePdfUrl,
    issuedBy = issuedBy
)

fun AchievementEntity.toDomain() = Achievement(
    id = id,
    userId = userId,
    title = title,
    category = try { AchievementCategory.valueOf(category) } catch (e: Exception) { AchievementCategory.OTHER },
    description = description,
    date = date,
    certificateImageUrl = certificateImageUrl,
    certificatePdfUrl = certificatePdfUrl,
    issuedBy = issuedBy
)

fun RoleRequest.toEntity() = RoleRequestEntity(
    id = id,
    userId = userId,
    userName = userName,
    requestedRole = requestedRole,
    organization = organization,
    reason = reason,
    supportingDocumentUrl = supportingDocumentUrl,
    status = status.name,
    createdAt = createdAt,
    reviewedAt = reviewedAt,
    reviewedBy = reviewedBy
)

fun RoleRequestEntity.toDomain() = RoleRequest(
    id = id,
    userId = userId,
    userName = userName,
    requestedRole = requestedRole,
    organization = organization,
    reason = reason,
    supportingDocumentUrl = supportingDocumentUrl,
    status = try { RoleRequestStatus.valueOf(status) } catch (e: Exception) { RoleRequestStatus.PENDING },
    createdAt = createdAt,
    reviewedAt = reviewedAt,
    reviewedBy = reviewedBy
)

fun PrivacySettings.toEntity() = PrivacySettingsEntity(
    userId = userId,
    showSkills = showSkills,
    showAchievements = showAchievements,
    showPhoneNumber = showPhoneNumber,
    showEmail = showEmail,
    showCommunityProfile = showCommunityProfile,
    showLinkedAccounts = showLinkedAccounts,
    isPublicProfile = isPublicProfile
)

fun PrivacySettingsEntity.toDomain() = PrivacySettings(
    userId = userId,
    showSkills = showSkills,
    showAchievements = showAchievements,
    showPhoneNumber = showPhoneNumber,
    showEmail = showEmail,
    showCommunityProfile = showCommunityProfile,
    showLinkedAccounts = showLinkedAccounts,
    isPublicProfile = isPublicProfile
)

fun NotificationPreferences.toEntity() = NotificationPreferencesEntity(
    userId = userId,
    assignments = assignments,
    exams = exams,
    events = events,
    clubs = clubs,
    community = community,
    marketplace = marketplace,
    lostAndFound = lostAndFound,
    placement = placement,
    generalAnnouncements = generalAnnouncements
)

fun NotificationPreferencesEntity.toDomain() = NotificationPreferences(
    userId = userId,
    assignments = assignments,
    exams = exams,
    events = events,
    clubs = clubs,
    community = community,
    marketplace = marketplace,
    lostAndFound = lostAndFound,
    placement = placement,
    generalAnnouncements = generalAnnouncements
)

fun LinkedAccounts.toEntity() = LinkedAccountsEntity(
    userId = userId,
    githubUrl = githubUrl,
    linkedinUrl = linkedinUrl,
    portfolioUrl = portfolioUrl,
    leetcodeUrl = leetcodeUrl,
    codeforcesUrl = codeforcesUrl,
    codechefUrl = codechefUrl,
    hackerrankUrl = hackerrankUrl
)

fun LinkedAccountsEntity.toDomain() = LinkedAccounts(
    userId = userId,
    githubUrl = githubUrl,
    linkedinUrl = linkedinUrl,
    portfolioUrl = portfolioUrl,
    leetcodeUrl = leetcodeUrl,
    codeforcesUrl = codeforcesUrl,
    codechefUrl = codechefUrl,
    hackerrankUrl = hackerrankUrl
)
