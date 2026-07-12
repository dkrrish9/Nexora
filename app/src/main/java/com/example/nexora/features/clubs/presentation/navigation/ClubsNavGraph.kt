package com.example.nexora.features.clubs.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.nexora.features.clubs.presentation.list.ClubsListScreen
import com.example.nexora.features.clubs.presentation.details.OrganizationDetailScreen
import com.example.nexora.features.clubs.presentation.details.ChildOrgDetailScreen
import com.example.nexora.features.clubs.presentation.recruitment.ApplyToWingScreen
import com.example.nexora.features.clubs.presentation.manager.CoordinatorDashboardScreen

fun NavGraphBuilder.clubsNavGraph(navController: NavHostController) {
    navigation(startDestination = "clubs_list", route = "clubs_graph") {
        composable("clubs_list") {
            ClubsListScreen(
                onBackClick = { navController.popBackStack() },
                onOrganizationClick = { orgId ->
                    navController.navigate("organization_detail/$orgId")
                }
            )
        }

        composable(
            route = "organization_detail/{orgId}",
            arguments = listOf(navArgument("orgId") { type = NavType.StringType })
        ) {
            OrganizationDetailScreen(
                onBackClick = { navController.popBackStack() },
                onChildClick = { childId ->
                    navController.navigate("child_org_detail/$childId")
                },
                onManageClick = { parentId, childId ->
                    navController.navigate("coordinator_dashboard/$parentId/$childId")
                }
            )
        }

        composable(
            route = "child_org_detail/{childId}",
            arguments = listOf(navArgument("childId") { type = NavType.StringType })
        ) {
            ChildOrgDetailScreen(
                onBackClick = { navController.popBackStack() },
                onApplyClick = { parentId, childId ->
                    navController.navigate("apply_to_wing/$parentId/$childId")
                },
                onManageClick = { parentId, childId ->
                    navController.navigate("coordinator_dashboard/$parentId/$childId")
                }
            )
        }

        composable(
            route = "apply_to_wing/{orgId}/{childOrgId}",
            arguments = listOf(
                navArgument("orgId") { type = NavType.StringType },
                navArgument("childOrgId") { type = NavType.StringType }
            )
        ) {
            ApplyToWingScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "coordinator_dashboard/{orgId}/{childOrgId}",
            arguments = listOf(
                navArgument("orgId") { type = NavType.StringType },
                navArgument("childOrgId") { type = NavType.StringType }
            )
        ) {
            CoordinatorDashboardScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
