package com.example.nexora.features.mess.domain.usecase

import com.example.nexora.features.mess.domain.model.Meal
import com.example.nexora.features.mess.domain.repository.MessRepository
import javax.inject.Inject

class ManageMenuUseCase @Inject constructor(
    private val repository: MessRepository
) {
    suspend fun addMeal(meal: Meal): Result<Unit> {
        return repository.addMeal(meal)
    }

    suspend fun updateMeal(meal: Meal): Result<Unit> {
        return repository.updateMeal(meal)
    }

    suspend fun deleteMeal(mealId: String): Result<Unit> {
        return repository.deleteMeal(mealId)
    }
}
