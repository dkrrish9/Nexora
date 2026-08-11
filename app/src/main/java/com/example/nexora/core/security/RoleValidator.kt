package com.example.nexora.core.security

import com.example.nexora.data.model.User
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoleValidator @Inject constructor(
    private val permissionManager: PermissionManager
) {

    fun validateWingScope(user: User?, targetWingId: String, assignedWingId: String?): Result<Unit> {
        if (permissionManager.isDeveloper(user)) return Result.success(Unit)
        if (permissionManager.isSeniorEventManager(user)) return Result.success(Unit)
        
        if (assignedWingId.isNullOrBlank() || assignedWingId != targetWingId) {
            return Result.failure(SecurityException("Unauthorized: Wing Coordinators can only manage their assigned wing ($assignedWingId). Target wing: $targetWingId"))
        }
        return Result.success(Unit)
    }

    fun validateDomainAccess(user: User?, requiredDomainRole: RoleType): Result<Unit> {
        if (permissionManager.isDeveloper(user)) return Result.success(Unit)
        val userRoles = permissionManager.getUserRoleTypes(user)
        if (!userRoles.contains(requiredDomainRole)) {
            return Result.failure(SecurityException("Unauthorized operation: User lacks required role '${requiredDomainRole.displayName}'."))
        }
        return Result.success(Unit)
    }

    fun validateSuperAdmin(user: User?): Result<Unit> {
        if (!permissionManager.isDeveloper(user)) {
            return Result.failure(SecurityException("Access Denied: Action requires Super Admin authority."))
        }
        return Result.success(Unit)
    }
}
