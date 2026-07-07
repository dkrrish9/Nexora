package com.example.nexora.domain.usecase

import com.example.nexora.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class LoginWithGoogleUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(idToken: String): Result<FirebaseUser> {
        val result = authRepository.loginWithGoogle(idToken)
        
        // After successful login, verify the email domain
        result.onSuccess { user ->
            val email = user.email ?: ""
            if (!email.endsWith("@iiitl.ac.in")) {
                try {
                    // Delete the user from Firebase Auth so it doesn't leave a dangling invalid account
                    user.delete().await()
                } catch (e: Exception) {
                    // If deletion fails, at least log them out
                    authRepository.logout()
                }
                return Result.failure(Exception("Only @iiitl.ac.in emails are allowed. Please use your college email."))
            }
        }
        
        return result
    }
}
