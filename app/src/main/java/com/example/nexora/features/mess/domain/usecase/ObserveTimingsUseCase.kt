package com.example.nexora.features.mess.domain.usecase

import com.example.nexora.features.mess.domain.model.MessTiming
import com.example.nexora.features.mess.domain.repository.MessRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveTimingsUseCase @Inject constructor(
    private val repository: MessRepository
) {
    operator fun invoke(): Flow<List<MessTiming>> {
        return repository.observeTimings()
    }
}
