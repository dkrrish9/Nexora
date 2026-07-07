package com.example.nexora.domain.usecase

import com.example.nexora.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseUser
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String, confirmPassword: String): Result<FirebaseUser> {
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(Exception("Email and password must not be empty"))
        }
        if (!email.trim().endsWith("@iiitl.ac.in")) {
            return Result.failure(Exception("Only @iiitl.ac.in emails are allowed"))
        }
        if (password != confirmPassword) {
            return Result.failure(Exception("Passwords do not match"))
        }
        if (password.length < 6) {
            return Result.failure(Exception("Password must be at least 6 characters"))
        }
        return authRepository.register(email.trim(), password)
    }
}
