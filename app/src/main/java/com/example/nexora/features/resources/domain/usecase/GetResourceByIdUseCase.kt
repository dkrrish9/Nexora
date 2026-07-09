package com.example.nexora.features.resources.domain.usecase

import com.example.nexora.features.resources.domain.model.Resource
import com.example.nexora.features.resources.domain.repository.ResourceRepository
import javax.inject.Inject

class GetResourceByIdUseCase @Inject constructor(
    private val repository: ResourceRepository
) {
    suspend operator fun invoke(id: String): Resource? {
        return repository.getResourceById(id)
    }
}
