package com.example.nexora.features.resources.domain.usecase

import com.example.nexora.features.resources.domain.model.Resource
import com.example.nexora.features.resources.domain.repository.DownloadRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDownloadsUseCase @Inject constructor(
    private val repository: DownloadRepository
) {
    operator fun invoke(): Flow<List<Resource>> {
        return repository.observeDownloads()
    }
}
