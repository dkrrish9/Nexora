package com.example.nexora.domain.usecase

import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.data.repository.UserRepository
import javax.inject.Inject

/**
 * Returns a pair of (isLoggedIn, hasProfile).
 * Used by SplashScreen to determine where to navigate.
 */
class GetCurrentUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(): Pair<Boolean, Boolean> {
        val firebaseUser = authRepository.getCurrentUser()
            ?: return Pair(false, false)
        val hasProfile = try {
            kotlinx.coroutines.withTimeoutOrNull(3000L) {
                userRepository.userProfileExists(firebaseUser.uid)
            } ?: false
        } catch (e: Exception) {
            false
        }
        return Pair(true, hasProfile)
    }
}
