package com.example.nexora.features.clubs.domain.repository

import android.net.Uri
import com.example.nexora.features.clubs.domain.model.Club
import com.example.nexora.features.clubs.domain.model.ClubAnnouncement
import com.example.nexora.features.clubs.domain.model.ClubApplication
import com.example.nexora.features.clubs.domain.model.ClubGalleryMedia
import com.example.nexora.features.clubs.domain.model.ClubMember
import com.example.nexora.features.clubs.domain.model.RecruitmentStatus
import com.example.nexora.features.resources.data.remote.CloudinaryUploadResult
import kotlinx.coroutines.flow.Flow

interface ClubsRepository {
    // Sync & Initial Data
    suspend fun checkAndSeedClubsIfNeeded(): Result<Unit>
    suspend fun syncClubs(): Result<Unit>
    
    // Core Club Data
    fun observeClubs(): Flow<List<Club>>
    suspend fun getClubById(clubId: String): Result<Club>
    suspend fun updateClub(club: Club): Result<Unit>
    
    // Join / Leave
    suspend fun joinClub(clubId: String): Result<Unit>
    suspend fun leaveClub(clubId: String): Result<Unit>
    fun observeJoinedClubIds(): Flow<List<String>>

    // Announcements
    fun observeAnnouncementsForClub(clubId: String): Flow<List<ClubAnnouncement>>
    fun observeAnnouncementsForJoinedClubs(): Flow<List<ClubAnnouncement>>
    suspend fun postAnnouncement(announcement: ClubAnnouncement): Result<Unit>

    // Gallery
    fun observeGalleryForClub(clubId: String): Flow<List<ClubGalleryMedia>>
    suspend fun uploadMedia(uri: Uri, clubId: String, isVideo: Boolean): Result<CloudinaryUploadResult>
    suspend fun addGalleryMediaRecord(media: ClubGalleryMedia): Result<Unit>
    suspend fun deleteGalleryMedia(mediaId: String, publicId: String, isVideo: Boolean): Result<Unit>

    // Recruitment & Applications
    suspend fun updateRecruitmentStatus(clubId: String, status: RecruitmentStatus): Result<Unit>
    suspend fun submitApplication(application: ClubApplication): Result<Unit>
    fun observeApplicationsForClub(clubId: String): Flow<List<ClubApplication>>
    suspend fun updateApplicationStatus(applicationId: String, clubId: String, status: com.example.nexora.features.clubs.domain.model.ApplicationStatus): Result<Unit>
    
    // Members
    fun observeClubMembers(clubId: String): Flow<List<ClubMember>>
    suspend fun updateClubMemberRole(memberId: String, clubId: String, role: com.example.nexora.features.clubs.domain.model.ClubRole): Result<Unit>
    suspend fun removeClubMember(memberId: String, clubId: String): Result<Unit>
}
