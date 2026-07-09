package com.example.nexora.features.mess.domain.usecase

import com.example.nexora.features.mess.domain.model.Feedback
import com.example.nexora.features.mess.domain.repository.MessRepository
import javax.inject.Inject

class SubmitFeedbackUseCase @Inject constructor(
    private val repository: MessRepository
) {
    suspend operator fun invoke(feedback: Feedback): Result<Unit> {
        return repository.submitFeedback(feedback)
    }
}
