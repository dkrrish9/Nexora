package com.example.nexora.core.security

import androidx.compose.ui.graphics.Color

enum class RoleType(
    val roleId: String,
    val displayName: String,
    val defaultAccentColor: Color,
    val description: String
) {
    STUDENT("student", "Student", Color(0xFF3F51B5), "Standard student access"),
    CR("cr", "Class Representative", Color(0xFF10B981), "Class Representative leadership dashboard"),
    FACULTY("faculty", "Faculty", Color(0xFF6366F1), "Faculty & teaching staff management"),
    MESS_COMMITTEE("mess_committee", "Mess Committee", Color(0xFFAF8F00), "Mess operations & student feedback"),
    CLUB_COORDINATOR("club_coordinator", "Club Coordinator", Color(0xFF8B5CF6), "Society & Wing leadership"),
    PLACEMENT_CELL("placement_cell", "Placement Cell", Color(0xFF0284C7), "Campus recruitment & statistics"),
    LIBRARIAN("librarian", "Librarian", Color(0xFF0D9488), "Library catalog & circulation management"),
    SUPER_ADMIN("super_admin", "Super Admin", Color(0xFFDC2626), "Complete system authority & audit logs");

    companion object {
        fun fromString(str: String): RoleType {
            val normalized = str.lowercase().replace(" ", "_").replace("-", "_")
            return when {
                normalized.contains("super_admin") || normalized.contains("developer") || normalized == "admin" -> SUPER_ADMIN
                normalized.contains("cr") || normalized.contains("class_rep") -> CR
                normalized.contains("faculty") || normalized.contains("teacher") || normalized.contains("prof") -> FACULTY
                normalized.contains("mess") -> MESS_COMMITTEE
                normalized.contains("placement") -> PLACEMENT_CELL
                normalized.contains("lib") -> LIBRARIAN
                normalized.contains("club") || normalized.contains("coordinator") || normalized.contains("society") || normalized.contains("wing") -> CLUB_COORDINATOR
                else -> STUDENT
            }
        }
    }
}

data class RoleDefinition(
    val roleId: String = "",
    val displayName: String = "",
    val permissions: Set<Permission> = emptySet(),
    val isCustom: Boolean = false
) {
    companion object {
        fun getDefaultPermissionsForRole(roleType: RoleType): Set<Permission> {
            return when (roleType) {
                RoleType.STUDENT -> emptySet()

                RoleType.CR -> setOf(
                    Permission.VIEW_STUDENT_ROSTER,
                    Permission.SEARCH_STUDENTS,
                    Permission.VIEW_CLASS_ATTENDANCE,
                    Permission.MANAGE_CLASS_ANNOUNCEMENTS,
                    Permission.MANAGE_ACADEMIC_CALENDAR,
                    Permission.RESOLVE_CLASS_FEEDBACK,
                    Permission.VIEW_CLASS_ANALYTICS
                )

                RoleType.FACULTY -> setOf(
                    Permission.MANAGE_SUBJECTS,
                    Permission.MANAGE_ATTENDANCE,
                    Permission.APPROVE_ATTENDANCE_CORRECTIONS,
                    Permission.MANAGE_ASSIGNMENTS,
                    Permission.MANAGE_EXAMS,
                    Permission.PUBLISH_GRADES,
                    Permission.UPLOAD_FACULTY_NOTES,
                    Permission.FACULTY_REPORTS,
                    Permission.VIEW_CLASS_ANALYTICS
                )

                RoleType.MESS_COMMITTEE -> setOf(
                    Permission.MANAGE_MESS_MENU,
                    Permission.MANAGE_MESS_TIMINGS,
                    Permission.MANAGE_MESS_ANNOUNCEMENTS,
                    Permission.RESOLVE_MESS_COMPLAINTS,
                    Permission.VIEW_MESS_ANALYTICS,
                    Permission.MANAGE_MESS_INVENTORY
                )

                RoleType.CLUB_COORDINATOR -> setOf(
                    Permission.MANAGE_CLUB_APPLICATIONS,
                    Permission.MANAGE_CLUB_MEMBERS,
                    Permission.MANAGE_CLUB_EVENTS,
                    Permission.MANAGE_CLUB_ANNOUNCEMENTS,
                    Permission.MANAGE_WALL_OF_FAME,
                    Permission.ASSIGN_CLUB_TASKS,
                    Permission.MANAGE_WING_ONLY,
                    Permission.MANAGE_ALL_WINGS
                )

                RoleType.PLACEMENT_CELL -> setOf(
                    Permission.MANAGE_PLACEMENT_DRIVES,
                    Permission.MANAGE_COMPANIES,
                    Permission.MANAGE_INTERVIEW_EXP,
                    Permission.MANAGE_ELIGIBILITY,
                    Permission.VIEW_PLACEMENT_ANALYTICS,
                    Permission.EXPORT_PLACEMENT_REPORTS
                )

                RoleType.LIBRARIAN -> setOf(
                    Permission.MANAGE_BOOKS,
                    Permission.ISSUE_RETURN_BOOKS,
                    Permission.MANAGE_FINES,
                    Permission.MANAGE_BOOK_RESERVATIONS,
                    Permission.MANAGE_DIGITAL_RESOURCES,
                    Permission.VIEW_LIBRARY_ANALYTICS
                )

                RoleType.SUPER_ADMIN -> Permission.entries.toSet()
            }
        }
    }
}
