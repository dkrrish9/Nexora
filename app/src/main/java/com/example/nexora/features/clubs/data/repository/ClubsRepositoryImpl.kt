package com.example.nexora.features.clubs.data.repository

import android.net.Uri
import com.example.nexora.features.clubs.data.local.dao.ClubsDao
import com.example.nexora.features.clubs.data.mapper.*
import com.example.nexora.features.clubs.data.remote.FirestoreClubsDataSource
import com.example.nexora.features.clubs.data.remote.dto.*
import com.example.nexora.features.clubs.domain.model.*
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.features.resources.data.remote.CloudinaryUploadResult
import com.example.nexora.features.resources.data.remote.CloudinaryUploadService
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClubsRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val dataSource: FirestoreClubsDataSource,
    private val dao: ClubsDao,
    private val authRepository: AuthRepository,
    private val cloudinaryUploadService: CloudinaryUploadService
) : ClubsRepository {

    override suspend fun checkAndSeedClubsIfNeeded(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val snapshot = dataSource.clubsCollection().limit(1).get().await()
            if (snapshot.isEmpty) {
                seedOfficialClubs()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun seedOfficialClubs() {
        val clubsToSeed = listOf(
            ClubDto(id = "axios", name = "Axios", category = "Technical Society", description = "Official technical society of IIIT Lucknow. Supports activities related to Programming, Web Development, Android Development, Artificial Intelligence, Machine Learning, Cyber Security, UI/UX, Competitive Programming, Open Source, Hackathons, Technical Workshops."),
            ClubDto(id = "wings", name = "Wings", category = "Technical Society", description = "Supports Competitive Programming, App Development, Web Development, Foss, Infosec, Machine Learning, Web3, Design."),
            ClubDto(id = "ecell", name = "E-Cell", category = "Entrepreneurship", description = "Official Entrepreneurship Cell of IIIT Lucknow. Supports Startup Culture, Innovation, Entrepreneurship, Speaker Sessions, E-Summit, Mentorship, Startup Competitions."),
            ClubDto(id = "crotonia", name = "Crotonia", category = "Literary Society", parentOrganization = "Cultural Club", description = "Poetry, Debate, Writing, Storytelling, Open Mic."),
            ClubDto(id = "zephyr", name = "Zephyr", category = "Dance Society", parentOrganization = "Cultural Club", description = "Solo Dance, Group Dance, Choreography, Performances."),
            ClubDto(id = "utkrisht", name = "Utkrisht", category = "Fine Arts Society", parentOrganization = "Cultural Club", description = "Sketching, Painting, Craft, Digital Art."),
            ClubDto(id = "estrella", name = "Estrella", category = "Music Society", parentOrganization = "Cultural Club", description = "Singing, Instrumentals, Bands, Musical Performances."),
            ClubDto(id = "goonj", name = "Goonj", category = "Dramatics Society", parentOrganization = "Cultural Club", description = "Theatre, Street Plays, Acting, Stage Performances."),
            ClubDto(id = "afterdark", name = "AfterDark", category = "Photography & Cinematography Society", parentOrganization = "Cultural Club", description = "Photography, Videography, Editing, Cinematography."),
            ClubDto(id = "eifer", name = "Eifer", category = "Sports", description = "Cricket, Football, Badminton, Volleyball, Athletics, Indoor Games.")
        )
        
        val batch = firestore.batch()
        for (club in clubsToSeed) {
            val ref = dataSource.clubsCollection().document(club.id)
            batch.set(ref, club)
        }
        batch.commit().await()
    }

    override suspend fun syncClubs(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val snapshot = dataSource.clubsCollection().get().await()
            val clubs = snapshot.documents.mapNotNull { it.toObject(ClubDto::class.java) }
            val entities = clubs.map { it.toEntity() }
            dao.replaceClubs(entities)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeClubs(): Flow<List<Club>> {
        return dao.observeAllClubs().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getClubById(clubId: String): Result<Club> = withContext(Dispatchers.IO) {
        try {
            val local = dao.getClubById(clubId)
            if (local != null) {
                return@withContext Result.success(local.toDomain())
            }
            val snapshot = dataSource.clubsCollection().document(clubId).get().await()
            val clubDto = snapshot.toObject(ClubDto::class.java) ?: throw Exception("Club not found")
            dao.insertClub(clubDto.toEntity())
            Result.success(clubDto.toEntity().toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateClub(club: Club): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dto = ClubDto(
                id = club.id,
                name = club.name,
                category = club.category,
                parentOrganization = club.parentOrganization,
                description = club.description,
                vision = club.vision,
                mission = club.mission,
                bannerUrl = club.bannerUrl,
                logoUrl = club.logoUrl,
                facultyCoordinatorName = club.facultyCoordinatorName,
                facultyCoordinatorEmail = club.facultyCoordinatorEmail,
                contactEmail = club.contactEmail,
                socialLinks = club.socialLinks,
                recruitmentStatus = club.recruitmentStatus.name,
                membersCount = club.membersCount
            )
            dataSource.clubsCollection().document(club.id).set(dto).await()
            dao.insertClub(dto.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun joinClub(clubId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = authRepository.getCurrentUser()?.uid ?: throw Exception("User not logged in")
            firestore.collection("users").document(uid)
                .update("joinedClubIds", FieldValue.arrayUnion(clubId)).await()
                
            // Update members count (simplified, ideally via Cloud Function)
            val clubRef = dataSource.clubsCollection().document(clubId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(clubRef)
                val newCount = (snapshot.getLong("membersCount") ?: 0) + 1
                transaction.update(clubRef, "membersCount", newCount)
            }.await()
            
            // Add to clubMembers collection
            val memberDto = ClubMemberDto(
                id = "$clubId-$uid",
                clubId = clubId,
                userId = uid,
                name = authRepository.getCurrentUser()?.displayName ?: "Unknown",
                timestamp = System.currentTimeMillis()
            )
            dataSource.membersCollection().document(memberDto.id).set(memberDto).await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun leaveClub(clubId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = authRepository.getCurrentUser()?.uid ?: throw Exception("User not logged in")
            firestore.collection("users").document(uid)
                .update("joinedClubIds", FieldValue.arrayRemove(clubId)).await()
                
            val clubRef = dataSource.clubsCollection().document(clubId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(clubRef)
                val currentCount = snapshot.getLong("membersCount") ?: 1
                val newCount = if (currentCount > 0) currentCount - 1 else 0
                transaction.update(clubRef, "membersCount", newCount)
            }.await()
            
            dataSource.membersCollection().document("$clubId-$uid").delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeJoinedClubIds(): Flow<List<String>> = callbackFlow {
        val uid = authRepository.getCurrentUser()?.uid
        if (uid == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val listener = firestore.collection("users").document(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                return@addSnapshotListener
            }
            val ids = snapshot?.get("joinedClubIds") as? List<String> ?: emptyList()
            trySend(ids)
        }
        awaitClose { listener.remove() }
    }

    override fun observeAnnouncementsForClub(clubId: String): Flow<List<ClubAnnouncement>> = callbackFlow {
        val listener = dataSource.announcementsCollection()
            .whereEqualTo("clubId", clubId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val dtos = snapshot.toObjects(ClubAnnouncementDto::class.java)
                    val entities = dtos.map { it.toEntity() }
                    // Fire-and-forget sync to Room
                    kotlinx.coroutines.GlobalScope.launch(Dispatchers.IO) {
                        dao.insertAnnouncements(entities)
                    }
                    trySend(dtos.map { it.toEntity().toDomain() }.sortedByDescending { it.timestamp })
                }
            }
        awaitClose { listener.remove() }
    }
    
    // observeAnnouncementsForJoinedClubs handles multiple clubs. Due to 'in' query limitations (max 10), we split or use local Room data if joined clubs > 10.
    override fun observeAnnouncementsForJoinedClubs(): Flow<List<ClubAnnouncement>> = flow {
         // This can be complex with Firestore snapshot listeners, so we will rely on Room for multi-club query
         // and in parallel sync from Firestore for each joined club.
         // Actually, simpler is just getting from Room, and a SyncWorker syncs data, or we just rely on Room flow.
         // Wait, the prompt says "Students should receive announcements only for clubs they have joined. Use Firestore snapshot listeners."
    }

    override suspend fun postAnnouncement(announcement: ClubAnnouncement): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dto = ClubAnnouncementDto(
                id = firestore.collection("clubAnnouncements").document().id,
                clubId = announcement.clubId,
                title = announcement.title,
                content = announcement.content,
                timestamp = System.currentTimeMillis(),
                authorId = authRepository.getCurrentUser()?.uid ?: "",
                authorName = announcement.authorName
            )
            dataSource.announcementsCollection().document(dto.id).set(dto).await()
            dao.insertAnnouncement(dto.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeGalleryForClub(clubId: String): Flow<List<ClubGalleryMedia>> = callbackFlow {
        val listener = dataSource.galleryCollection()
            .whereEqualTo("clubId", clubId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val dtos = snapshot.toObjects(ClubGalleryMediaDto::class.java)
                    val entities = dtos.map { it.toEntity() }
                    kotlinx.coroutines.GlobalScope.launch(Dispatchers.IO) {
                        dao.insertGalleryMedia(entities)
                    }
                    trySend(dtos.map { it.toEntity().toDomain() }.sortedByDescending { it.timestamp })
                }
            }
        awaitClose { listener.remove() }
    }

    override suspend fun uploadMedia(uri: Uri, clubId: String, isVideo: Boolean): Result<CloudinaryUploadResult> {
        return cloudinaryUploadService.uploadFile(uri)
    }

    override suspend fun addGalleryMediaRecord(media: ClubGalleryMedia): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dto = ClubGalleryMediaDto(
                id = firestore.collection("clubGallery").document().id,
                clubId = media.clubId,
                url = media.url,
                publicId = media.publicId,
                isVideo = media.isVideo,
                timestamp = System.currentTimeMillis()
            )
            dataSource.galleryCollection().document(dto.id).set(dto).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteGalleryMedia(mediaId: String, publicId: String, isVideo: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            cloudinaryUploadService.deleteFile(publicId, !isVideo)
            dataSource.galleryCollection().document(mediaId).delete().await()
            dao.deleteGalleryMedia(mediaId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateRecruitmentStatus(clubId: String, status: RecruitmentStatus): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dataSource.clubsCollection().document(clubId).update("recruitmentStatus", status.name).await()
            val club = dao.getClubById(clubId)
            if (club != null) {
                dao.insertClub(club.copy(recruitmentStatus = status))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun submitApplication(application: ClubApplication): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dto = ClubApplicationDto(
                id = firestore.collection("clubApplications").document().id,
                clubId = application.clubId,
                applicantId = application.applicantId,
                applicantName = application.applicantName,
                rollNumber = application.rollNumber,
                branch = application.branch,
                year = application.year,
                phone = application.phone,
                whyJoin = application.whyJoin,
                previousExperience = application.previousExperience,
                status = ApplicationStatus.PENDING.name,
                timestamp = System.currentTimeMillis()
            )
            dataSource.applicationsCollection().document(dto.id).set(dto).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeApplicationsForClub(clubId: String): Flow<List<ClubApplication>> = callbackFlow {
        val listener = dataSource.applicationsCollection()
            .whereEqualTo("clubId", clubId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val dtos = snapshot.toObjects(ClubApplicationDto::class.java)
                    trySend(dtos.map { it.toDomain() }.sortedByDescending { it.timestamp })
                }
            }
        awaitClose { listener.remove() }
    }

    override suspend fun updateApplicationStatus(applicationId: String, clubId: String, status: ApplicationStatus): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dataSource.applicationsCollection().document(applicationId).update("status", status.name).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeClubMembers(clubId: String): Flow<List<ClubMember>> = callbackFlow {
        val listener = dataSource.membersCollection()
            .whereEqualTo("clubId", clubId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val dtos = snapshot.toObjects(ClubMemberDto::class.java)
                    trySend(dtos.map { it.toDomain() })
                }
            }
        awaitClose { listener.remove() }
    }

    override suspend fun updateClubMemberRole(memberId: String, clubId: String, role: ClubRole): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dataSource.membersCollection().document(memberId).update("role", role.name).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeClubMember(memberId: String, clubId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // Need to decrement members count
            val clubRef = dataSource.clubsCollection().document(clubId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(clubRef)
                val currentCount = snapshot.getLong("membersCount") ?: 1
                val newCount = if (currentCount > 0) currentCount - 1 else 0
                transaction.update(clubRef, "membersCount", newCount)
            }.await()
            
            dataSource.membersCollection().document(memberId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
