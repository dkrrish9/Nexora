package com.example.nexora.features.mess.domain.usecase

import com.example.nexora.features.mess.domain.model.DayOfWeek
import com.example.nexora.features.mess.domain.model.Meal
import com.example.nexora.features.mess.domain.repository.MessRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveTodayMenuUseCase @Inject constructor(
    private val repository: MessRepository
) {
    operator fun invoke(day: DayOfWeek): Flow<List<Meal>> {
        return repository.observeMenuByDay(day)
    }
}
