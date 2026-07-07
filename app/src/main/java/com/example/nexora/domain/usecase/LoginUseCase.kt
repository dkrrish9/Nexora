package com.example.nexora.domain.usecase

import com.example.nexora.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseUser
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<FirebaseUser> {
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(Exception("Email and password must not be empty"))
        }
        return authRepository.login(email.trim(), password)
    }
}
