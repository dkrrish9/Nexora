package com.example.nexora.core.security

import androidx.compose.ui.graphics.Color
import com.example.nexora.data.model.User
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PermissionManager @Inject constructor() {

    fun getUserRoleTypes(user: User?): List<RoleType> {
        if (user == null || user.roles.isEmpty()) {
            return listOf(RoleType.STUDENT)
        }
        val roles = user.roles.map { RoleType.fromString(it) }.distinct()
        return if (roles.isEmpty()) listOf(RoleType.STUDENT) else roles
    }

    fun getPermissionsForUser(user: User?): Set<Permission> {
        val roleTypes = getUserRoleTypes(user)
        val permissions = mutableSetOf<Permission>()
        for (role in roleTypes) {
            permissions.addAll(RoleDefinition.getDefaultPermissionsForRole(role))
        }
        return permissions
    }

    fun hasPermission(user: User?, permission: Permission): Boolean {
        if (user == null) return false
        val userRoles = getUserRoleTypes(user)
        if (userRoles.contains(RoleType.SUPER_ADMIN)) return true
        val userPermissions = getPermissionsForUser(user)
        return userPermissions.contains(permission)
    }

    fun isCR(user: User?): Boolean {
        val roles = getUserRoleTypes(user)
        return roles.contains(RoleType.CR) || 
               roles.contains(RoleType.EVENT_MANAGER) || 
               roles.contains(RoleType.SENIOR_EVENT_MANAGER) || 
               isDeveloper(user)
    }

    fun isDeveloper(user: User?): Boolean {
        return getUserRoleTypes(user).contains(RoleType.SUPER_ADMIN)
    }

    fun isFaculty(user: User?): Boolean {
        return getUserRoleTypes(user).contains(RoleType.FACULTY) || isDeveloper(user)
    }

    fun isStudent(user: User?): Boolean {
        return user != null
    }

    fun isMessCommittee(user: User?): Boolean {
        return getUserRoleTypes(user).contains(RoleType.MESS_COMMITTEE) || isDeveloper(user)
    }

    fun isEventManager(user: User?): Boolean {
        return getUserRoleTypes(user).contains(RoleType.EVENT_MANAGER) || getUserRoleTypes(user).contains(RoleType.SENIOR_EVENT_MANAGER) || isDeveloper(user)
    }

    fun isSeniorEventManager(user: User?): Boolean {
        return getUserRoleTypes(user).contains(RoleType.SENIOR_EVENT_MANAGER) || isDeveloper(user)
    }

    fun isPlacementCell(user: User?): Boolean {
        return getUserRoleTypes(user).contains(RoleType.PLACEMENT_CELL) || isDeveloper(user)
    }

    fun isLibrarian(user: User?): Boolean {
        return getUserRoleTypes(user).contains(RoleType.LIBRARIAN) || isDeveloper(user)
    }

    fun canEditTimetable(user: User?): Boolean {
        return hasPermission(user, Permission.MANAGE_ACADEMIC_CALENDAR) || isFaculty(user) || isDeveloper(user)
    }

    fun canManageAttendance(user: User?): Boolean {
        return hasPermission(user, Permission.MANAGE_ATTENDANCE) || isCR(user) || isDeveloper(user)
    }

    fun canUploadAssignments(user: User?): Boolean {
        return hasPermission(user, Permission.MANAGE_ASSIGNMENTS) || isCR(user) || isDeveloper(user)
    }

    fun canUploadResources(user: User?): Boolean {
        return user != null
    }

    fun canEditResource(user: User?): Boolean {
        return user != null
    }

    fun canDeleteResource(user: User?): Boolean {
        return isDeveloper(user) || isFaculty(user)
    }

    fun getAccentColorForRole(roleType: RoleType): Color {
        return roleType.defaultAccentColor
    }
}
