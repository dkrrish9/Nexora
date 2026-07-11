package com.example.nexora.features.clubs.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.nexora.features.clubs.data.local.entities.ClubAnnouncementEntity
import com.example.nexora.features.clubs.data.local.entities.ClubEntity
import com.example.nexora.features.clubs.data.local.entities.ClubGalleryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClubsDao {

    // Clubs
    @Query("SELECT * FROM clubs ORDER BY category, name")
    fun observeAllClubs(): Flow<List<ClubEntity>>

    @Query("SELECT * FROM clubs WHERE id = :clubId")
    suspend fun getClubById(clubId: String): ClubEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClubs(clubs: List<ClubEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClub(club: ClubEntity)

    @Query("DELETE FROM clubs")
    suspend fun clearAllClubs()

    // Announcements
    @Query("SELECT * FROM club_announcements WHERE clubId = :clubId ORDER BY timestamp DESC")
    fun observeAnnouncementsForClub(clubId: String): Flow<List<ClubAnnouncementEntity>>

    @Query("SELECT * FROM club_announcements WHERE clubId IN (:clubIds) ORDER BY timestamp DESC")
    fun observeAnnouncementsForClubs(clubIds: List<String>): Flow<List<ClubAnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncements(announcements: List<ClubAnnouncementEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: ClubAnnouncementEntity)

    @Query("DELETE FROM club_announcements WHERE clubId = :clubId")
    suspend fun deleteAnnouncementsForClub(clubId: String)

    // Gallery
    @Query("SELECT * FROM club_gallery WHERE clubId = :clubId ORDER BY timestamp DESC")
    fun observeGalleryForClub(clubId: String): Flow<List<ClubGalleryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGalleryMedia(media: List<ClubGalleryEntity>)

    @Query("DELETE FROM club_gallery WHERE id = :mediaId")
    suspend fun deleteGalleryMedia(mediaId: String)

    @Transaction
    suspend fun replaceClubs(clubs: List<ClubEntity>) {
        clearAllClubs()
        insertClubs(clubs)
    }
}
