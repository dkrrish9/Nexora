package com.example.nexora.features.clubs.data.repository

import com.example.nexora.features.clubs.data.local.dao.ClubsDao
import com.example.nexora.features.clubs.data.mapper.*
import com.example.nexora.features.clubs.data.remote.dto.*
import com.example.nexora.features.clubs.domain.model.*
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import com.example.nexora.features.notifications.domain.repository.NotificationsRepository
import com.example.nexora.features.notifications.domain.model.Notification
import com.example.nexora.features.notifications.domain.model.NotificationType
import com.example.nexora.features.notifications.domain.model.TargetType

@Singleton
class ClubsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val clubsDao: ClubsDao,
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth,
    private val notificationsRepository: NotificationsRepository,
    private val pendingSyncDao: PendingSyncDao
) : ClubsRepository {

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

    private suspend fun queueMapAction(actionType: String, map: Map<String, String>) {
        val type = com.squareup.moshi.Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
        val serialized = moshi.adapter<Map<String, String>>(type).toJson(map)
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
            Log.e("ClubsRepository", "Failed to trigger WorkManager", e)
        }
    }

    override fun observeOrganizations(): Flow<List<Organization>> =
        clubsDao.observeOrganizations().map { list -> list.map { it.toDomain() } }

    override fun observeChildOrganizations(parentId: String): Flow<List<ChildOrganization>> =
        clubsDao.observeChildOrganizations(parentId).map { list -> list.map { it.toDomain() } }

    override suspend fun getOrganizationById(orgId: String): Result<Organization> = withContext(Dispatchers.IO) {
        val entity = clubsDao.getOrganizationById(orgId)
        if (entity != null) Result.success(entity.toDomain())
        else Result.failure(Exception("Organization not found locally"))
    }

    override suspend fun getChildOrganizationById(childId: String): Result<ChildOrganization> = withContext(Dispatchers.IO) {
        val entity = clubsDao.getChildOrganizationById(childId)
        if (entity != null) Result.success(entity.toDomain())
        else Result.failure(Exception("Child organization not found locally"))
    }

    override fun observeOrgAnnouncements(orgId: String): Flow<List<OrgAnnouncement>> =
        clubsDao.observeOrgAnnouncements(orgId).map { it.map { entity -> entity.toDomain() } }

    override fun observeAllOrgAnnouncements(): Flow<List<OrgAnnouncement>> =
        clubsDao.observeAllOrgAnnouncements().map { it.map { entity -> entity.toDomain() } }

    override fun observeOrgDiscussions(orgId: String): Flow<List<OrgDiscussion>> =
        clubsDao.observeOrgDiscussions(orgId).map { it.map { entity -> entity.toDomain() } }

    override fun observeOrgGallery(orgId: String): Flow<List<OrgGalleryMedia>> =
        clubsDao.observeOrgGallery(orgId).map { it.map { entity -> entity.toDomain() } }

    override fun observeOrgResources(orgId: String): Flow<List<OrgResource>> =
        clubsDao.observeOrgResources(orgId).map { it.map { entity -> entity.toDomain() } }

    override fun observeOrgProjects(orgId: String): Flow<List<OrgProject>> =
        clubsDao.observeOrgProjects(orgId).map { it.map { entity -> entity.toDomain() } }

    override fun observeOrgWallOfFame(orgId: String): Flow<List<OrgWallOfFame>> =
        clubsDao.observeOrgWallOfFame(orgId).map { it.map { entity -> entity.toDomain() } }

    override suspend fun syncOrganizations(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val snapshot = firestore.collection("organizations").get().await()
            if (snapshot.isEmpty) {
                seedInitialData()
                return@withContext Result.success(Unit) // Seeding takes care of insert
            }
            val dtos = snapshot.documents.mapNotNull { it.toObject(OrganizationDto::class.java) }
            clubsDao.insertOrganizations(dtos.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncChildOrganizations(parentId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val collectionPath = if (parentId == "axios") "organizations/axios/wings" else "organizations/cultural/clubs"
            val snapshot = firestore.collection(collectionPath).get().await()
            val dtos = snapshot.documents.mapNotNull { it.toObject(ChildOrganizationDto::class.java) }
            clubsDao.insertChildOrganizations(dtos.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun seedInitialData() {
        val orgs = listOf(
            OrganizationDto(
                organizationId = "axios",
                name = "Axios",
                description = "Official Technical Society of IIIT Lucknow.",
                bannerUrl = "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=800",
                logoUrl = "",
                category = OrganizationCategory.TECHNICAL.name,
                hasChildren = true,
                childrenIds = listOf("cp", "appdev", "webdev", "foss", "infosec", "ml", "web3", "design"),
                recruitmentOpen = true,
                memberCount = 120
            ),
            OrganizationDto(
                organizationId = "cultural",
                name = "Cultural Clubs",
                description = "Creative & Performing Arts Hub.",
                bannerUrl = "https://images.unsplash.com/photo-1516450360452-9312f5e86fc7?w=800",
                logoUrl = "",
                category = OrganizationCategory.CULTURAL.name,
                hasChildren = true,
                childrenIds = listOf("goonj", "zephyr", "crotonia", "estrella", "utkrisht", "afterdark"),
                recruitmentOpen = true,
                memberCount = 150
            ),
            OrganizationDto(
                organizationId = "ecell",
                name = "E-Cell",
                description = "Entrepreneurship Cell of IIITL.",
                bannerUrl = "https://images.unsplash.com/photo-1556761175-5973dc0f32f7?w=800",
                logoUrl = "",
                category = OrganizationCategory.ENTREPRENEURSHIP.name,
                hasChildren = false,
                childrenIds = emptyList(),
                recruitmentOpen = true,
                memberCount = 80
            ),
            OrganizationDto(
                organizationId = "placement",
                name = "Placement Cell",
                description = "Training & Placement Cell.",
                bannerUrl = "https://images.unsplash.com/photo-1521737604893-d14cc237f11d?w=800",
                logoUrl = "",
                category = OrganizationCategory.PLACEMENT.name,
                hasChildren = false,
                childrenIds = emptyList(),
                recruitmentOpen = false,
                memberCount = 20
            )
        )

        orgs.forEach { firestore.collection("organizations").document(it.organizationId).set(it).await() }
        clubsDao.insertOrganizations(orgs.map { it.toEntity() })

        // Axios Wings
        val axiosWings = listOf(
            ChildOrganizationDto("cp", "axios", "Competitive Programming", "Master algorithms", "https://images.unsplash.com/photo-1542831371-29b0f74f9713?w=800", "", "Algorithms"),
            ChildOrganizationDto("appdev", "axios", "App Development", "Android & iOS Apps", "https://images.unsplash.com/photo-1551650975-87deedd944c3?w=800", "", "Mobile"),
            ChildOrganizationDto("webdev", "axios", "Web Development", "Frontend & Backend", "https://images.unsplash.com/photo-1498050108023-c5249f4df085?w=800", "", "Web"),
            ChildOrganizationDto("foss", "axios", "FOSS", "Open Source Software", "https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=800", "", "Open Source"),
            ChildOrganizationDto("infosec", "axios", "InfoSec", "Cyber Security", "https://images.unsplash.com/photo-1510511459019-5d219d690e98?w=800", "", "Security"),
            ChildOrganizationDto("ml", "axios", "Machine Learning", "AI & ML", "https://images.unsplash.com/photo-1620712943543-bcc4688e7485?w=800", "", "AI"),
            ChildOrganizationDto("web3", "axios", "Web3", "Blockchain & Crypto", "https://images.unsplash.com/photo-1642104704074-907c0698cbd9?w=800", "", "Blockchain"),
            ChildOrganizationDto("design", "axios", "Design", "UI/UX & Graphics", "https://images.unsplash.com/photo-1561070791-2526d30994b5?w=800", "", "Design")
        )
        axiosWings.forEach { firestore.collection("organizations/axios/wings").document(it.childId).set(it).await() }
        clubsDao.insertChildOrganizations(axiosWings.map { it.toEntity() })

        // Cultural Societies
        val culturalSocieties = listOf(
            ChildOrganizationDto("goonj", "cultural", "Goonj", "Dramatics Society", "https://images.unsplash.com/photo-1460723237483-7a6dc9d0b212?w=800", "", "Dramatics"),
            ChildOrganizationDto("zephyr", "cultural", "Zephyr", "Dance Society", "https://images.unsplash.com/photo-1516450360452-9312f5e86fc7?w=800", "", "Dance"),
            ChildOrganizationDto("crotonia", "cultural", "Crotonia", "Literary Society", "https://images.unsplash.com/photo-1457369804613-52c61a468e7d?w=800", "", "Literary"),
            ChildOrganizationDto("estrella", "cultural", "Estrella", "Music Society", "https://images.unsplash.com/photo-1511192336575-5a79af67a629?w=800", "", "Music"),
            ChildOrganizationDto("utkrisht", "cultural", "Utkrisht", "Fine Arts Society", "https://images.unsplash.com/photo-1460661419201-fd4cecdf8a8b?w=800", "", "Arts"),
            ChildOrganizationDto("afterdark", "cultural", "AfterDark", "Photography Society", "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=800", "", "Photography")
        )
        culturalSocieties.forEach { firestore.collection("organizations/cultural/clubs").document(it.childId).set(it).await() }
        clubsDao.insertChildOrganizations(culturalSocieties.map { it.toEntity() })
    }

    // ---- Role Management & Recruitment ----
    
    override fun observeOrgMembers(orgId: String, childOrgId: String?): Flow<List<OrgMember>> {
        return clubsDao.observeOrgMembers(orgId, childOrgId).map { entities -> 
            entities.map { it.toDomain() }
        }
    }

    override fun observeOrgApplications(orgId: String, childOrgId: String?): Flow<List<OrgApplication>> {
        return clubsDao.observeOrgApplications(orgId, childOrgId).map { entities -> 
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getRecruitmentCycle(orgId: String, parentOrgId: String?): Result<RecruitmentCycle?> = withContext(Dispatchers.IO) {
        try {
            val targetDoc = if (parentOrgId != null) {
                val collectionPath = if (parentOrgId == "axios") "organizations/axios/wings" else "organizations/cultural/clubs"
                firestore.collection(collectionPath).document(orgId)
            } else {
                firestore.collection("organizations").document(orgId)
            }
            val orgDoc = targetDoc.get().await()
            val cycleId = orgDoc.getString("currentRecruitmentCycleId")
            if (cycleId.isNullOrBlank()) return@withContext Result.success(null)
            
            val snapshot = firestore.collection("organizations").document(orgId)
                .collection("recruitmentCycles")
                .document(cycleId)
                .get()
                .await()
            
            val dto = snapshot.toObject(RecruitmentCycleDto::class.java)
            if (dto != null) {
                // We don't cache this locally for now since we only need it on the fly
                Result.success(dto.toEntity().toDomain())
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateRecruitmentCycle(cycle: RecruitmentCycle, parentOrgId: String?): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dto = RecruitmentCycleDto(
                cycleId = cycle.cycleId,
                orgId = cycle.orgId,
                status = cycle.status.name,
                targetRole = cycle.targetRole.name,
                requiredCurrentRole = cycle.requiredCurrentRole?.name,
                description = cycle.description,
                deadline = cycle.deadline,
                customQuestions = cycle.customQuestions,
                updatedBy = cycle.updatedBy,
                updatedAt = cycle.updatedAt
            )
            
            firestore.collection("organizations").document(cycle.orgId)
                .collection("recruitmentCycles")
                .document(cycle.cycleId)
                .set(dto)
                .await()
            
            // Update the current cycle ID in the org document
            val targetDoc = if (parentOrgId != null) {
                val collectionPath = if (parentOrgId == "axios") "organizations/axios/wings" else "organizations/cultural/clubs"
                firestore.collection(collectionPath).document(cycle.orgId)
            } else {
                firestore.collection("organizations").document(cycle.orgId)
            }
            targetDoc.set(mapOf("currentRecruitmentCycleId" to cycle.cycleId), com.google.firebase.firestore.SetOptions.merge()).await()
            if (parentOrgId != null) {
                syncChildOrganizations(parentOrgId)
            } else {
                syncOrganizations()
            }
                
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncOrgMembers(orgId: String): Result<Unit> {
        return try {
            val snapshot = firestore.collection("organizations").document(orgId)
                .collection("members")
                .get()
                .await()
            val dtos = snapshot.documents.mapNotNull { it.toObject(OrgMemberDto::class.java) }
            clubsDao.insertOrgMembers(dtos.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncOrgApplications(orgId: String): Result<Unit> {
        return try {
            val snapshot = firestore.collection("organizations").document(orgId)
                .collection("applications")
                .get()
                .await()
            val dtos = snapshot.documents.mapNotNull { it.toObject(OrgApplicationDto::class.java) }
            clubsDao.insertOrgApplications(dtos.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun applyToOrganization(application: OrgApplication): Result<Unit> {
        return try {
            val dto = OrgApplicationDto(
                applicationId = application.applicationId,
                cycleId = application.cycleId,
                userId = application.userId,
                applicantName = application.applicantName,
                organizationId = application.organizationId,
                childOrganizationId = application.childOrganizationId,
                targetRole = application.targetRole.name,
                answers = application.answers,
                status = application.status.name,
                appliedAt = application.appliedAt,
                reviewedBy = application.reviewedBy,
                reviewedAt = application.reviewedAt,
                rejectionReason = application.rejectionReason,
                resumeUrl = application.resumeUrl,
                githubUrl = application.githubUrl,
                portfolioUrl = application.portfolioUrl
            )
            clubsDao.insertOrgApplications(listOf(dto.toEntity()))
            queueAction("JOIN_CLUB", application)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateApplicationStatus(
        applicationId: String,
        orgId: String,
        status: ApplicationStatus,
        reviewerId: String,
        rejectionReason: String
    ): Result<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>(
                "status" to status.name,
                "reviewedBy" to reviewerId,
                "reviewedAt" to System.currentTimeMillis()
            )
            if (rejectionReason.isNotEmpty()) {
                updates["rejectionReason"] = rejectionReason
            }
            firestore.collection("organizations").document(orgId)
                .collection("applications")
                .document(applicationId)
                .set(mapOf("status" to status.name), com.google.firebase.firestore.SetOptions.merge())
                .await()
            syncOrgApplications(orgId)
            
            // Fetch application to notify the user
            val appDoc = firestore.collection("organizations").document(orgId)
                .collection("applications").document(applicationId).get().await()
            val userId = appDoc.getString("userId")
            val role = appDoc.getString("targetRole")
            if (userId != null) {
                notificationsRepository.sendNotification(
                    Notification(
                        id = "app_status_${applicationId}",
                        recipientId = userId,
                        title = "Clubs & Orgs",
                        message = "Your application status for $role has been updated to ${status.name}.",
                        category = com.example.nexora.features.notifications.domain.model.NotificationCategory.CLUB,
                        deliveryType = com.example.nexora.features.notifications.domain.model.DeliveryType.IN_APP,
                        targetId = applicationId,
                        targetType = TargetType.TEAM,
                        actionRoute = "clubs/application/$applicationId",
                        sender = com.example.nexora.features.notifications.domain.model.NotificationSender(id = "system", name = "Clubs & Orgs"),
                        // Legacy fields
                        senderIds = listOf("system"),
                        senderNames = listOf("Clubs & Orgs"),
                        type = NotificationType.SYSTEM
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateRecruitmentStatus(orgId: String, childOrgId: String?, status: RecruitmentStatus): Result<Unit> {
        return try {
            val targetDoc = if (!childOrgId.isNullOrBlank() && childOrgId != "none") {
                val collectionPath = if (orgId == "axios") "organizations/axios/wings" else "organizations/cultural/clubs"
                firestore.collection(collectionPath).document(childOrgId)
            } else {
                firestore.collection("organizations").document(orgId)
            }
            targetDoc.set(mapOf("recruitmentStatus" to status.name), com.google.firebase.firestore.SetOptions.merge()).await()
            if (!childOrgId.isNullOrBlank() && childOrgId != "none") {
                syncChildOrganizations(orgId)
            } else {
                syncOrganizations()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun assignRole(member: OrgMember): Result<Unit> {
        return try {
            val dto = OrgMemberDto(
                memberId = member.memberId,
                userId = member.userId,
                organizationId = member.organizationId,
                childOrganizationId = member.childOrganizationId,
                role = member.role.name,
                status = member.status.name,
                joinedAt = member.joinedAt,
                approvedBy = member.approvedBy,
                approvedAt = member.approvedAt
            )
            firestore.collection("organizations").document(member.organizationId)
                .collection("members")
                .document(member.memberId)
                .set(dto)
                .await()
            
            clubsDao.insertOrgMembers(listOf(dto.toEntity()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeMember(memberId: String, orgId: String): Result<Unit> {
        return try {
            clubsDao.updateMemberStatus(memberId, orgId, MemberStatus.REMOVED.name)
            queueMapAction("LEAVE_CLUB", mapOf("organizationId" to orgId, "memberId" to memberId))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ---- Phase 8C: Community Sync & Create Methods ----

    private fun getFeatureCollection(orgId: String, feature: String) =
        firestore.collection("organizations").document(orgId).collection(feature)

    override suspend fun syncOrgAnnouncements(orgId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val snapshot = getFeatureCollection(orgId, "announcements").get().await()
            val dtos = snapshot.documents.mapNotNull { it.toObject(OrgAnnouncementDto::class.java) }
            clubsDao.insertOrgAnnouncements(dtos.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncOrgDiscussions(orgId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val snapshot = getFeatureCollection(orgId, "discussions").get().await()
            val dtos = snapshot.documents.mapNotNull { it.toObject(OrgDiscussionDto::class.java) }
            clubsDao.insertOrgDiscussions(dtos.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncOrgGallery(orgId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val snapshot = getFeatureCollection(orgId, "gallery").get().await()
            val dtos = snapshot.documents.mapNotNull { it.toObject(OrgGalleryMediaDto::class.java) }
            clubsDao.insertOrgGallery(dtos.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncOrgProjects(orgId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val snapshot = getFeatureCollection(orgId, "projects").get().await()
            val dtos = snapshot.documents.mapNotNull { it.toObject(OrgProjectDto::class.java) }
            clubsDao.insertOrgProjects(dtos.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncOrgResources(orgId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val snapshot = getFeatureCollection(orgId, "resources").get().await()
            val dtos = snapshot.documents.mapNotNull { it.toObject(OrgResourceDto::class.java) }
            clubsDao.insertOrgResources(dtos.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncOrgWallOfFame(orgId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val snapshot = getFeatureCollection(orgId, "wallOfFame").get().await()
            val dtos = snapshot.documents.mapNotNull { it.toObject(OrgWallOfFameDto::class.java) }
            clubsDao.insertOrgWallOfFame(dtos.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createAnnouncement(announcement: OrgAnnouncement): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dto = OrgAnnouncementDto(
                id = announcement.id,
                orgId = announcement.orgId,
                title = announcement.title,
                content = announcement.content,
                authorName = announcement.authorName,
                timestamp = announcement.timestamp,
                isPinned = announcement.isPinned
            )
            getFeatureCollection(announcement.orgId, "announcements").document(dto.id).set(dto).await()
            clubsDao.insertOrgAnnouncements(listOf(dto.toEntity()))
            
            // Fan-out in-app notifications to all club members asynchronously
            val currentUserId = firebaseAuth.currentUser?.uid
            kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
                try {
                    val snapshot = firestore.collection("organizations").document(dto.orgId)
                        .collection("members")
                        .get()
                        .await()
                    
                    val memberDtos = snapshot.documents.mapNotNull { it.toObject(OrgMemberDto::class.java) }
                    
                    memberDtos.forEach { member ->
                        if (member.userId != currentUserId) {
                            notificationsRepository.sendNotification(
                                Notification(
                                    id = "announcement_${dto.id}_${member.userId}",
                                    recipientId = member.userId,
                                    title = "New Announcement",
                                    message = "${dto.authorName} posted: '${dto.title}'",
                                    category = com.example.nexora.features.notifications.domain.model.NotificationCategory.CLUB,
                                    deliveryType = com.example.nexora.features.notifications.domain.model.DeliveryType.BOTH,
                                    targetId = dto.orgId,
                                    targetType = TargetType.CLUB,
                                    actionRoute = "clubs/announcement/${dto.id}",
                                    sender = com.example.nexora.features.notifications.domain.model.NotificationSender(id = currentUserId ?: "system", name = dto.authorName),
                                    type = NotificationType.CLUB_ANNOUNCEMENT
                                )
                            )
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("ClubsRepo", "Failed to fan-out announcement notifications", e)
                }
            }

            // Also keep the success confirmation for the author
            if (currentUserId != null) {
                notificationsRepository.sendNotification(
                    Notification(
                        id = "announcement_confirm_${dto.id}",
                        recipientId = currentUserId,
                        title = "Clubs & Orgs",
                        message = "Your announcement '${dto.title}' was published successfully.",
                        category = com.example.nexora.features.notifications.domain.model.NotificationCategory.CLUB,
                        deliveryType = com.example.nexora.features.notifications.domain.model.DeliveryType.IN_APP,
                        targetId = dto.id,
                        targetType = TargetType.SYSTEM,
                        actionRoute = "clubs/announcement/${dto.id}",
                        sender = com.example.nexora.features.notifications.domain.model.NotificationSender(id = "system", name = "Clubs & Orgs"),
                        type = NotificationType.SYSTEM
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createDiscussion(discussion: OrgDiscussion): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dto = OrgDiscussionDto(
                id = discussion.id,
                orgId = discussion.orgId,
                authorId = discussion.authorId,
                authorName = discussion.authorName,
                title = discussion.title,
                content = discussion.content,
                timestamp = discussion.timestamp,
                upvotes = discussion.upvotes,
                isPinned = discussion.isPinned
            )
            getFeatureCollection(discussion.orgId, "discussions").document(dto.id).set(dto).await()
            clubsDao.insertOrgDiscussions(listOf(dto.toEntity()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addGalleryMedia(media: OrgGalleryMedia): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dto = OrgGalleryMediaDto(
                id = media.id,
                orgId = media.orgId,
                albumName = media.albumName,
                url = media.url,
                isVideo = media.isVideo,
                timestamp = media.timestamp
            )
            getFeatureCollection(media.orgId, "gallery").document(dto.id).set(dto).await()
            clubsDao.insertOrgGallery(listOf(dto.toEntity()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addResource(resource: OrgResource): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dto = OrgResourceDto(
                id = resource.id,
                orgId = resource.orgId,
                title = resource.title,
                description = resource.description,
                subject = resource.subject,
                type = resource.type,
                url = resource.url,
                addedBy = resource.addedBy,
                timestamp = resource.timestamp
            )
            getFeatureCollection(resource.orgId, "resources").document(dto.id).set(dto).await()
            clubsDao.insertOrgResources(listOf(dto.toEntity()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addProject(project: OrgProject): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dto = OrgProjectDto(
                id = project.id,
                orgId = project.orgId,
                title = project.title,
                description = project.description,
                technologies = project.technologies,
                githubUrl = project.githubUrl,
                demoUrl = project.demoUrl,
                teamMembers = project.teamMembers
            )
            getFeatureCollection(project.orgId, "projects").document(dto.id).set(dto).await()
            clubsDao.insertOrgProjects(listOf(dto.toEntity()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addWallOfFame(entry: OrgWallOfFame): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dto = OrgWallOfFameDto(
                id = entry.id,
                orgId = entry.orgId,
                title = entry.title,
                studentName = entry.studentName,
                achievement = entry.achievement,
                year = entry.year,
                imageUrl = entry.imageUrl
            )
            getFeatureCollection(entry.orgId, "wallOfFame").document(dto.id).set(dto).await()
            clubsDao.insertOrgWallOfFame(listOf(dto.toEntity()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ---- Phase 8D: Task, Attendance, Contribution, Moderation, Permissions ----

    override suspend fun promoteMember(memberId: String, orgId: String, newRole: OrgRole): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            firestore.collection("organizations").document(orgId)
                .collection("members").document(memberId)
                .update("role", newRole.name).await()
            syncOrgMembers(orgId)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // Tasks
    override fun observeOrgTasks(orgId: String): Flow<List<OrgTask>> =
        clubsDao.observeOrgTasks(orgId).map { it.map { e -> e.toDomain() } }

    override suspend fun createTask(task: OrgTask): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dto = OrgTaskDto(task.id, task.orgId, task.title, task.description, task.assignedTo, task.assignedToName, task.assignedBy, task.deadline, task.status.name, task.createdAt)
            getFeatureCollection(task.orgId, "tasks").document(dto.id).set(dto).await()
            clubsDao.insertOrgTasks(listOf(dto.toEntity()))
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun updateTaskStatus(taskId: String, orgId: String, status: TaskStatus): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            getFeatureCollection(orgId, "tasks").document(taskId).update("status", status.name).await()
            syncOrgTasks(orgId)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun deleteTask(taskId: String, orgId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            getFeatureCollection(orgId, "tasks").document(taskId).delete().await()
            clubsDao.deleteOrgTask(taskId)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun syncOrgTasks(orgId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val snapshot = getFeatureCollection(orgId, "tasks").get().await()
            val dtos = snapshot.documents.mapNotNull { it.toObject(OrgTaskDto::class.java) }
            clubsDao.insertOrgTasks(dtos.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // Attendance
    override fun observeAttendanceSessions(orgId: String): Flow<List<OrgAttendanceSession>> =
        clubsDao.observeOrgAttendanceSessions(orgId).map { it.map { e -> e.toDomain() } }

    override fun observeAttendanceRecords(sessionId: String): Flow<List<OrgAttendanceRecord>> =
        clubsDao.observeOrgAttendanceRecords(sessionId).map { it.map { e -> e.toDomain() } }

    override suspend fun createAttendanceSession(session: OrgAttendanceSession): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dto = OrgAttendanceSessionDto(session.id, session.orgId, session.title, session.sessionType.name, session.date, session.createdBy)
            getFeatureCollection(session.orgId, "attendanceSessions").document(dto.id).set(dto).await()
            clubsDao.insertOrgAttendanceSessions(listOf(dto.toEntity()))
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun markAttendance(record: OrgAttendanceRecord): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dto = OrgAttendanceRecordDto(record.id, record.sessionId, record.orgId, record.memberId, record.memberName, record.status.name, record.markedAt)
            getFeatureCollection(record.orgId, "attendanceRecords").document(dto.id).set(dto).await()
            clubsDao.insertOrgAttendanceRecords(listOf(dto.toEntity()))
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun syncAttendanceSessions(orgId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val snapshot = getFeatureCollection(orgId, "attendanceSessions").get().await()
            val dtos = snapshot.documents.mapNotNull { it.toObject(OrgAttendanceSessionDto::class.java) }
            clubsDao.insertOrgAttendanceSessions(dtos.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun syncAttendanceRecords(sessionId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // Need to find orgId from session — query across all orgs' attendanceRecords
            // For now, we query by sessionId in Firestore collectionGroup
            val snapshot = firestore.collectionGroup("attendanceRecords")
                .whereEqualTo("sessionId", sessionId).get().await()
            val dtos = snapshot.documents.mapNotNull { it.toObject(OrgAttendanceRecordDto::class.java) }
            clubsDao.insertOrgAttendanceRecords(dtos.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // Contributions
    override fun observeContributions(orgId: String): Flow<List<OrgContributionLog>> =
        clubsDao.observeOrgContributions(orgId).map { it.map { e -> e.toDomain() } }

    override suspend fun addContribution(log: OrgContributionLog): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dto = OrgContributionDto(log.id, log.orgId, log.memberId, log.action.name, log.points, log.description, log.timestamp)
            getFeatureCollection(log.orgId, "contributions").document(dto.id).set(dto).await()
            clubsDao.insertOrgContributions(listOf(dto.toEntity()))
            // Also update the member's contribution score
            val memberRef = firestore.collection("organizations").document(log.orgId).collection("members").document(log.memberId)
            firestore.runTransaction { transaction ->
                val memberSnap = transaction.get(memberRef)
                val currentScore = memberSnap.getLong("contributionScore")?.toInt() ?: 0
                transaction.update(memberRef, "contributionScore", currentScore + log.points)
            }.await()
            syncOrgMembers(log.orgId)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun syncContributions(orgId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val snapshot = getFeatureCollection(orgId, "contributions").get().await()
            val dtos = snapshot.documents.mapNotNull { it.toObject(OrgContributionDto::class.java) }
            clubsDao.insertOrgContributions(dtos.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // Moderation & Content Management
    override suspend fun deleteDiscussion(discussionId: String, orgId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            getFeatureCollection(orgId, "discussions").document(discussionId).delete().await()
            clubsDao.deleteOrgDiscussion(discussionId)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun deleteAnnouncement(announcementId: String, orgId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            getFeatureCollection(orgId, "announcements").document(announcementId).delete().await()
            clubsDao.deleteOrgAnnouncement(announcementId)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun deleteGalleryMedia(mediaId: String, orgId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            getFeatureCollection(orgId, "gallery").document(mediaId).delete().await()
            clubsDao.deleteOrgGalleryMedia(mediaId)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun deleteResource(resourceId: String, orgId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            getFeatureCollection(orgId, "resources").document(resourceId).delete().await()
            clubsDao.deleteOrgResource(resourceId)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun deleteProject(projectId: String, orgId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            getFeatureCollection(orgId, "projects").document(projectId).delete().await()
            clubsDao.deleteOrgProject(projectId)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun deleteWallOfFameEntry(entryId: String, orgId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            getFeatureCollection(orgId, "wallOfFame").document(entryId).delete().await()
            clubsDao.deleteOrgWallOfFameEntry(entryId)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun updateAnnouncement(announcement: OrgAnnouncement): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dto = OrgAnnouncementDto(announcement.id, announcement.orgId, announcement.title, announcement.content, announcement.authorName, announcement.timestamp, announcement.isPinned)
            getFeatureCollection(announcement.orgId, "announcements").document(dto.id).set(dto).await()
            clubsDao.insertOrgAnnouncements(listOf(dto.toEntity()))
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun updateWallOfFame(entry: OrgWallOfFame): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dto = OrgWallOfFameDto(entry.id, entry.orgId, entry.title, entry.studentName, entry.achievement, entry.year, entry.imageUrl)
            getFeatureCollection(entry.orgId, "wallOfFame").document(dto.id).set(dto).await()
            clubsDao.insertOrgWallOfFame(listOf(dto.toEntity()))
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getCurrentUserRole(orgId: String, childOrgId: String?): OrgRole? = withContext(Dispatchers.IO) {
        try {
            val uid = firebaseAuth.currentUser?.uid ?: return@withContext null
            val query = firestore.collection("organizations").document(orgId)
                .collection("members")
                .whereEqualTo("userId", uid)
                .whereEqualTo("status", MemberStatus.ACTIVE.name)
            val snapshot = query.get().await()
            val member = snapshot.documents.firstOrNull()?.toObject(OrgMemberDto::class.java)
            if (member != null) {
                val targetChildOrgId = if (childOrgId == "none") null else childOrgId
                if (targetChildOrgId != null && member.childOrganizationId != targetChildOrgId && member.role != OrgRole.OVERALL_COORDINATOR.name) {
                    // Fallthrough to global roles check
                } else {
                    val role = try { OrgRole.valueOf(member.role) } catch (e: Exception) { null }
                    if (role != null) return@withContext role
                }
            }

            // Fallback to global roles
            val userDoc = firestore.collection("users").document(uid).get().await()
            val globalRoles = userDoc.get("roles") as? List<String> ?: emptyList()
            RoleMapper.resolveRole(orgId, childOrgId, globalRoles)
        } catch (e: Exception) { null }
    }
}
