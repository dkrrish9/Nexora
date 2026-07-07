package com.example.nexora.domain.usecase

import com.example.nexora.data.repository.AuthRepository
import javax.inject.Inject

class ForgotPasswordUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String): Result<Unit> {
        if (email.isBlank()) {
            return Result.failure(Exception("Please enter your email address"))
        }
        return authRepository.sendPasswordReset(email.trim())
    }
}
