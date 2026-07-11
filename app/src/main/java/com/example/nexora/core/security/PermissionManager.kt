package com.example.nexora.core.security

import com.example.nexora.data.model.User
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PermissionManager @Inject constructor() {

    fun isCR(user: User?): Boolean {
        return user?.roles?.contains("CR") == true
    }

    fun isDeveloper(user: User?): Boolean {
        return user?.roles?.contains("Developer") == true
    }

    fun isStudent(user: User?): Boolean {
        // Technically everyone is a student, or if roles is empty/contains student
        return user?.roles?.contains("Student") == true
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
            it.equals("ClubManager", ignoreCase = true)
        } == true
    }
}
