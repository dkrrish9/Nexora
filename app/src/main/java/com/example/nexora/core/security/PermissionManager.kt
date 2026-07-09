package com.example.nexora.core.security

import com.example.nexora.data.model.User
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PermissionManager @Inject constructor() {

    fun isCR(user: User?): Boolean {
        return user?.roles?.contains("CR") == true
    }

    fun isFaculty(user: User?): Boolean {
        return user?.roles?.contains("Faculty") == true
    }
    
    fun isDeveloper(user: User?): Boolean {
        return user?.roles?.contains("Developer") == true
    }

    fun isStudent(user: User?): Boolean {
        // Technically everyone is a student, or if roles is empty/contains student
        return user?.roles?.contains("student") == true
    }

    fun canEditTimetable(user: User?): Boolean {
        return isDeveloper(user) || isCR(user)
    }

    fun canManageAttendance(user: User?): Boolean {
        return isDeveloper(user) || isFaculty(user)
    }

    fun canUploadAssignments(user: User?): Boolean {
        return isDeveloper(user) || isFaculty(user) || isCR(user)
    }

    fun isLibrarian(user: User?): Boolean {
        return user?.roles?.contains("Librarian") == true
    }

    fun canUploadResources(user: User?): Boolean {
        return isDeveloper(user) || isFaculty(user) || isLibrarian(user)
    }

    fun canEditResource(user: User?): Boolean {
        return isDeveloper(user) || isFaculty(user) || isLibrarian(user)
    }

    fun canDeleteResource(user: User?): Boolean {
        return isDeveloper(user) || isFaculty(user) || isLibrarian(user)
    }

    fun isMessCommittee(user: User?): Boolean {
        return isDeveloper(user) || user?.roles?.contains("mess_committee") == true
    }
}
