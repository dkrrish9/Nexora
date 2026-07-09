package com.example.nexora.features.resources.domain.usecase

import com.example.nexora.features.resources.domain.model.Resource
import com.example.nexora.features.resources.domain.repository.DownloadRepository
import javax.inject.Inject

class DownloadResourceUseCase @Inject constructor(
    private val repository: DownloadRepository
) {
    suspend operator fun invoke(resource: Resource): Result<Unit> {
        return repository.downloadResource(resource)
    }
}
