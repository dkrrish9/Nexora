package com.example.nexora.features.mess.domain.usecase

import com.example.nexora.features.mess.domain.model.Announcement
import com.example.nexora.features.mess.domain.repository.MessRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

import kotlinx.coroutines.flow.map

class ObserveAnnouncementsUseCase @Inject constructor(
    private val repository: MessRepository
) {
    operator fun invoke(): Flow<List<Announcement>> {
        return repository.observeAnnouncements().map { announcements ->
            val currentTime = System.currentTimeMillis()
            announcements.filter { announcement ->
                announcement.expiresAt == null || announcement.expiresAt > currentTime
            }
        }
    }
}
