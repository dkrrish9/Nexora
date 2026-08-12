package com.example.nexora.ui.navigation

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.nexora.ui.auth.ForgotPasswordScreen
import com.example.nexora.ui.auth.LoginScreen
import com.example.nexora.ui.auth.RegisterScreen
import com.example.nexora.ui.auth.SplashScreen
import com.example.nexora.ui.auth.SuccessSplashScreen
import com.example.nexora.ui.onboarding.OnboardingScreen
import com.example.nexora.features.dashboard.presentation.main.DashboardMainScreen
import com.example.nexora.features.academics.presentation.navigation.academicsNavGraph
import com.example.nexora.features.resources.presentation.navigation.resourcesNavGraph
import com.example.nexora.features.mess.navigation.messNavGraph
import com.example.nexora.features.events.presentation.navigation.eventsNavGraph
import com.example.nexora.features.community.presentation.navigation.communityNavGraph
import com.example.nexora.features.notifications.presentation.notifications.NotificationsScreen

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
    const val ONBOARDING = "onboarding"
    const val SUCCESS_SPLASH = "success_splash"
    const val DASHBOARD = "dashboard"
    const val SETTINGS = "settings"
    const val DEVELOPER_DASHBOARD = "developer_dashboard"
    const val CALENDAR = "calendar"
    const val NOTIFICATIONS = "notifications"
    const val UNIVERSAL_SEARCH = "universal_search"
    const val WEATHER = "weather"
}

@Composable
fun NexoraNavGraph(navController: NavHostController, startDestination: String = Routes.DASHBOARD) {
    val reduceAnimations = com.example.nexora.core.theme.LocalReduceAnimations.current
    NavHost(
        navController = navController,
        startDestination = startDestination,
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
        // SPLASH removed entirely because MainActivity handles it

        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
                onNavigateToForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
                onLoginSuccess = { hasProfile ->
                    val dest = if (hasProfile) Routes.DASHBOARD else Routes.ONBOARDING
                    navController.navigate(dest) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onNavigateToLogin = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(Routes.REGISTER) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onOnboardingComplete = {
                    navController.navigate(Routes.SUCCESS_SPLASH) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.SUCCESS_SPLASH) {
            SuccessSplashScreen(
                onNavigateToDashboard = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.SUCCESS_SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.DASHBOARD + "?tab={tab}",
            arguments = listOf(androidx.navigation.navArgument("tab") { defaultValue = "home" })
        ) { backStackEntry ->
            val tab = backStackEntry.arguments?.getString("tab") ?: "home"
            DashboardMainScreen(
                rootNavController = navController,
                initialTab = tab,
                onLogoutSuccess = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0)
                    }
                }
            )
        }

        composable(Routes.DEVELOPER_DASHBOARD) {
            com.example.nexora.features.dashboard.presentation.developer.DeveloperDashboardScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Routes.SETTINGS) {
            val themeViewModel: com.example.nexora.core.theme.ThemeViewModel = androidx.hilt.navigation.compose.hiltViewModel()
            val themeMode by themeViewModel.themeMode.collectAsState()
            
            com.example.nexora.ui.settings.SettingsScreen(
                currentTheme = themeMode,
                onThemeSelected = { themeViewModel.setThemeMode(it) },
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDeveloperDashboard = { navController.navigate(Routes.DEVELOPER_DASHBOARD) }
            )
        }

        composable(Routes.CALENDAR) {
            com.example.nexora.features.calendar.presentation.CalendarScreen(
                onNavigateBack = { navController.popBackStack() },
                navController = navController
            )
        }

        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToRoute = { route -> 
                    try {
                        navController.navigate(route)
                    } catch (e: Exception) {
                        // Ignore invalid route from old notifications
                    }
                }
            )
        }

        composable(Routes.WEATHER) {
            com.example.nexora.features.weather.presentation.WeatherScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Add Academics Nav Graph
        academicsNavGraph(navController)

        // Add Resources Nav Graph
        resourcesNavGraph(navController)
        
        // Add Mess Nav Graph
        messNavGraph(navController)

        // Add Events Nav Graph
        eventsNavGraph(navController)

        // Add Community Nav Graph
        communityNavGraph(navController)

        composable(Routes.UNIVERSAL_SEARCH) {
            com.example.nexora.features.search.presentation.UniversalSearchScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToResult = { route -> 
                    val bottomNavRoutes = listOf("home", "academics", "community", "events", "profile")
                    if (bottomNavRoutes.contains(route)) {
                        navController.navigate(Routes.DASHBOARD + "?tab=$route") {
                            popUpTo(Routes.DASHBOARD) { inclusive = true }
                        }
                    } else {
                        try {
                            navController.navigate(route)
                        } catch (e: Exception) {
                            // Ignore invalid route
                        }
                    }
                }
            )
        }
    }
}
