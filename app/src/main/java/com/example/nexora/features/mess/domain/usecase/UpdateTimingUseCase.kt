package com.example.nexora.features.mess.domain.usecase

import com.example.nexora.features.mess.domain.model.MessTiming
import com.example.nexora.features.mess.domain.repository.MessRepository
import javax.inject.Inject

class UpdateTimingUseCase @Inject constructor(
    private val repository: MessRepository
) {
    suspend operator fun invoke(timing: MessTiming): Result<Unit> {
        return repository.updateTiming(timing)
    }
}
