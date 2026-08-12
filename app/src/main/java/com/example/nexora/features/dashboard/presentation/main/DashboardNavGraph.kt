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
    val reduceAnimations = com.example.nexora.core.theme.LocalReduceAnimations.current
    NavHost(
        navController = navController,
        startDestination = BottomNavItem.Home.route,
        enterTransition = {
            if (reduceAnimations) androidx.compose.animation.EnterTransition.None 
            else androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(300))
        },
        exitTransition = {
            if (reduceAnimations) androidx.compose.animation.ExitTransition.None 
            else androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(300))
        },
        popEnterTransition = {
            if (reduceAnimations) androidx.compose.animation.EnterTransition.None 
            else androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(300))
        },
        popExitTransition = {
            if (reduceAnimations) androidx.compose.animation.ExitTransition.None 
            else androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(300))
        }
    ) {
        composable(BottomNavItem.Home.route) {
            HomeScreen(
                rootNavController = rootNavController,
                innerNavController = navController
            )
        }
        composable(BottomNavItem.Academics.route) {
            com.example.nexora.features.academics.presentation.dashboard.AcademicsDashboardScreen(navController = rootNavController)
        }
        composable(BottomNavItem.Community.route) {
            com.example.nexora.features.community.presentation.home.CommunityHomeScreen(navController = rootNavController)
        }
        composable(BottomNavItem.Resources.route) {
            // We will point this to ResourcesScreen once it's created
            // For now, it will be a placeholder that we replace soon.
            com.example.nexora.features.resources.presentation.resources.ResourcesScreen(navController = rootNavController)
        }
        composable(BottomNavItem.Events.route) {
            com.example.nexora.features.events.presentation.student.EventsHomeScreen(
                onNavigateToDetails = { eventId ->
                    rootNavController.navigate(com.example.nexora.features.events.presentation.navigation.EventsRoutes.createDetailsRoute(eventId))
                },
                onNavigateToOrganizerDashboard = {
                    rootNavController.navigate(com.example.nexora.features.events.presentation.navigation.EventsRoutes.ORGANIZER_DASHBOARD)
                }
            )
        }
        composable(BottomNavItem.Profile.route) {
            com.example.nexora.features.dashboard.presentation.profile.ProfileScreen(
                onLogoutSuccess = onLogoutSuccess,
                onNavigateToEventDetails = { eventId ->
                    rootNavController.navigate(com.example.nexora.features.events.presentation.navigation.EventsRoutes.createDetailsRoute(eventId))
                },
                onNavigateToSettings = {
                    rootNavController.navigate(com.example.nexora.ui.navigation.Routes.SETTINGS)
                }
            )
        }
    }
}
