package com.example.nexora.core.security

enum class Permission(val code: String, val displayName: String, val category: String) {
    // ── Academic & CR Permissions ──
    VIEW_STUDENT_ROSTER("view_student_roster", "View Student Roster", "Academics"),
    SEARCH_STUDENTS("search_students", "Search Class Students", "Academics"),
    VIEW_CLASS_ATTENDANCE("view_class_attendance", "View Class Attendance Overview", "Academics"),
    MANAGE_CLASS_ANNOUNCEMENTS("manage_class_announcements", "Create/Edit/Pin Announcements", "Academics"),
    MANAGE_ACADEMIC_CALENDAR("manage_academic_calendar", "Manage Notices & Reminders", "Academics"),
    RESOLVE_CLASS_FEEDBACK("resolve_class_feedback", "Manage & Reply Student Feedback", "Academics"),
    VIEW_CLASS_ANALYTICS("view_class_analytics", "View Class Analytics & Engagement", "Academics"),

    // ── Faculty Permissions ──
    MANAGE_SUBJECTS("manage_subjects", "Manage Teaching Subjects", "Faculty"),
    MANAGE_ATTENDANCE("manage_attendance", "Mark & Record Attendance", "Faculty"),
    APPROVE_ATTENDANCE_CORRECTIONS("approve_attendance_corrections", "Approve Attendance Corrections", "Faculty"),
    MANAGE_ASSIGNMENTS("manage_assignments", "Create & Grade Assignments", "Faculty"),
    MANAGE_EXAMS("manage_exams", "Schedule Exams", "Faculty"),
    PUBLISH_GRADES("publish_grades", "Publish Marks & Grades", "Faculty"),
    UPLOAD_FACULTY_NOTES("upload_faculty_notes", "Upload Study Notes & Resources", "Faculty"),
    FACULTY_REPORTS("faculty_reports", "Download Class Reports", "Faculty"),

    // ── Mess Committee Permissions ──
    MANAGE_MESS_MENU("manage_mess_menu", "Update Mess Menu", "Mess"),
    MANAGE_MESS_TIMINGS("manage_mess_timings", "Update Mess Timings", "Mess"),
    MANAGE_MESS_ANNOUNCEMENTS("manage_mess_announcements", "Post Mess Announcements", "Mess"),
    RESOLVE_MESS_COMPLAINTS("resolve_mess_complaints", "Manage Mess Feedback & Complaints", "Mess"),
    VIEW_MESS_ANALYTICS("view_mess_analytics", "View Mess Statistics & Popularity", "Mess"),
    MANAGE_MESS_INVENTORY("manage_mess_inventory", "Manage Mess Inventory", "Mess"),

    // ── Club Coordinator Permissions ──
    MANAGE_CLUB_APPLICATIONS("manage_club_applications", "Manage Membership Applications", "Clubs"),
    MANAGE_CLUB_MEMBERS("manage_club_members", "Assign Roles & Manage Members", "Clubs"),
    MANAGE_CLUB_EVENTS("manage_club_events", "Schedule & Manage Club Events", "Clubs"),
    MANAGE_CLUB_ANNOUNCEMENTS("manage_club_announcements", "Post Club Announcements", "Clubs"),
    MANAGE_WALL_OF_FAME("manage_wall_of_fame", "Manage Club Wall of Fame", "Clubs"),
    ASSIGN_CLUB_TASKS("assign_club_tasks", "Assign Tasks & Attendance", "Clubs"),
    MANAGE_ALL_WINGS("manage_all_wings", "Overall Coordinator Scope", "Clubs"),
    MANAGE_WING_ONLY("manage_wing_only", "Wing Coordinator Scope", "Clubs"),

    // ── Placement Cell Permissions ──
    MANAGE_PLACEMENT_DRIVES("manage_placement_drives", "Manage Placement & Internship Drives", "Placement"),
    MANAGE_COMPANIES("manage_companies", "Manage Recruiters & Companies", "Placement"),
    MANAGE_INTERVIEW_EXP("manage_interview_exp", "Approve & Manage Experiences", "Placement"),
    MANAGE_ELIGIBILITY("manage_eligibility", "Filter Eligible & Placed Students", "Placement"),
    VIEW_PLACEMENT_ANALYTICS("view_placement_analytics", "View Placement Rates & Stats", "Placement"),
    EXPORT_PLACEMENT_REPORTS("export_placement_reports", "Export Placement CSV/PDF Reports", "Placement"),

    // ── Librarian Permissions ──
    MANAGE_BOOKS("manage_books", "Manage Catalog & Books", "Library"),
    ISSUE_RETURN_BOOKS("issue_return_books", "Issue & Return Books", "Library"),
    MANAGE_FINES("manage_fines", "Manage Library Fines", "Library"),
    MANAGE_BOOK_RESERVATIONS("manage_book_reservations", "Handle Book Reservations", "Library"),
    MANAGE_DIGITAL_RESOURCES("manage_digital_resources", "Manage Digital E-Books/Papers", "Library"),
    VIEW_LIBRARY_ANALYTICS("view_library_analytics", "View Issue Trends & Inventory", "Library"),

    // ── Super Admin Permissions ──
    MANAGE_USERS("manage_users", "Create, Suspend & Delete Users", "SuperAdmin"),
    ASSIGN_ROLES("assign_roles", "Assign System Roles & Permissions", "SuperAdmin"),
    VIEW_AUDIT_LOGS("view_audit_logs", "View Complete System Audit Logs", "SuperAdmin"),
    VIEW_SYSTEM_HEALTH("view_system_health", "Monitor Firestore & Cloud Storage", "SuperAdmin"),
    MANAGE_SYSTEM_SETTINGS("manage_system_settings", "Modify Global System Settings", "SuperAdmin"),
    SUPER_ADMIN_ALL("super_admin_all", "Unrestricted Super Admin Privileges", "SuperAdmin");

    companion object {
        fun fromCode(code: String): Permission? {
            return entries.find { it.code.equals(code, ignoreCase = true) || it.name.equals(code, ignoreCase = true) }
        }
    }
}
