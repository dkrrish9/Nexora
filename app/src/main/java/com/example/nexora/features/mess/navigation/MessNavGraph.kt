package com.example.nexora.features.mess.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation

object MessRoutes {
    const val MESS_ROOT = "mess_root"
    const val DASHBOARD = "mess_dashboard"
    const val WEEKLY_MENU = "mess_weekly_menu"

    const val TIMINGS = "mess_timings"
    const val FEEDBACK = "mess_feedback"
    const val COMMITTEE_DASHBOARD = "mess_committee_dashboard"
    const val MENU_MANAGEMENT = "mess_menu_management"
    const val MANAGE_TIMINGS = "mess_manage_timings"
    const val MANAGE_ANNOUNCEMENTS = "mess_manage_announcements"
    const val MY_FEEDBACK = "mess_my_feedback"
    const val COMMITTEE_FEEDBACK = "mess_committee_feedback"
    const val ROLE_REQUESTS = "mess_role_requests"
}

fun NavGraphBuilder.messNavGraph(navController: NavHostController) {
    navigation(
        startDestination = MessRoutes.DASHBOARD,
        route = MessRoutes.MESS_ROOT
    ) {
        composable(MessRoutes.DASHBOARD) {
            com.example.nexora.features.mess.presentation.student.dashboard.MessDashboardScreen(
                onNavigateToWeekly = { navController.navigate(MessRoutes.WEEKLY_MENU) },

                onNavigateToTimings = { navController.navigate(MessRoutes.TIMINGS) },
                onNavigateToMyFeedback = { navController.navigate(MessRoutes.MY_FEEDBACK) },
                onNavigateToSubmitFeedback = { navController.navigate(MessRoutes.FEEDBACK) },
                onNavigateToCommittee = { navController.navigate(MessRoutes.COMMITTEE_DASHBOARD) }
            )
        }
        composable(MessRoutes.WEEKLY_MENU) {
            com.example.nexora.features.mess.presentation.student.weekly.WeeklyMenuScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(MessRoutes.TIMINGS) {
            com.example.nexora.features.mess.presentation.student.timings.MessTimingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(MessRoutes.FEEDBACK) {
            com.example.nexora.features.mess.presentation.student.feedback.FeedbackScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(MessRoutes.COMMITTEE_DASHBOARD) {
            com.example.nexora.features.mess.presentation.committee.CommitteeDashboardScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToMenuEditor = { navController.navigate(MessRoutes.MENU_MANAGEMENT) },
                onNavigateToManageTimings = { navController.navigate(MessRoutes.MANAGE_TIMINGS) },
                onNavigateToManageAnnouncements = { navController.navigate(MessRoutes.MANAGE_ANNOUNCEMENTS) },
                onNavigateToFeedbackDashboard = { navController.navigate(MessRoutes.COMMITTEE_FEEDBACK) },
                onNavigateToRoleRequests = { navController.navigate(MessRoutes.ROLE_REQUESTS) }
            )
        }
        composable(MessRoutes.MENU_MANAGEMENT) {
            com.example.nexora.features.mess.presentation.committee.management.MenuManagementScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(MessRoutes.MANAGE_TIMINGS) {
            com.example.nexora.features.mess.presentation.committee.timings.ManageTimingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(MessRoutes.MANAGE_ANNOUNCEMENTS) {
            com.example.nexora.features.mess.presentation.committee.announcements.ManageAnnouncementsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(MessRoutes.MY_FEEDBACK) {
            com.example.nexora.features.mess.presentation.student.feedback.MyFeedbackScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(MessRoutes.COMMITTEE_FEEDBACK) {
            com.example.nexora.features.mess.presentation.committee.feedback.CommitteeFeedbackDashboardScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(MessRoutes.ROLE_REQUESTS) {
            com.example.nexora.features.mess.presentation.committee.MessRoleRequestsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
