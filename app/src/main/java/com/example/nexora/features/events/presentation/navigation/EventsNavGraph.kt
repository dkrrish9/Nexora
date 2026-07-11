package com.example.nexora.features.events.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.nexora.features.events.presentation.admin.EventFormScreen
import com.example.nexora.features.events.presentation.admin.OrganizerDashboardScreen
import com.example.nexora.features.events.presentation.details.EventDetailsScreen
import com.example.nexora.features.events.presentation.student.EventsHomeScreen
import com.example.nexora.features.events.presentation.admin.EventRegistrationsScreen


object EventsRoutes {
    const val GRAPH = "events_graph"
    const val HOME = "events_home"
    const val DETAILS = "events_details/{eventId}"
    const val ORGANIZER_DASHBOARD = "events_organizer_dashboard"
    const val EVENT_FORM = "events_form?eventId={eventId}"

    fun createDetailsRoute(eventId: String) = "events_details/$eventId"
    fun createEditFormRoute(eventId: String) = "events_form?eventId=$eventId"
    const val CREATE_FORM_ROUTE = "events_form"
    const val EVENT_REGISTRATIONS = "events_registrations/{eventId}"
    fun createRegistrationsRoute(eventId: String) = "events_registrations/$eventId"
}

fun NavGraphBuilder.eventsNavGraph(navController: NavHostController) {
    navigation(startDestination = EventsRoutes.HOME, route = EventsRoutes.GRAPH) {
        composable(EventsRoutes.HOME) {
            EventsHomeScreen(
                onNavigateToDetails = { eventId ->
                    navController.navigate(EventsRoutes.createDetailsRoute(eventId))
                }
            )
        }
        
        composable(
            route = EventsRoutes.DETAILS,
            arguments = listOf(navArgument("eventId") { type = NavType.StringType })
        ) {
            EventDetailsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(EventsRoutes.ORGANIZER_DASHBOARD) {
            OrganizerDashboardScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCreateEvent = { navController.navigate(EventsRoutes.CREATE_FORM_ROUTE) },
                onNavigateToEditEvent = { eventId ->
                    navController.navigate(EventsRoutes.createEditFormRoute(eventId))
                },
                onNavigateToRegistrations = { eventId ->
                    navController.navigate(EventsRoutes.createRegistrationsRoute(eventId))
                }
            )
        }

        composable(
            route = EventsRoutes.EVENT_FORM,
            arguments = listOf(navArgument("eventId") { 
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) {
            EventFormScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = EventsRoutes.EVENT_REGISTRATIONS,
            arguments = listOf(navArgument("eventId") { type = NavType.StringType })
        ) {
            EventRegistrationsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
