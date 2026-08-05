package com.example.nexora.core.security

import com.example.nexora.data.model.User
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RepositoryValidator @Inject constructor(
    private val authValidator: AuthValidator,
    private val permissionManager: PermissionManager,
    private val roleValidator: RoleValidator
) {
    fun validateWriteOperation(
        user: User?,
        permission: Permission? = null,
        requiredRole: RoleType? = null
    ): Result<Unit> {
        val authResult = authValidator.validateAuthenticatedUser(user)
        if (authResult.isFailure) return authResult

        if (permission != null && !permissionManager.hasPermission(user, permission)) {
            return Result.failure(SecurityException("Unauthorized: User '${user?.name}' lacks required permission '${permission.displayName}'."))
        }

        if (requiredRole != null) {
            val roleResult = roleValidator.validateDomainAccess(user, requiredRole)
            if (roleResult.isFailure) return roleResult
        }

        return Result.success(Unit)
    }
}
