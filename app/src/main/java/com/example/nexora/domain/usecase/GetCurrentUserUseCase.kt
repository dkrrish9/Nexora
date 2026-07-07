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
        val hasProfile = userRepository.userProfileExists(firebaseUser.uid)
        return Pair(true, hasProfile)
    }
}
