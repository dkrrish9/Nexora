package com.example.nexora.features.community.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.example.nexora.data.model.User
import com.example.nexora.features.community.data.local.dao.CommunityDao
import com.example.nexora.features.community.data.mapper.*
import com.example.nexora.features.community.domain.model.*
import com.example.nexora.features.community.domain.repository.CommunityRepository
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
    private val db: FirebaseFirestore,
    private val dao: CommunityDao,
    private val auth: FirebaseAuth
) : CommunityRepository {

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
        val docRef = db.collection("discussions").document()
        val finalItem = discussion.copy(id = docRef.id)
        docRef.set(finalItem).await()
        // Increment user contribution score for creating post
        incrementContributionScore(discussion.authorId, 5)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateDiscussion(discussion: Discussion): Result<Unit> = try {
        db.collection("discussions").document(discussion.id).set(discussion).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deleteDiscussion(id: String): Result<Unit> = try {
        db.collection("discussions").document(id).delete().await()
        dao.deleteDiscussionById(id)
        // Also delete associated comments
        db.collection("comments").whereEqualTo("discussionId", id).get().await().documents.forEach { doc ->
            doc.reference.delete()
        }
        dao.deleteCommentsForDiscussion(id)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun incrementViewCount(discussionId: String): Result<Unit> = try {
        val discRef = db.collection("discussions").document(discussionId)
        val snapshot = discRef.get().await()
        val discussion = snapshot.toObject(Discussion::class.java)
        if (discussion != null) {
            discRef.update("viewCount", discussion.viewCount + 1).await()
            val entity = discussion.copy(viewCount = discussion.viewCount + 1).toEntity()
            dao.upsertDiscussion(entity)
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun toggleLikeDiscussion(discussionId: String, userId: String): Result<Unit> = try {
        val docRef = db.collection("discussions").document(discussionId)
        val doc = docRef.get().await()
        val discussion = doc.toObject(Discussion::class.java)
        if (discussion != null) {
            val liked = discussion.likedBy.contains(userId)
            val updatedLikes = if (liked) {
                discussion.likedBy - userId
            } else {
                discussion.likedBy + userId
            }
            val newUpvotes = if (liked) discussion.upvotes - 1 else discussion.upvotes + 1
            docRef.update("likedBy", updatedLikes, "upvotes", newUpvotes).await()
            
            // Increment/decrement author reputation
            incrementReputation(discussion.authorId, if (liked) -1 else 2)
            
            // Create notification if liked
            if (!liked && userId != discussion.authorId) {
                sendNotification(
                    Notification(
                        recipientId = discussion.authorId,
                        senderId = userId,
                        senderName = auth.currentUser?.displayName ?: "Someone",
                        type = "LIKE",
                        message = "liked your post: \"${discussion.title}\"",
                        targetId = discussionId,
                        targetType = "DISCUSSION"
                    )
                )
            }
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

    override suspend fun pinDiscussion(discussionId: String, isPinned: Boolean): Result<Unit> = try {
        db.collection("discussions").document(discussionId).update("isPinned", isPinned).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun lockDiscussion(discussionId: String, isLocked: Boolean): Result<Unit> = try {
        db.collection("discussions").document(discussionId).update("isLocked", isLocked).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- Comments ---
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
        val docRef = db.collection("comments").document()
        val finalComment = comment.copy(id = docRef.id)
        docRef.set(finalComment).await()
        
        // Also update discussion replies / activity
        val discRef = db.collection("discussions").document(comment.discussionId)
        val discSnapshot = discRef.get().await()
        val discussion = discSnapshot.toObject(Discussion::class.java)
        
        if (discussion != null) {
            discRef.update("repliesCount", discussion.repliesCount + 1).await() // increment replies
            incrementContributionScore(comment.authorId, 2)
            
            // Notify discussion author
            if (comment.authorId != discussion.authorId && comment.parentId == null) {
                sendNotification(
                    Notification(
                        recipientId = discussion.authorId,
                        senderId = comment.authorId,
                        senderName = comment.authorName,
                        type = "COMMENT",
                        message = "commented on your post: \"${discussion.title}\"",
                        targetId = comment.discussionId,
                        targetType = "DISCUSSION"
                    )
                )
            }
            
            // Notify parent comment author if reply
            comment.parentId?.let { parentId ->
                val parentDoc = db.collection("comments").document(parentId).get().await()
                val parentComment = parentDoc.toObject(Comment::class.java)
                if (parentComment != null && parentComment.authorId != comment.authorId) {
                    sendNotification(
                        Notification(
                            recipientId = parentComment.authorId,
                            senderId = comment.authorId,
                            senderName = comment.authorName,
                            type = "COMMENT",
                            message = "replied to your comment",
                            targetId = comment.discussionId,
                            targetType = "DISCUSSION"
                        )
                    )
                }
            }
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deleteComment(commentId: String, discussionId: String): Result<Unit> = try {
        db.collection("comments").document(commentId).delete().await()
        dao.deleteCommentById(commentId)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun toggleLikeComment(commentId: String, userId: String): Result<Unit> = try {
        val docRef = db.collection("comments").document(commentId)
        val doc = docRef.get().await()
        val comment = doc.toObject(Comment::class.java)
        if (comment != null) {
            val liked = comment.likedBy.contains(userId)
            val updatedLikes = if (liked) comment.likedBy - userId else comment.likedBy + userId
            val newUpvotes = if (liked) comment.upvotes - 1 else comment.upvotes + 1
            docRef.update("likedBy", updatedLikes, "upvotes", newUpvotes).await()
            incrementReputation(comment.authorId, if (liked) -1 else 1)
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- Lost & Found ---
    override fun getLostFoundItems(): Flow<List<LostFoundItem>> {
        return dao.getAllLostFoundItems().map { list -> list.map { it.toDomain() } }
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
        val docRef = db.collection("lost_found").document()
        val finalItem = item.copy(id = docRef.id)
        docRef.set(finalItem).await()
        incrementContributionScore(item.reporterId, 4)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateLostFoundItem(item: LostFoundItem): Result<Unit> = try {
        db.collection("lost_found").document(item.id).set(item).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deleteLostFoundItem(id: String): Result<Unit> = try {
        db.collection("lost_found").document(id).delete().await()
        dao.deleteLostFoundItemById(id)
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
                Notification(
                    recipientId = item.reporterId,
                    senderId = request.userId,
                    senderName = request.userName,
                    type = "CLAIM",
                    message = "submitted a claim request for your item: \"${item.title}\"",
                    targetId = itemId,
                    targetType = "LOST_FOUND"
                )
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
                    if (req.userId == requesterId) req.copy(status = status) else req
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
                Notification(
                    recipientId = requesterId,
                    senderId = item.reporterId,
                    senderName = item.reporterName,
                    type = "CLAIM",
                    message = "has $status your claim request for: \"${item.title}\"",
                    targetId = itemId,
                    targetType = "LOST_FOUND"
                )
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
        val docRef = db.collection("team_finder").document()
        val finalTeam = team.copy(id = docRef.id, memberIds = listOf(team.leaderId), memberNames = listOf(team.leaderName))
        docRef.set(finalTeam).await()
        incrementContributionScore(team.leaderId, 5)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateTeam(team: Team): Result<Unit> = try {
        db.collection("team_finder").document(team.id).set(team).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deleteTeam(id: String): Result<Unit> = try {
        db.collection("team_finder").document(id).delete().await()
        dao.deleteTeamById(id)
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
                Notification(
                    recipientId = team.leaderId,
                    senderId = application.userId,
                    senderName = application.userName,
                    type = "TEAM_APPLY",
                    message = "applied to join your team: \"${team.projectName}\"",
                    targetId = teamId,
                    targetType = "TEAM"
                )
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
                Notification(
                    recipientId = userId,
                    senderId = team.leaderId,
                    senderName = team.leaderName,
                    type = "TEAM_APPLY",
                    message = "has ${if (approve) "accepted" else "rejected"} your application for \"${team.projectName}\"",
                    targetId = teamId,
                    targetType = "TEAM"
                )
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
        val docRef = db.collection("marketplace").document()
        val finalListing = listing.copy(id = docRef.id)
        docRef.set(finalListing).await()
        incrementContributionScore(listing.sellerId, 3)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateMarketplaceListing(listing: MarketplaceListing): Result<Unit> = try {
        db.collection("marketplace").document(listing.id).set(listing).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deleteMarketplaceListing(id: String): Result<Unit> = try {
        db.collection("marketplace").document(id).delete().await()
        dao.deleteMarketplaceListingById(id)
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
                    Notification(
                        recipientId = listing.sellerId,
                        senderId = userId,
                        senderName = auth.currentUser?.displayName ?: "A student",
                        type = "INTEREST",
                        message = "expressed interest in your item: \"${listing.title}\"",
                        targetId = listingId,
                        targetType = "MARKETPLACE"
                    )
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

    // --- Notifications ---
    override fun getNotifications(userId: String): Flow<List<Notification>> {
        if (notificationsListener == null) {
            notificationsListener = db.collection("notifications")
                .whereEqualTo("recipientId", userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener
                    snapshot?.let { snap ->
                        val list = snap.documents.mapNotNull { doc ->
                            doc.toObject(Notification::class.java)?.copy(id = doc.id)
                        }
                        scope.launch {
                            dao.clearNotifications()
                            dao.upsertNotifications(list.map { it.toEntity() })
                        }
                    }
                }
        }
        return dao.getAllNotifications().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun sendNotification(notification: Notification): Result<Unit> = try {
        val docRef = db.collection("notifications").document()
        val finalNotification = notification.copy(id = docRef.id)
        docRef.set(finalNotification).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun markNotificationRead(notificationId: String): Result<Unit> = try {
        // Optimistically update local DB so badge count decreases instantly
        dao.updateNotificationReadStatus(notificationId)
        db.collection("notifications").document(notificationId).update("isRead", true).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- Reports & Moderation ---
    override fun getReports(): Flow<List<Report>> {
        return dao.getAllReports().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun submitReport(report: Report): Result<Unit> = try {
        val docRef = db.collection("reports").document()
        val finalReport = report.copy(id = docRef.id)
        docRef.set(finalReport).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun handleReport(reportId: String, action: String): Result<Unit> = try {
        val repRef = db.collection("reports").document(reportId)
        val repSnapshot = repRef.get().await()
        val report = repSnapshot.toObject(Report::class.java)
        
        if (report != null) {
            if (action == "DELETE") {
                // Delete the target based on targetType
                when (report.targetType) {
                    "DISCUSSION" -> deleteDiscussion(report.targetId)
                    "COMMENT" -> db.collection("comments").document(report.targetId).delete().await()
                    "LOST_FOUND" -> deleteLostFoundItem(report.targetId)
                    "TEAM" -> deleteTeam(report.targetId)
                    "MARKETPLACE" -> deleteMarketplaceListing(report.targetId)
                }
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
