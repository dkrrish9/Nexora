package com.example.nexora.features.mess.domain.usecase

import com.example.nexora.features.mess.domain.model.Announcement
import com.example.nexora.features.mess.domain.repository.MessRepository
import javax.inject.Inject

class ManageAnnouncementUseCase @Inject constructor(
    private val repository: MessRepository
) {
    suspend fun postAnnouncement(announcement: Announcement): Result<Unit> {
        return repository.postAnnouncement(announcement)
    }

    suspend fun deleteAnnouncement(announcementId: String): Result<Unit> {
        return repository.deleteAnnouncement(announcementId)
    }
}
