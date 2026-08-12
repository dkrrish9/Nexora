package com.example.nexora.features.community.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.example.nexora.data.model.User
import com.example.nexora.features.community.data.local.dao.CommunityDao
import com.example.nexora.features.community.data.mapper.*
import com.example.nexora.features.community.domain.model.*
import com.example.nexora.features.notifications.domain.model.Notification
import com.example.nexora.features.notifications.domain.model.NotificationType
import com.example.nexora.features.notifications.domain.model.TargetType
import com.example.nexora.features.notifications.domain.repository.NotificationsRepository
import com.example.nexora.features.community.domain.repository.CommunityRepository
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommunityRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: FirebaseFirestore,
    private val dao: CommunityDao,
    private val auth: FirebaseAuth,
    private val notificationsRepository: NotificationsRepository,
    private val pendingSyncDao: PendingSyncDao
) : CommunityRepository {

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
            Log.e("CommunityRepository", "Failed to trigger WorkManager", e)
        }
    }

    private val scope = CoroutineScope(Dispatchers.IO)
    private var discussionsListener: ListenerRegistration? = null
    private var commentsListener: ListenerRegistration? = null
    private var lostFoundListener: ListenerRegistration? = null
    private var teamsListener: ListenerRegistration? = null
    private var marketplaceListener: ListenerRegistration? = null
    private var notificationsListener: ListenerRegistration? = null
    private var reportsListener: ListenerRegistration? = null

    init {
        startSyncing()
    }

    private fun startSyncing() {
        // Discussions listener
        discussionsListener = db.collection("discussions")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                snapshot?.let { snap ->
                    val list = snap.documents.mapNotNull { doc ->
                        doc.toObject(Discussion::class.java)?.copy(id = doc.id)
                    }
                    scope.launch {
                        dao.clearDiscussions()
                        dao.upsertDiscussions(list.map { it.toEntity() })
                    }
                }
            }

        // Comments listener
        commentsListener = db.collection("comments")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                snapshot?.let { snap ->
                    val list = snap.documents.mapNotNull { doc ->
                        doc.toObject(Comment::class.java)?.copy(id = doc.id)
                    }
                    scope.launch {
                        dao.upsertComments(list.map { it.toEntity() })
                    }
                }
            }

        // Lost & Found listener
        lostFoundListener = db.collection("lost_found")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                snapshot?.let { snap ->
                    val list = snap.documents.mapNotNull { doc ->
                        doc.toObject(LostFoundItem::class.java)?.copy(id = doc.id)
                    }
                    scope.launch {
                        dao.clearLostFoundItems()
                        dao.upsertLostFoundItems(list.map { it.toEntity() })
                    }
                }
            }

        // Teams listener
        teamsListener = db.collection("team_finder")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                snapshot?.let { snap ->
                    val list = snap.documents.mapNotNull { doc ->
                        doc.toObject(Team::class.java)?.copy(id = doc.id)
                    }
                    scope.launch {
                        dao.clearTeams()
                        dao.upsertTeams(list.map { it.toEntity() })
                    }
                }
            }

        // Marketplace listener
        marketplaceListener = db.collection("marketplace")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                snapshot?.let { snap ->
                    val list = snap.documents.mapNotNull { doc ->
                        doc.toObject(MarketplaceListing::class.java)?.copy(id = doc.id)
                    }
                    scope.launch {
                        dao.clearMarketplaceListings()
                        dao.upsertMarketplaceListings(list.map { it.toEntity() })
                    }
                }
            }

        // Reports listener
        reportsListener = db.collection("reports")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                snapshot?.let { snap ->
                    val list = snap.documents.mapNotNull { doc ->
                        doc.toObject(Report::class.java)?.copy(id = doc.id)
                    }
                    scope.launch {
                        dao.upsertReports(list.map { it.toEntity() })
                    }
                }
            }
    }

    // --- Discussions ---
    override fun getDiscussions(): Flow<List<Discussion>> {
        return dao.getAllDiscussions().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getDiscussion(id: String): Discussion? {
        return try {
            val local = dao.getDiscussionById(id)?.toDomain()
            if (local != null) return local
            val doc = db.collection("discussions").document(id).get().await()
            val remote = doc.toObject(Discussion::class.java)?.copy(id = doc.id)
            if (remote != null) {
                dao.upsertDiscussion(remote.toEntity())
            }
            remote
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun createDiscussion(discussion: Discussion): Result<Unit> = try {
        val finalId = if (discussion.id.isBlank()) db.collection("discussions").document().id else discussion.id
        val finalItem = discussion.copy(id = finalId)
        dao.upsertDiscussion(finalItem.toEntity())
        queueAction("CREATE_DISCUSSION", finalItem)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateDiscussion(discussion: Discussion): Result<Unit> = try {
        dao.upsertDiscussion(discussion.toEntity())
        queueAction("CREATE_DISCUSSION", discussion)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deleteDiscussion(id: String): Result<Unit> = try {
        dao.deleteDiscussionById(id)
        dao.deleteCommentsForDiscussion(id)
        queueAction("DELETE_DISCUSSION", id)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun incrementViewCount(discussionId: String, userId: String): Result<Unit> = try {
        val local = dao.getDiscussionById(discussionId)
        if (local != null) {
            val discussion = local.toDomain()
            if (!discussion.viewedBy.contains(userId)) {
                val newViewedBy = discussion.viewedBy + userId
                val updated = discussion.copy(viewCount = discussion.viewCount + 1, viewedBy = newViewedBy)
                dao.upsertDiscussion(updated.toEntity())
                queueAction("CREATE_DISCUSSION", updated)
            }
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun toggleLikeDiscussion(discussionId: String, userId: String): Result<Unit> = try {
        val local = dao.getDiscussionById(discussionId)
        if (local != null) {
            val discussion = local.toDomain()
            val liked = discussion.likedBy.contains(userId)
            val updatedLikes = if (liked) {
                discussion.likedBy - userId
            } else {
                discussion.likedBy + userId
            }
            val newUpvotes = if (liked) discussion.upvotes - 1 else discussion.upvotes + 1
            val updatedDiscussion = discussion.copy(likedBy = updatedLikes, upvotes = newUpvotes)
            dao.upsertDiscussion(updatedDiscussion.toEntity())

            queueMapAction(
                "TOGGLE_LIKE_DISCUSSION",
                mapOf("discussionId" to discussionId, "userId" to userId, "isLiked" to (!liked).toString())
            )
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun voteInPoll(discussionId: String, optionIndex: Int, userId: String): Result<Unit> = try {
        val docRef = db.collection("discussions").document(discussionId)
        db.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)
            val discussion = snapshot.toObject(Discussion::class.java)
            if (discussion != null) {
                // Clear any existing votes by this user in other options of this poll
                val newVotes = discussion.pollVotes.toMutableMap()
                for (entry in newVotes.entries) {
                    val key = entry.key
                    val voters = entry.value.toMutableList()
                    if (voters.contains(userId)) {
                        voters.remove(userId)
                        newVotes[key] = voters
                    }
                }
                // Add new vote
                val voters = newVotes[optionIndex.toString()]?.toMutableList() ?: mutableListOf()
                voters.add(userId)
                newVotes[optionIndex.toString()] = voters
                
                transaction.update(docRef, "pollVotes", newVotes)
            }
        }.await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun pinDiscussion(discussionId: String, isPinned: Boolean): Result<Unit> {
        return try {
            if (isPinned) {
                val localPinnedCount = dao.getPinnedDiscussionsCount()
                if (localPinnedCount >= 3) {
                    return Result.failure(Exception("You can pin a maximum of 3 discussions. Please unpin an existing discussion before pinning another."))
                }
                val remotePinnedSnap = db.collection("discussions").whereEqualTo("isPinned", true).get().await()
                if (remotePinnedSnap.size() >= 3) {
                    return Result.failure(Exception("You can pin a maximum of 3 discussions. Please unpin an existing discussion before pinning another."))
                }
            }
            db.collection("discussions").document(discussionId).update("isPinned", isPinned).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun lockDiscussion(discussionId: String, isLocked: Boolean): Result<Unit> = try {
        db.collection("discussions").document(discussionId).update("isLocked", isLocked).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- Comments ---
    override fun getCommentsByUser(userId: String): Flow<List<Comment>> {
        return dao.getCommentsByUser(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getComments(discussionId: String): Flow<List<Comment>> {
        return dao.getCommentsForDiscussion(discussionId).map { list ->
            // Map flat database comments into parent-child structure
            val parentMap = list.map { it.toDomain() }.groupBy { it.parentId }
            val topLevel = parentMap[null] ?: emptyList()
            
            fun populateReplies(comment: Comment): Comment {
                val replies = parentMap[comment.id] ?: emptyList()
                return comment.copy(replies = replies.map { populateReplies(it) })
            }
            
            topLevel.map { populateReplies(it) }
        }
    }

    override suspend fun createComment(comment: Comment): Result<Unit> = try {
        val finalId = if (comment.id.isBlank()) db.collection("comments").document().id else comment.id
        val finalComment = comment.copy(id = finalId)
        dao.upsertComment(finalComment.toEntity())

        val localDiscussion = dao.getDiscussionById(comment.discussionId)
        if (localDiscussion != null) {
            val discussion = localDiscussion.toDomain()
            val updatedDiscussion = discussion.copy(repliesCount = discussion.repliesCount + 1)
            dao.upsertDiscussion(updatedDiscussion.toEntity())
        }

        queueAction("CREATE_COMMENT", finalComment)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deleteComment(commentId: String, discussionId: String): Result<Unit> = try {
        dao.deleteCommentById(commentId)
        val localDiscussion = dao.getDiscussionById(discussionId)
        if (localDiscussion != null) {
            val discussion = localDiscussion.toDomain()
            val updatedDiscussion = discussion.copy(repliesCount = maxOf(0, discussion.repliesCount - 1))
            dao.upsertDiscussion(updatedDiscussion.toEntity())
        }
        queueAction("DELETE_COMMENT", commentId)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun toggleLikeComment(commentId: String, userId: String): Result<Unit> = try {
        val local = dao.getCommentById(commentId)
        if (local != null) {
            val comment = local.toDomain()
            val liked = comment.likedBy.contains(userId)
            val updatedLikes = if (liked) comment.likedBy - userId else comment.likedBy + userId
            val newUpvotes = if (liked) comment.upvotes - 1 else comment.upvotes + 1
            val updatedComment = comment.copy(likedBy = updatedLikes, upvotes = newUpvotes)
            dao.upsertComment(updatedComment.toEntity())

            queueMapAction(
                "TOGGLE_LIKE_COMMENT",
                mapOf("commentId" to commentId, "userId" to userId, "isLiked" to (!liked).toString())
            )
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- Lost & Found ---
    override fun getLostFoundItems(): Flow<List<LostFoundItem>> {
        return dao.getAllLostFoundItems().map { list -> list.map { it.toDomain() }.sortedByDescending { it.timestamp } }
    }

    override suspend fun getLostFoundItem(id: String): LostFoundItem? {
        return try {
            val local = dao.getLostFoundItemById(id)?.toDomain()
            if (local != null) return local
            val doc = db.collection("lost_found").document(id).get().await()
            val remote = doc.toObject(LostFoundItem::class.java)?.copy(id = doc.id)
            if (remote != null) {
                dao.upsertLostFoundItem(remote.toEntity())
            }
            remote
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun createLostFoundItem(item: LostFoundItem): Result<Unit> = try {
        val finalId = if (item.id.isBlank()) db.collection("lost_found").document().id else item.id
        val finalItem = item.copy(id = finalId)
        dao.upsertLostFoundItem(finalItem.toEntity())
        queueAction("CREATE_LOST_FOUND_ITEM", finalItem)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateLostFoundItem(item: LostFoundItem): Result<Unit> = try {
        dao.upsertLostFoundItem(item.toEntity())
        queueAction("CREATE_LOST_FOUND_ITEM", item)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deleteLostFoundItem(id: String): Result<Unit> = try {
        dao.deleteLostFoundItemById(id)
        queueAction("DELETE_LOST_FOUND_ITEM", id)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun submitClaimRequest(itemId: String, request: ClaimRequest): Result<Unit> = try {
        val docRef = db.collection("lost_found").document(itemId)
        db.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)
            val item = snapshot.toObject(LostFoundItem::class.java)
            if (item != null) {
                // Ensure request not already duplicate
                if (item.claimRequests.none { it.userId == request.userId }) {
                    val updated = item.claimRequests + request
                    transaction.update(docRef, "claimRequests", updated)
                }
            }
        }.await()
        
        // Notify reporter
        val item = getLostFoundItem(itemId)
        if (item != null && item.reporterId != request.userId) {
            sendNotification(
                recipientId = item.reporterId,
                senderId = request.userId,
                senderName = request.userName,
                type = "CLAIM",
                message = "submitted a claim request for your item: \"${item.title}\"",
                targetId = itemId,
                targetType = "LOST_FOUND"
            )
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateClaimStatus(itemId: String, requesterId: String, status: String): Result<Unit> = try {
        val docRef = db.collection("lost_found").document(itemId)
        db.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)
            val item = snapshot.toObject(LostFoundItem::class.java)
            if (item != null) {
                val updatedRequests = item.claimRequests.map { req ->
                    if (req.userId == requesterId) {
                        req.copy(status = status)
                    } else if (status == "APPROVED" && req.status == "PENDING") {
                        req.copy(status = "REJECTED")
                    } else {
                        req
                    }
                }
                transaction.update(docRef, "claimRequests", updatedRequests)
                if (status == "APPROVED") {
                    transaction.update(docRef, "status", "RESOLVED")
                }
            }
        }.await()

        // Notify claimant
        val item = getLostFoundItem(itemId)
        if (item != null) {
            sendNotification(
                recipientId = requesterId,
                senderId = item.reporterId,
                senderName = item.reporterName,
                type = "CLAIM",
                message = "has $status your claim request for: \"${item.title}\"",
                targetId = itemId,
                targetType = "LOST_FOUND"
            )
            if (status == "APPROVED") {
                awardBadge(item.reporterId, "Community Helper")
                incrementReputation(item.reporterId, 10)
                incrementContributionScore(item.reporterId, 10)
            }
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- Team Finder ---
    override fun getTeams(): Flow<List<Team>> {
        return dao.getAllTeams().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getTeam(id: String): Team? {
        return try {
            val local = dao.getTeamById(id)?.toDomain()
            if (local != null) return local
            val doc = db.collection("team_finder").document(id).get().await()
            val remote = doc.toObject(Team::class.java)?.copy(id = doc.id)
            if (remote != null) {
                dao.upsertTeam(remote.toEntity())
            }
            remote
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun createTeam(team: Team): Result<Unit> = try {
        val finalId = if (team.id.isBlank()) db.collection("team_finder").document().id else team.id
        val finalTeam = team.copy(id = finalId, memberIds = listOf(team.leaderId), memberNames = listOf(team.leaderName))
        dao.upsertTeam(finalTeam.toEntity())
        queueAction("CREATE_TEAM", finalTeam)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateTeam(team: Team): Result<Unit> = try {
        dao.upsertTeam(team.toEntity())
        queueAction("CREATE_TEAM", team)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deleteTeam(id: String): Result<Unit> = try {
        dao.deleteTeamById(id)
        queueAction("DELETE_TEAM", id)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun applyToTeam(teamId: String, application: TeamApplication): Result<Unit> = try {
        val docRef = db.collection("team_finder").document(teamId)
        db.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)
            val team = snapshot.toObject(Team::class.java)
            if (team != null && !team.isClosed) {
                if (team.applicants.none { it.userId == application.userId }) {
                    val updated = team.applicants + application
                    transaction.update(docRef, "applicants", updated)
                }
            }
        }.await()

        val team = getTeam(teamId)
        if (team != null) {
            sendNotification(
                recipientId = team.leaderId,
                senderId = application.userId,
                senderName = application.userName,
                type = "TEAM_APPLY",
                message = "applied to join your team: \"${team.projectName}\"",
                targetId = teamId,
                targetType = "TEAM"
            )
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun withdrawApplication(teamId: String, userId: String): Result<Unit> = try {
        val docRef = db.collection("team_finder").document(teamId)
        db.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)
            val team = snapshot.toObject(Team::class.java)
            if (team != null) {
                val updated = team.applicants.filter { it.userId != userId }
                transaction.update(docRef, "applicants", updated)
            }
        }.await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun handleApplication(teamId: String, userId: String, approve: Boolean): Result<Unit> = try {
        val docRef = db.collection("team_finder").document(teamId)
        var claimantName = ""
        db.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)
            val team = snapshot.toObject(Team::class.java)
            if (team != null) {
                val application = team.applicants.firstOrNull { it.userId == userId }
                if (application != null) {
                    claimantName = application.userName
                    val updatedApplicants = team.applicants.map {
                        if (it.userId == userId) it.copy(status = if (approve) "APPROVED" else "REJECTED") else it
                    }
                    transaction.update(docRef, "applicants", updatedApplicants)
                    if (approve) {
                        val newMembers = team.memberIds + userId
                        val newNames = team.memberNames + application.userName
                        transaction.update(docRef, "memberIds", newMembers, "memberNames", newNames)
                        if (newMembers.size >= team.maxMembers) {
                            transaction.update(docRef, "isClosed", true)
                        }
                    }
                }
            }
        }.await()

        val team = getTeam(teamId)
        if (team != null) {
            sendNotification(
                recipientId = userId,
                senderId = team.leaderId,
                senderName = team.leaderName,
                type = "TEAM_APPLY",
                message = "has ${if (approve) "accepted" else "rejected"} your application for \"${team.projectName}\"",
                targetId = teamId,
                targetType = "TEAM"
            )
            if (approve) {
                awardBadge(team.leaderId, "Hackathon Leader")
                incrementContributionScore(team.leaderId, 5)
            }
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun removeTeamMember(teamId: String, userId: String): Result<Unit> = try {
        val docRef = db.collection("team_finder").document(teamId)
        db.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)
            val team = snapshot.toObject(Team::class.java)
            if (team != null) {
                val idx = team.memberIds.indexOf(userId)
                if (idx != -1) {
                    val newIds = team.memberIds.toMutableList().apply { removeAt(idx) }
                    val newNames = team.memberNames.toMutableList().apply { removeAt(idx) }
                    val updatedApplicants = team.applicants.filter { it.userId != userId }
                    transaction.update(docRef, "memberIds", newIds, "memberNames", newNames, "applicants", updatedApplicants)
                }
            }
        }.await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun closeRecruitment(teamId: String, close: Boolean): Result<Unit> = try {
        db.collection("team_finder").document(teamId).update("isClosed", close).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun leaveTeam(teamId: String, userId: String): Result<Unit> = try {
        val docRef = db.collection("team_finder").document(teamId)
        db.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)
            val team = snapshot.toObject(Team::class.java)
            if (team != null) {
                val idx = team.memberIds.indexOf(userId)
                if (idx != -1) {
                    val newIds = team.memberIds.toMutableList().apply { removeAt(idx) }
                    val newNames = team.memberNames.toMutableList().apply { removeAt(idx) }
                    val updatedApplicants = team.applicants.filter { it.userId != userId }
                    transaction.update(docRef, "memberIds", newIds, "memberNames", newNames, "applicants", updatedApplicants)
                }
            }
        }.await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- Marketplace ---
    override fun getMarketplaceListings(): Flow<List<MarketplaceListing>> {
        return dao.getAllMarketplaceListings().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getMarketplaceListing(id: String): MarketplaceListing? {
        return try {
            val local = dao.getMarketplaceListingById(id)?.toDomain()
            if (local != null) return local
            val doc = db.collection("marketplace").document(id).get().await()
            val remote = doc.toObject(MarketplaceListing::class.java)?.copy(id = doc.id)
            if (remote != null) {
                dao.upsertMarketplaceListing(remote.toEntity())
            }
            remote
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun createMarketplaceListing(listing: MarketplaceListing): Result<Unit> = try {
        val finalId = if (listing.id.isBlank()) db.collection("marketplace").document().id else listing.id
        val finalListing = listing.copy(id = finalId)
        dao.upsertMarketplaceListing(finalListing.toEntity())
        queueAction("CREATE_MARKETPLACE_LISTING", finalListing)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateMarketplaceListing(listing: MarketplaceListing): Result<Unit> = try {
        dao.upsertMarketplaceListing(listing.toEntity())
        queueAction("CREATE_MARKETPLACE_LISTING", listing)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deleteMarketplaceListing(id: String): Result<Unit> = try {
        dao.deleteMarketplaceListingById(id)
        queueAction("DELETE_MARKETPLACE_LISTING", id)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun toggleMarketplaceInterest(listingId: String, userId: String): Result<Unit> = try {
        val docRef = db.collection("marketplace").document(listingId)
        val doc = docRef.get().await()
        val listing = doc.toObject(MarketplaceListing::class.java)
        if (listing != null) {
            val interested = listing.interestedUserIds.contains(userId)
            val updated = if (interested) listing.interestedUserIds - userId else listing.interestedUserIds + userId
            docRef.update("interestedUserIds", updated).await()
            
            // Notify seller if interested
            if (!interested && userId != listing.sellerId) {
                sendNotification(
                    recipientId = listing.sellerId,
                    senderId = userId,
                    senderName = auth.currentUser?.displayName ?: "A student",
                    type = "INTEREST",
                    message = "expressed interest in your item: \"${listing.title}\"",
                    targetId = listingId,
                    targetType = "MARKETPLACE"
                )
            }
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun markListingSold(listingId: String, sold: Boolean): Result<Unit> = try {
        val docRef = db.collection("marketplace").document(listingId)
        val status = if (sold) "SOLD" else "AVAILABLE"
        docRef.update("status", status).await()
        
        val doc = docRef.get().await()
        val listing = doc.toObject(MarketplaceListing::class.java)
        if (listing != null && sold) {
            awardBadge(listing.sellerId, "Marketplace Trusted Seller")
            incrementContributionScore(listing.sellerId, 5)
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- People Directory ---
    override suspend fun getPeople(): List<User> = try {
        val snapshot = db.collection("users").get().await()
        snapshot.documents.mapNotNull { doc ->
            doc.toObject(User::class.java)?.copy(uid = doc.id)
        }
    } catch (e: Exception) {
        emptyList()
    }

    override suspend fun updateProfile(
        uid: String,
        bio: String,
        skills: List<String>,
        interests: List<String>,
        techStack: List<String>,
        githubUrl: String,
        linkedinUrl: String,
        projects: List<String>
    ): Result<Unit> = try {
        val updates = mapOf(
            "bio" to bio,
            "skills" to skills,
            "interests" to interests,
            "techStack" to techStack,
            "githubUrl" to githubUrl,
            "linkedinUrl" to linkedinUrl,
            "projects" to projects
        )
        db.collection("users").document(uid).update(updates).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun incrementReputation(uid: String, amount: Int): Result<Unit> = try {
        db.collection("users").document(uid)
            .update("communityReputation", FieldValue.increment(amount.toLong()))
            .await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun incrementContributionScore(uid: String, amount: Int): Result<Unit> = try {
        db.collection("users").document(uid)
            .update("contributionScore", FieldValue.increment(amount.toLong()))
            .await()
        
        // Award badge based on milestones
        val userSnapshot = db.collection("users").document(uid).get().await()
        val user = userSnapshot.toObject(User::class.java)
        if (user != null) {
            val currentScore = user.contributionScore + amount
            if (currentScore >= 100 && !user.badges.contains("Top Contributor")) {
                awardBadge(uid, "Top Contributor")
            }
            if (currentScore >= 50 && !user.badges.contains("Helpful Senior")) {
                awardBadge(uid, "Helpful Senior")
            }
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun awardBadge(uid: String, badge: String): Result<Unit> = try {
        db.collection("users").document(uid)
            .update("badges", FieldValue.arrayUnion(badge))
            .await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }


    private suspend fun sendNotification(recipientId: String, senderId: String, senderName: String, type: String, message: String, targetId: String, targetType: String) {
        val nType = try { NotificationType.valueOf(type) } catch (e: Exception) { NotificationType.SYSTEM }
        val tType = try { TargetType.valueOf(targetType) } catch (e: Exception) { TargetType.SYSTEM }
        
        notificationsRepository.sendNotification(
            Notification(
                recipientId = recipientId,
                title = "Community",
                message = message,
                category = com.example.nexora.features.notifications.domain.model.NotificationCategory.COMMUNITY,
                deliveryType = com.example.nexora.features.notifications.domain.model.DeliveryType.IN_APP,
                targetId = targetId,
                targetType = tType,
                actionRoute = "community/${tType.name.lowercase()}/$targetId",
                sender = com.example.nexora.features.notifications.domain.model.NotificationSender(id = senderId, name = senderName),
                // Legacy fields for backward compatibility
                senderIds = listOf(senderId),
                senderNames = listOf(senderName),
                type = nType
            )
        )
    }

    // --- Reports & Moderation ---
    override fun getReports(): Flow<List<Report>> {
        return dao.getAllReports().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun submitReport(report: Report): Result<Unit> = try {
        // Check if report already exists
        val existingReports = db.collection("reports")
            .whereEqualTo("targetId", report.targetId)
            .whereEqualTo("reportedById", report.reportedById)
            .get()
            .await()

        val collectionName = when (report.targetType) {
            "DISCUSSION" -> "discussions"
            "COMMENT" -> "comments"
            "LOST_FOUND" -> "lost_found"
            "TEAM" -> "teams"
            "MARKETPLACE" -> "marketplace"
            else -> ""
        }

        if (existingReports.isEmpty) {
            var targetTitle = report.targetTitle
            var targetSnippet = report.targetSnippet
            
            if (targetTitle.isBlank()) {
                when (report.targetType) {
                    "DISCUSSION" -> {
                        val d = getDiscussion(report.targetId)
                        targetTitle = d?.title ?: "Discussion"
                        targetSnippet = d?.content?.take(50) ?: ""
                    }
                    "COMMENT" -> {
                        val c = db.collection("comments").document(report.targetId).get().await().toObject(Comment::class.java)
                        targetTitle = "Comment by ${c?.authorName}"
                        targetSnippet = c?.content?.take(50) ?: ""
                    }
                    "LOST_FOUND" -> {
                        val lf = getLostFoundItem(report.targetId)
                        targetTitle = lf?.title ?: "Item"
                        targetSnippet = lf?.description?.take(50) ?: ""
                    }
                    "TEAM" -> {
                        val t = getTeam(report.targetId)
                        targetTitle = t?.projectName ?: "Team"
                        targetSnippet = t?.description?.take(50) ?: ""
                    }
                    "MARKETPLACE" -> {
                        val m = getMarketplaceListing(report.targetId)
                        targetTitle = m?.title ?: "Listing"
                        targetSnippet = m?.description?.take(50) ?: ""
                    }
                }
            }

            // Create new report
            val docRef = db.collection("reports").document()
            val finalReport = report.copy(
                id = docRef.id,
                targetTitle = targetTitle,
                targetSnippet = targetSnippet
            )
            docRef.set(finalReport).await()

            // Add to reportedBy array
            if (collectionName.isNotEmpty()) {
                db.collection(collectionName).document(report.targetId)
                    .update("reportedBy", FieldValue.arrayUnion(report.reportedById))
                    .await()
            }
        } else {
            // Undo report
            for (doc in existingReports) {
                db.collection("reports").document(doc.id).delete().await()
            }
            
            // Remove from reportedBy array
            if (collectionName.isNotEmpty()) {
                db.collection(collectionName).document(report.targetId)
                    .update("reportedBy", FieldValue.arrayRemove(report.reportedById))
                    .await()
            }
        }
        
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun handleReport(reportId: String, action: String, deletionReason: String?): Result<Unit> = try {
        val repRef = db.collection("reports").document(reportId)
        val repSnapshot = repRef.get().await()
        val report = repSnapshot.toObject(Report::class.java)
        
        if (report != null) {
            if (action == "DELETE") {
                var authorId = ""
                var contentSnippet = ""

                // Fetch details for notification before deleting
                when (report.targetType) {
                    "DISCUSSION" -> {
                        val d = getDiscussion(report.targetId)
                        if (d != null) {
                            authorId = d.authorId
                            contentSnippet = d.title
                            deleteDiscussion(report.targetId)
                        }
                    }
                    "COMMENT" -> {
                        val c = db.collection("comments").document(report.targetId).get().await().toObject(Comment::class.java)
                        if (c != null) {
                            authorId = c.authorId
                            contentSnippet = c.content.take(30)
                            db.collection("comments").document(report.targetId).delete().await()
                        }
                    }
                    "LOST_FOUND" -> {
                        val lf = getLostFoundItem(report.targetId)
                        if (lf != null) {
                            authorId = lf.reporterId
                            contentSnippet = lf.title
                            deleteLostFoundItem(report.targetId)
                        }
                    }
                    "TEAM" -> {
                        val t = getTeam(report.targetId)
                        if (t != null) {
                            authorId = t.leaderId
                            contentSnippet = t.projectName
                            deleteTeam(report.targetId)
                        }
                    }
                    "MARKETPLACE" -> {
                        val m = getMarketplaceListing(report.targetId)
                        if (m != null) {
                            authorId = m.sellerId
                            contentSnippet = m.title
                            deleteMarketplaceListing(report.targetId)
                        }
                    }
                }

                if (authorId.isNotBlank()) {
                    // Notify Author
                    sendNotification(
                        recipientId = authorId,
                        senderId = "system",
                        senderName = "Moderator",
                        type = "SYSTEM",
                        message = "Your content \"$contentSnippet\" was deleted by a moderator. Reason: ${deletionReason ?: report.reason}",
                        targetId = report.targetId,
                        targetType = "SYSTEM"
                    )
                    // Notify Reporter
                    sendNotification(
                        recipientId = report.reportedById,
                        senderId = "system",
                        senderName = "Moderator",
                        type = "SYSTEM",
                        message = "Thank you for your report. The reported content \"$contentSnippet\" has been deleted.",
                        targetId = report.targetId,
                        targetType = "SYSTEM"
                    )
                }
            } else if (action == "RESOLVE") {
                sendNotification(
                    recipientId = report.reportedById,
                    senderId = "system",
                    senderName = "Moderator",
                    type = "SYSTEM",
                    message = "Your report on ${report.targetTitle} was reviewed and dismissed. Reason: ${deletionReason ?: "Content cleared"}",
                    targetId = report.targetId,
                    targetType = "SYSTEM"
                )
            }
            // Mark report resolved
            repRef.update("status", "RESOLVED").await()
            dao.deleteReportById(reportId)
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
