package com.example.nexora.features.dashboard.presentation.home

import kotlinx.collections.immutable.persistentListOf

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.dashboard.presentation.components.LoadingPlaceholder
import com.example.nexora.features.dashboard.presentation.home.components.AnnouncementsSection
import com.example.nexora.features.dashboard.presentation.home.components.AssignmentsSection
import com.example.nexora.features.dashboard.presentation.home.components.AttendanceSection
import com.example.nexora.features.dashboard.presentation.home.components.ClassesSection
import com.example.nexora.features.dashboard.presentation.home.components.GreetingSection
import com.example.nexora.features.dashboard.presentation.home.components.MessMenuSection
import com.example.nexora.features.dashboard.presentation.home.components.QuickActionsSection
import com.example.nexora.features.dashboard.presentation.home.components.UpcomingEventsSection
import com.example.nexora.ui.components.NexoraBackground

import androidx.navigation.NavHostController
import com.example.nexora.ui.navigation.Routes

import androidx.lifecycle.compose.collectAsStateWithLifecycle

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
        }
    )
}

@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    onNavigateToRoute: (String) -> Unit = {}
) {
    NexoraBackground {
        Crossfade(targetState = uiState.isLoading, label = "HomeScreenLoading") { isLoading ->
            if (isLoading) {
                LoadingPlaceholder(modifier = Modifier.fillMaxSize())
            } else if (uiState.isError) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Failed to load dashboard. Please try again later.", color = MaterialTheme.colorScheme.error)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        androidx.compose.material3.Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .height(56.dp),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            onClick = { onNavigateToRoute(Routes.UNIVERSAL_SEARCH) }
                        ) {
                            androidx.compose.foundation.layout.Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                androidx.compose.material3.Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Search Nexora...",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item {
                        GreetingSection(
                            greeting = uiState.greeting,
                            weather = uiState.weather,
                            hasImportantBadge = uiState.hasImportantBadge,
                            unreadNotificationsCount = uiState.unreadNotificationsCount,
                            onCalendarClick = { onNavigateToRoute(Routes.CALENDAR) },
                            onNotificationClick = { onNavigateToRoute("notifications") }
                        )
                    }
                    
                    item {
                        QuickActionsSection(isDeveloper = uiState.isDeveloper, onNavigateToRoute = onNavigateToRoute)
                    }

                    item {
                        ClassesSection(classes = uiState.classes)
                    }

                    item {
                        AttendanceSection(attendance = uiState.attendance)
                    }

                    item {
                        AssignmentsSection(assignments = uiState.assignments)
                    }

                    // Removed MyClubsSection for now

                    item {
                        UpcomingEventsSection(events = uiState.events)
                    }

                    item {
                        MessMenuSection(menu = uiState.messMenu)
                    }

                    item {
                        AnnouncementsSection(announcements = uiState.announcements)
                    }

                    item {
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    com.example.nexora.core.theme.NexoraTheme {
        HomeScreenContent(
            uiState = HomeUiState(
                isLoading = false,
                greeting = "Good Morning, Krrish!",
                weather = com.example.nexora.features.dashboard.domain.model.WeatherModel("28°C", "Sunny", "Lucknow"),
                classes = persistentListOf(),
                assignments = persistentListOf(),
                attendance = null,
                messMenu = null,
                events = persistentListOf(),
                announcements = persistentListOf()
            )
        )
    }
}
