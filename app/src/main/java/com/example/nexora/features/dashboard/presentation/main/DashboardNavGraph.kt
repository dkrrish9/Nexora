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
    onNavigateToSettings: () -> Unit = {},
    onLogoutSuccess: () -> Unit = {}
) {
    NavHost(
        navController = navController,
        startDestination = BottomNavItem.Home.route
    ) {
        composable(BottomNavItem.Home.route) {
            HomeScreen(onNavigateToSettings = onNavigateToSettings)
        }
        composable(BottomNavItem.Academics.route) {
            PlaceholderScreen(title = BottomNavItem.Academics.title)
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
