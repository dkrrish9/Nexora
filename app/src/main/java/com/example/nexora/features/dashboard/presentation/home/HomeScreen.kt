package com.example.nexora.features.dashboard.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexora.features.dashboard.presentation.home.components.AnnouncementsSection
import com.example.nexora.features.dashboard.presentation.home.components.AssignmentsSection
import com.example.nexora.features.dashboard.presentation.home.components.AttendanceSection
import com.example.nexora.features.dashboard.presentation.home.components.ClassesSection
import com.example.nexora.features.dashboard.presentation.home.components.GreetingSection
import com.example.nexora.features.dashboard.presentation.home.components.MessMenuSection
import com.example.nexora.features.dashboard.presentation.home.components.QuickActionsSection
import com.example.nexora.features.dashboard.presentation.home.components.SearchBarSection
import com.example.nexora.features.dashboard.presentation.home.components.UpcomingEventsSection
import com.example.nexora.ui.components.NexoraBackground
import com.example.nexora.ui.navigation.Routes

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    rootNavController: NavHostController? = null,
    innerNavController: NavHostController? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreenContent(
        uiState = uiState,
        onNavigateToRoute = { route ->
            val bottomNavRoutes = listOf("home", "academics", "resources", "events", "profile")
            if (bottomNavRoutes.contains(route)) {
                innerNavController?.navigate(route) {
                    innerNavController.graph.startDestinationRoute?.let { startDest ->
                        popUpTo(startDest) {
                            saveState = true
                        }
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            } else {
                rootNavController?.navigate(route)
            }
        },
        onPostCRAnnouncement = { title, content, targetClass, isUrgent ->
            viewModel.postCRAnnouncement(title, content, targetClass, isUrgent)
        },
        onDeleteCRAnnouncement = { id ->
            viewModel.deleteCRAnnouncement(id)
        }
    )
}

@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    onNavigateToRoute: (String) -> Unit = {},
    onPostCRAnnouncement: (title: String, content: String, targetClass: String, isUrgent: Boolean) -> Unit = { _, _, _, _ -> },
    onDeleteCRAnnouncement: (String) -> Unit = {}
) {
    NexoraBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(24.dp) // Spacing from Figma
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
            item {
                GreetingSection(
                    greeting = uiState.greeting,
                    weatherState = uiState.weather,
                    onWeatherClick = { onNavigateToRoute(com.example.nexora.ui.navigation.Routes.WEATHER) }
                )
            }

            item {
                SearchBarSection(
                    hasImportantBadge = uiState.hasImportantBadge,
                    unreadNotificationsCount = uiState.unreadNotificationsCount,
                    onSearchClick = { onNavigateToRoute(Routes.UNIVERSAL_SEARCH) },
                    onNotificationClick = { onNavigateToRoute("notifications") },
                    onCalendarClick = { onNavigateToRoute(Routes.CALENDAR) }
                )
            }
            
            item {
                QuickActionsSection(onNavigateToRoute = onNavigateToRoute)
            }

            item {
                AnnouncementsSection(
                    state = uiState.announcements,
                    isCR = uiState.isCR,
                    onAnnouncementClick = { route -> onNavigateToRoute(route) },
                    onPostCRAnnouncement = onPostCRAnnouncement,
                    onDeleteCRAnnouncement = onDeleteCRAnnouncement
                )
            }

            item {
                ClassesSection(
                    state = uiState.classes,
                    onViewTimetableClick = { onNavigateToRoute("timetable") }
                )
            }

            item {
                AssignmentsSection(
                    state = uiState.assignments,
                    onSeeAllClick = { onNavigateToRoute("assignments") },
                    onAssignmentClick = { assignmentId ->
                        // In Academics module, there might be a specific route for assignment details. 
                        // For now we'll route to the module. (If a specific route exists, like assignment_details/{id}, update this later)
                        onNavigateToRoute("assignments") 
                    }
                )
            }

            item {
                AttendanceSection(
                    state = uiState.attendance,
                    onViewDetailsClick = { onNavigateToRoute("attendance") }
                )
            }

            item {
                MessMenuSection(
                    state = uiState.messMenu,
                    onFullMenuClick = { onNavigateToRoute("mess_root") }
                )
            }

            item {
                UpcomingEventsSection(
                    state = uiState.events,
                    onSeeAllClick = { onNavigateToRoute("events") }, // events tab
                    onEventClick = { eventId -> 
                        onNavigateToRoute(com.example.nexora.features.events.presentation.navigation.EventsRoutes.createDetailsRoute(eventId))
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
