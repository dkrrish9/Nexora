package com.example.nexora.features.resources.domain.usecase

import com.example.nexora.features.resources.domain.repository.ResourceRepository
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: ResourceRepository
) {
    suspend operator fun invoke(id: String, isFavorite: Boolean): Result<Unit> {
        return repository.toggleFavorite(id, isFavorite)
    }
}
