package com.example.nexora.ui.navigation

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
import com.example.nexora.features.clubs.presentation.navigation.clubsNavGraph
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
}

@Composable
fun NexoraNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToOnboarding = {
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToDashboard = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
                onNavigateToForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
                onLoginSuccess = {
                    navController.navigate(Routes.SPLASH) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onNavigateToLogin = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate(Routes.SPLASH) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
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

        composable(Routes.DASHBOARD) {
            DashboardMainScreen(
                rootNavController = navController,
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
                onNavigateBack = { navController.popBackStack() }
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

        // Add Academics Nav Graph
        academicsNavGraph(navController)

        // Add Resources Nav Graph
        resourcesNavGraph(navController)
        
        // Add Mess Nav Graph
        messNavGraph(navController)

        // Add Events Nav Graph
        eventsNavGraph(navController)

        // Add Clubs Nav Graph
        clubsNavGraph(navController)

        // Add Community Nav Graph
        communityNavGraph(navController)

        composable(Routes.UNIVERSAL_SEARCH) {
            com.example.nexora.features.search.presentation.UniversalSearchScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToResult = { route -> 
                    try {
                        navController.navigate(route)
                    } catch (e: Exception) {
                        // Ignore invalid route
                    }
                }
            )
        }
    }
}
