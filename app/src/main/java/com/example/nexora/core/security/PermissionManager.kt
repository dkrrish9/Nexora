package com.example.nexora.core.security

import com.example.nexora.data.model.User
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PermissionManager @Inject constructor() {

    fun isCR(user: User?): Boolean {
        return user?.roles?.any { it.equals("cr", ignoreCase = true) } == true
    }

    fun isDeveloper(user: User?): Boolean {
        return user?.roles?.any { it.equals("super_admin", ignoreCase = true) || it.equals("Developer", ignoreCase = true) } == true
    }

    fun isStudent(user: User?): Boolean {
        // By default, every logged-in user has student access.
        return user?.roles?.any { it.equals("student", ignoreCase = true) } == true || user?.roles?.isEmpty() == true
    }

    fun canEditTimetable(user: User?): Boolean {
        return isDeveloper(user) || isCR(user)
    }

    fun canManageAttendance(user: User?): Boolean {
        return isDeveloper(user) || isCR(user)
    }

    fun canUploadAssignments(user: User?): Boolean {
        return isDeveloper(user) || isCR(user)
    }

    fun canUploadResources(user: User?): Boolean {
        return user != null // Allowing all logged-in students to upload
    }

    fun canEditResource(user: User?): Boolean {
        return user != null // Allowing all logged-in students to edit
    }

    fun canDeleteResource(user: User?): Boolean {
        return isDeveloper(user)
    }

    fun isMessCommittee(user: User?): Boolean {
        return isDeveloper(user) || user?.roles?.any { 
            it.equals("MessCommittee", ignoreCase = true) || 
            it.equals("mess_committee", ignoreCase = true) 
        } == true
    }

    fun isClubManager(user: User?): Boolean {
        return isDeveloper(user) || user?.roles?.any {
            it.equals("club_manager", ignoreCase = true) ||
            it.equals("ClubManager", ignoreCase = true) ||
            it.equals("axios_overall_coordinator", ignoreCase = true) ||
            it.equals("cultural_overall_coordinator", ignoreCase = true) ||
            it.startsWith("coordinator_", ignoreCase = true) ||
            it.equals("placement_coordinator", ignoreCase = true) ||
            it.equals("placement_incharge", ignoreCase = true) ||
            it.equals("ecell_coordinator", ignoreCase = true) ||
            it.equals("ecell_core_member", ignoreCase = true)
        } == true
    }
}

