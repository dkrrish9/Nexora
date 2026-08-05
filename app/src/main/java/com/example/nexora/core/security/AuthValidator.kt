package com.example.nexora.core.security

import com.example.nexora.data.model.User
import com.google.firebase.auth.FirebaseAuth
import javax.inject.Inject
import javax.inject.Singleton

class SecurityException(message: String) : Exception(message)

@Singleton
class AuthValidator @Inject constructor(
    private val auth: FirebaseAuth
) {
    fun validateAuthenticatedUser(user: User?): Result<Unit> {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            return Result.failure(SecurityException("User is not authenticated. Please log in."))
        }
        if (user == null || user.uid.isBlank()) {
            return Result.failure(SecurityException("User profile document does not exist."))
        }
        if (user.roles.isEmpty()) {
            return Result.failure(SecurityException("User does not have a valid system role."))
        }
        if (user.roles.contains("SUSPENDED") || user.roles.contains("suspended")) {
            return Result.failure(SecurityException("User account is currently suspended."))
        }
        return Result.success(Unit)
    }
}
