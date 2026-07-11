package com.example.nexora.features.clubs.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.nexora.features.clubs.presentation.details.ClubDetailsScreen
import com.example.nexora.features.clubs.presentation.list.ClubsListScreen
import com.example.nexora.features.clubs.presentation.manager.ClubManagerDashboardScreen
import com.example.nexora.features.clubs.presentation.recruitment.ClubApplicationScreen

object ClubsRoutes {
    const val CLUBS_LIST = "clubs_list"
    const val CLUB_DETAILS = "club_details/{clubId}"
    const val CLUB_MANAGER = "club_manager/{clubId}"
    const val CLUB_APPLICATION = "club_application/{clubId}"
    
    fun getClubDetailsRoute(clubId: String) = "club_details/$clubId"
    fun getClubManagerRoute(clubId: String) = "club_manager/$clubId"
    fun getClubApplicationRoute(clubId: String) = "club_application/$clubId"
}

fun NavGraphBuilder.clubsNavGraph(navController: NavHostController) {
    composable(ClubsRoutes.CLUBS_LIST) {
        ClubsListScreen(
            onClubClick = { clubId ->
                navController.navigate(ClubsRoutes.getClubDetailsRoute(clubId))
            }
        )
    }

    composable(ClubsRoutes.CLUB_DETAILS) {
        ClubDetailsScreen(
            onBackClick = { navController.popBackStack() },
            onManageClick = { clubId ->
                navController.navigate(ClubsRoutes.getClubManagerRoute(clubId))
            }
        )
    }

    composable(ClubsRoutes.CLUB_MANAGER) {
        ClubManagerDashboardScreen(
            onBackClick = { navController.popBackStack() }
        )
    }

    composable(ClubsRoutes.CLUB_APPLICATION) {
        ClubApplicationScreen(
            onBackClick = { navController.popBackStack() },
            onSuccess = { navController.popBackStack() }
        )
    }
}
