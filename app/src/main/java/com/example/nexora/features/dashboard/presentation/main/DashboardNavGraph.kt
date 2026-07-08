package com.example.nexora.features.dashboard.presentation.main

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.nexora.features.dashboard.presentation.home.HomeScreen
import com.example.nexora.features.dashboard.presentation.placeholders.PlaceholderScreen

@Composable
fun DashboardNavGraph(
    navController: NavHostController,
    rootNavController: NavHostController,
    onLogoutSuccess: () -> Unit = {}
) {
    NavHost(
        navController = navController,
        startDestination = BottomNavItem.Home.route
    ) {
        composable(BottomNavItem.Home.route) {
            HomeScreen(rootNavController = rootNavController)
        }
        composable(BottomNavItem.Academics.route) {
            com.example.nexora.features.academics.presentation.dashboard.AcademicsDashboardScreen(navController = rootNavController)
        }
        composable(BottomNavItem.Resources.route) {
            PlaceholderScreen(title = BottomNavItem.Resources.title)
        }
        composable(BottomNavItem.Events.route) {
            PlaceholderScreen(title = BottomNavItem.Events.title)
        }
        composable(BottomNavItem.Profile.route) {
            com.example.nexora.features.dashboard.presentation.profile.ProfileScreen(
                onLogoutSuccess = onLogoutSuccess
            )
        }
    }
}
