package com.example.nexora.features.resources.domain.usecase

import com.example.nexora.features.resources.domain.repository.ResourceRepository
import javax.inject.Inject

class DeleteResourceUseCase @Inject constructor(
    private val repository: ResourceRepository
) {
    suspend operator fun invoke(id: String): Result<Unit> {
        return repository.deleteResource(id)
    }
}
