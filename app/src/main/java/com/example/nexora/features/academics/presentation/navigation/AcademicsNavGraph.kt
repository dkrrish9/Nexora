package com.example.nexora.features.academics.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.nexora.features.academics.presentation.assignments.AssignmentsScreen
import com.example.nexora.features.academics.presentation.attendance.AttendanceScreen
import com.example.nexora.features.academics.presentation.attendance.MarkAttendanceScreen
import com.example.nexora.features.academics.presentation.cgpa.CgpaScreen
import com.example.nexora.features.academics.presentation.examschedule.ExamScheduleScreen
import com.example.nexora.features.academics.presentation.subjects.SubjectsScreen
import com.example.nexora.features.academics.presentation.timetable.TimetableScreen

object AcademicsDestinations {
    const val ACADEMICS_ROUTE = "academics_route"
    
    const val TIMETABLE = "timetable"
    const val ATTENDANCE = "attendance"
    const val MARK_ATTENDANCE = "mark_attendance"
    const val ASSIGNMENTS = "assignments"
    const val SUBJECTS = "subjects"
    const val CGPA = "cgpa"
    const val EXAMS = "exams"
    const val RESOURCES = "resources_root"
}

fun NavGraphBuilder.academicsNavGraph(navController: NavController) {
    navigation(
        startDestination = AcademicsDestinations.TIMETABLE, // Default starting point if someone navigates to ACADEMICS_ROUTE
        route = AcademicsDestinations.ACADEMICS_ROUTE
    ) {
        composable(AcademicsDestinations.TIMETABLE) {
            TimetableScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(AcademicsDestinations.ATTENDANCE) {
            AttendanceScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToMarkAttendance = { navController.navigate(AcademicsDestinations.MARK_ATTENDANCE) }
            )
        }
        composable(AcademicsDestinations.MARK_ATTENDANCE) {
            MarkAttendanceScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(AcademicsDestinations.ASSIGNMENTS) {
            AssignmentsScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(AcademicsDestinations.SUBJECTS) {
            SubjectsScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(AcademicsDestinations.CGPA) {
            CgpaScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(AcademicsDestinations.EXAMS) {
            ExamScheduleScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(AcademicsDestinations.RESOURCES) {
            com.example.nexora.features.resources.presentation.resources.ResourcesScreen(navController = navController)
        }
    }
}
