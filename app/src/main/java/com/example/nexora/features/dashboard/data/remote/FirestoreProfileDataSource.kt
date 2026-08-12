package com.example.nexora.features.dashboard.data.remote

import com.example.nexora.features.dashboard.domain.model.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreProfileDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private fun userRef(userId: String) = firestore.collection("users").document(userId)

    // --- Skills ---
    suspend fun getSkills(userId: String): List<Skill> {
        val snap = userRef(userId).collection("skills").get().await()
        return snap.documents.mapNotNull { doc ->
            val id = doc.id
            val name = doc.getString("name") ?: return@mapNotNull null
            val catStr = doc.getString("category") ?: "OTHER"
            val profStr = doc.getString("proficiency") ?: "BEGINNER"
            
            val category = try { SkillCategory.valueOf(catStr) } catch (e: Exception) { SkillCategory.OTHER }
            val proficiency = try { SkillProficiency.valueOf(profStr) } catch (e: Exception) { SkillProficiency.BEGINNER }
            
            Skill(id = id, userId = userId, name = name, category = category, proficiency = proficiency)
        }
    }

    suspend fun saveSkill(skill: Skill) {
        val skillId = if (skill.id.isBlank()) userRef(skill.userId).collection("skills").document().id else skill.id
        val data = mapOf(
            "name" to skill.name,
            "category" to skill.category.name,
            "proficiency" to skill.proficiency.name,
            "userId" to skill.userId
        )
        userRef(skill.userId).collection("skills").document(skillId).set(data, SetOptions.merge()).await()
    }

    suspend fun deleteSkill(userId: String, skillId: String) {
        userRef(userId).collection("skills").document(skillId).delete().await()
    }

    // --- Achievements ---
    suspend fun getAchievements(userId: String): List<Achievement> {
        val snap = userRef(userId).collection("achievements").get().await()
        return snap.documents.mapNotNull { doc ->
            val id = doc.id
            val title = doc.getString("title") ?: return@mapNotNull null
            val catStr = doc.getString("category") ?: "OTHER"
            val category = try { AchievementCategory.valueOf(catStr) } catch (e: Exception) { AchievementCategory.OTHER }
            
            Achievement(
                id = id,
                userId = userId,
                title = title,
                category = category,
                description = doc.getString("description") ?: "",
                date = doc.getString("date") ?: "",
                certificateImageUrl = doc.getString("certificateImageUrl") ?: "",
                certificatePdfUrl = doc.getString("certificatePdfUrl") ?: "",
                issuedBy = doc.getString("issuedBy") ?: ""
            )
        }
    }

    suspend fun saveAchievement(achievement: Achievement) {
        val achId = if (achievement.id.isBlank()) userRef(achievement.userId).collection("achievements").document().id else achievement.id
        val data = mapOf(
            "title" to achievement.title,
            "category" to achievement.category.name,
            "description" to achievement.description,
            "date" to achievement.date,
            "certificateImageUrl" to achievement.certificateImageUrl,
            "certificatePdfUrl" to achievement.certificatePdfUrl,
            "issuedBy" to achievement.issuedBy,
            "userId" to achievement.userId
        )
        userRef(achievement.userId).collection("achievements").document(achId).set(data, SetOptions.merge()).await()
    }

    suspend fun deleteAchievement(userId: String, achievementId: String) {
        userRef(userId).collection("achievements").document(achievementId).delete().await()
    }

    // --- Role Requests ---
    suspend fun createRoleRequest(request: RoleRequest): RoleRequest {
        val reqId = if (request.id.isBlank()) firestore.collection("roleRequests").document().id else request.id
        val data = mapOf(
            "userId" to request.userId,
            "userName" to request.userName,
            "requestedRole" to request.requestedRole,
            "organization" to request.organization,
            "reason" to request.reason,
            "supportingDocumentUrl" to request.supportingDocumentUrl,
            "status" to request.status.name,
            "createdAt" to request.createdAt
        )
        firestore.collection("roleRequests").document(reqId).set(data, SetOptions.merge()).await()
        return request.copy(id = reqId)
    }

    fun observeRoleRequestsForUser(userId: String, onUpdate: (List<RoleRequest>) -> Unit): com.google.firebase.firestore.ListenerRegistration {
        return firestore.collection("roleRequests").whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val list = snapshot.documents.mapNotNull { doc ->
                    val statusStr = doc.getString("status") ?: "PENDING"
                    val status = try { RoleRequestStatus.valueOf(statusStr) } catch (e: Exception) { RoleRequestStatus.PENDING }
                    RoleRequest(
                        id = doc.id,
                        userId = doc.getString("userId") ?: userId,
                        userName = doc.getString("userName") ?: "",
                        requestedRole = doc.getString("requestedRole") ?: "",
                        organization = doc.getString("organization") ?: "",
                        reason = doc.getString("reason") ?: "",
                        supportingDocumentUrl = doc.getString("supportingDocumentUrl") ?: "",
                        status = status,
                        createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                        reviewedAt = doc.getLong("reviewedAt"),
                        reviewedBy = doc.getString("reviewedBy")
                    )
                }
                onUpdate(list)
            }
    }

    fun observeAllRoleRequests(onUpdate: (List<RoleRequest>) -> Unit): com.google.firebase.firestore.ListenerRegistration {
        return firestore.collection("roleRequests")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val list = snapshot.documents.mapNotNull { doc ->
                    val statusStr = doc.getString("status") ?: "PENDING"
                    val status = try { RoleRequestStatus.valueOf(statusStr) } catch (e: Exception) { RoleRequestStatus.PENDING }
                    RoleRequest(
                        id = doc.id,
                        userId = doc.getString("userId") ?: "",
                        userName = doc.getString("userName") ?: "",
                        requestedRole = doc.getString("requestedRole") ?: "",
                        organization = doc.getString("organization") ?: "",
                        reason = doc.getString("reason") ?: "",
                        supportingDocumentUrl = doc.getString("supportingDocumentUrl") ?: "",
                        status = status,
                        createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                        reviewedAt = doc.getLong("reviewedAt"),
                        reviewedBy = doc.getString("reviewedBy")
                    )
                }
                onUpdate(list)
            }
    }

    suspend fun getRoleRequestsForUser(userId: String): List<RoleRequest> {
        val snap = firestore.collection("roleRequests").whereEqualTo("userId", userId).get().await()
        return snap.documents.mapNotNull { doc ->
            val statusStr = doc.getString("status") ?: "PENDING"
            val status = try { RoleRequestStatus.valueOf(statusStr) } catch (e: Exception) { RoleRequestStatus.PENDING }
            RoleRequest(
                id = doc.id,
                userId = doc.getString("userId") ?: userId,
                userName = doc.getString("userName") ?: "",
                requestedRole = doc.getString("requestedRole") ?: "",
                organization = doc.getString("organization") ?: "",
                reason = doc.getString("reason") ?: "",
                supportingDocumentUrl = doc.getString("supportingDocumentUrl") ?: "",
                status = status,
                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
            )
        }
    }

    suspend fun getRoleRequestById(requestId: String): RoleRequest? {
        val doc = firestore.collection("roleRequests").document(requestId).get().await()
        if (!doc.exists()) return null
        val statusStr = doc.getString("status") ?: "PENDING"
        val status = try { RoleRequestStatus.valueOf(statusStr) } catch (e: Exception) { RoleRequestStatus.PENDING }
        return RoleRequest(
            id = doc.id,
            userId = doc.getString("userId") ?: "",
            userName = doc.getString("userName") ?: "",
            requestedRole = doc.getString("requestedRole") ?: "",
            organization = doc.getString("organization") ?: "",
            reason = doc.getString("reason") ?: "",
            supportingDocumentUrl = doc.getString("supportingDocumentUrl") ?: "",
            status = status,
            createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
        )
    }
    suspend fun getAllRoleRequests(): List<RoleRequest> {
        val snap = firestore.collection("roleRequests").get().await()
        return snap.documents.mapNotNull { doc ->
            val statusStr = doc.getString("status") ?: "PENDING"
            val status = try { RoleRequestStatus.valueOf(statusStr) } catch (e: Exception) { RoleRequestStatus.PENDING }
            RoleRequest(
                id = doc.id,
                userId = doc.getString("userId") ?: "",
                userName = doc.getString("userName") ?: "",
                requestedRole = doc.getString("requestedRole") ?: "",
                organization = doc.getString("organization") ?: "",
                reason = doc.getString("reason") ?: "",
                supportingDocumentUrl = doc.getString("supportingDocumentUrl") ?: "",
                status = status,
                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
            )
        }
    }

    suspend fun updateRoleRequestStatus(requestId: String, status: RoleRequestStatus, reviewerUid: String = "developer") {
        val ref = firestore.collection("roleRequests").document(requestId)
        val snap = ref.get().await()
        if (!snap.exists()) throw IllegalArgumentException("Role request not found.")

        val currentStatusStr = snap.getString("status") ?: "PENDING"
        if (!currentStatusStr.equals("PENDING", ignoreCase = true)) {
            throw IllegalStateException("Role request is no longer pending (current status: $currentStatusStr).")
        }

        val updateData = mapOf(
            "status" to status.name,
            "reviewedAt" to System.currentTimeMillis(),
            "reviewedBy" to reviewerUid
        )
        ref.update(updateData).await()
        
        val userId = snap.getString("userId") ?: return
        val role = snap.getString("requestedRole") ?: return
        val userSnap = userRef(userId).get().await()
        if (userSnap.exists()) {
            val pending = (userSnap.get("pendingRoleRequests") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            val updatedPending = pending.filter { !it.equals(role, ignoreCase = true) }
            val roles = (userSnap.get("roles") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            
            val updatedRoles = if (status == RoleRequestStatus.APPROVED && !roles.any { it.equals(role, ignoreCase = true) }) {
                roles + role
            } else {
                roles
            }
            
            userRef(userId).update(
                mapOf(
                    "roles" to updatedRoles,
                    "pendingRoleRequests" to updatedPending
                )
            ).await()
        }
    }

    // --- Privacy Settings ---
    suspend fun getPrivacySettings(userId: String): PrivacySettings {
        val snap = userRef(userId).collection("settings").document("privacy").get().await()
        if (!snap.exists()) return PrivacySettings(userId = userId)
        return PrivacySettings(
            userId = userId,
            isPublicProfile = snap.getBoolean("isPublicProfile") ?: true,
            showSkills = snap.getBoolean("showSkills") ?: true,
            showAchievements = snap.getBoolean("showAchievements") ?: true,
            showPhoneNumber = snap.getBoolean("showPhoneNumber") ?: false,
            showEmail = snap.getBoolean("showEmail") ?: true,
            showCommunityProfile = snap.getBoolean("showCommunityProfile") ?: true,
            showLinkedAccounts = snap.getBoolean("showLinkedAccounts") ?: true
        )
    }

    suspend fun savePrivacySettings(settings: PrivacySettings) {
        val data = mapOf(
            "isPublicProfile" to settings.isPublicProfile,
            "showSkills" to settings.showSkills,
            "showAchievements" to settings.showAchievements,
            "showPhoneNumber" to settings.showPhoneNumber,
            "showEmail" to settings.showEmail,
            "showCommunityProfile" to settings.showCommunityProfile,
            "showLinkedAccounts" to settings.showLinkedAccounts
        )
        userRef(settings.userId).collection("settings").document("privacy").set(data, SetOptions.merge()).await()
        // Also update main user document so directory listing knows the public status without querying subcollections
        userRef(settings.userId).update("isPublicProfile", settings.isPublicProfile).await()
    }

    // --- Notification Preferences ---
    suspend fun getNotificationPreferences(userId: String): NotificationPreferences {
        val snap = userRef(userId).collection("settings").document("notifications").get().await()
        if (!snap.exists()) return NotificationPreferences(userId = userId)
        return NotificationPreferences(
            userId = userId,
            assignments = snap.getBoolean("assignments") ?: true,
            exams = snap.getBoolean("exams") ?: true,
            events = snap.getBoolean("events") ?: true,
            clubs = snap.getBoolean("clubs") ?: true,
            community = snap.getBoolean("community") ?: true,
            marketplace = snap.getBoolean("marketplace") ?: true,
            lostAndFound = snap.getBoolean("lostAndFound") ?: true,
            placement = snap.getBoolean("placement") ?: true,
            generalAnnouncements = snap.getBoolean("generalAnnouncements") ?: true
        )
    }

    suspend fun saveNotificationPreferences(prefs: NotificationPreferences) {
        val data = mapOf(
            "assignments" to prefs.assignments,
            "exams" to prefs.exams,
            "events" to prefs.events,
            "clubs" to prefs.clubs,
            "community" to prefs.community,
            "marketplace" to prefs.marketplace,
            "lostAndFound" to prefs.lostAndFound,
            "placement" to prefs.placement,
            "generalAnnouncements" to prefs.generalAnnouncements
        )
        userRef(prefs.userId).collection("settings").document("notifications").set(data, SetOptions.merge()).await()
    }

    // --- Linked Accounts ---
    suspend fun getLinkedAccounts(userId: String): LinkedAccounts {
        val snap = userRef(userId).collection("linkedAccounts").document("accounts").get().await()
        if (!snap.exists()) return LinkedAccounts(userId = userId)
        return LinkedAccounts(
            userId = userId,
            githubUrl = snap.getString("githubUrl") ?: "",
            linkedinUrl = snap.getString("linkedinUrl") ?: "",
            portfolioUrl = snap.getString("portfolioUrl") ?: "",
            leetcodeUrl = snap.getString("leetcodeUrl") ?: "",
            codeforcesUrl = snap.getString("codeforcesUrl") ?: "",
            codechefUrl = snap.getString("codechefUrl") ?: "",
            hackerrankUrl = snap.getString("hackerrankUrl") ?: ""
        )
    }

    suspend fun saveLinkedAccounts(accounts: LinkedAccounts) {
        val data = mapOf(
            "githubUrl" to accounts.githubUrl,
            "linkedinUrl" to accounts.linkedinUrl,
            "portfolioUrl" to accounts.portfolioUrl,
            "leetcodeUrl" to accounts.leetcodeUrl,
            "codeforcesUrl" to accounts.codeforcesUrl,
            "codechefUrl" to accounts.codechefUrl,
            "hackerrankUrl" to accounts.hackerrankUrl
        )
        userRef(accounts.userId).collection("linkedAccounts").document("accounts").set(data, SetOptions.merge()).await()
    }

    // --- CR Announcements ---
    suspend fun createCRAnnouncement(announcement: com.example.nexora.features.dashboard.domain.model.CRAnnouncement): Result<com.example.nexora.features.dashboard.domain.model.CRAnnouncement> = try {
        val docRef = firestore.collection("crAnnouncements").document()
        val reqId = docRef.id
        val data = mapOf(
            "id" to reqId,
            "title" to announcement.title,
            "content" to announcement.content,
            "targetClass" to announcement.targetClass,
            "postedByName" to announcement.postedByName,
            "postedByUid" to announcement.postedByUid,
            "isUrgent" to announcement.isUrgent,
            "createdAt" to announcement.createdAt
        )
        docRef.set(data, SetOptions.merge()).await()
        Result.success(announcement.copy(id = reqId))
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun observeCRAnnouncements(): kotlinx.coroutines.flow.Flow<List<com.example.nexora.features.dashboard.domain.model.CRAnnouncement>> = kotlinx.coroutines.flow.callbackFlow {
        val listener = firestore.collection("crAnnouncements")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val items = snapshot.documents.mapNotNull { doc ->
                        com.example.nexora.features.dashboard.domain.model.CRAnnouncement(
                            id = doc.id,
                            title = doc.getString("title") ?: "",
                            content = doc.getString("content") ?: "",
                            targetClass = doc.getString("targetClass") ?: "All Students",
                            postedByName = doc.getString("postedByName") ?: "Class Representative",
                            postedByUid = doc.getString("postedByUid") ?: "",
                            isUrgent = doc.getBoolean("isUrgent") ?: false,
                            createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                        )
                    }.sortedByDescending { it.createdAt }
                    trySend(items)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun deleteCRAnnouncement(announcementId: String): Result<Unit> = try {
        firestore.collection("crAnnouncements").document(announcementId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
