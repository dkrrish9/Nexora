package com.example.nexora.domain.usecase

import com.example.nexora.data.model.User
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.data.repository.UserRepository
import javax.inject.Inject

class GetLoggedInUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(): User? {
        val firebaseUser = authRepository.getCurrentUser() ?: return null
        return userRepository.getUser(firebaseUser.uid)
    }
}
