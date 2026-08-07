package com.example.nexora.features.events.presentation.student

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.events.domain.model.Event
import com.example.nexora.features.events.domain.model.EventCategory
import com.example.nexora.features.events.presentation.components.EventCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsHomeScreen(
    viewModel: EventsViewModel = hiltViewModel(),
    onNavigateToDetails: (String) -> Unit,
    onNavigateToOrganizerDashboard: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Events", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                actions = {}
            )
        },
        floatingActionButton = {
            if (uiState.isOrganizer) {
                ExtendedFloatingActionButton(
                    text = { Text("Manage Events") },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Manage Events") },
                    onClick = onNavigateToOrganizerDashboard
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search Bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search events...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                shape = MaterialTheme.shapes.medium,
                singleLine = true
            )

            // Categories
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.selectedCategory == null && !uiState.showSavedOnly,
                        onClick = { viewModel.onCategorySelected(null) },
                        label = { Text("All") }
                    )
                }

                item {
                    FilterChip(
                        selected = uiState.selectedCategory == null && uiState.showSavedOnly,
                        onClick = { viewModel.toggleSavedFilter() },
                        label = { Text("Liked", color = if (uiState.showSavedOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface) },
                        leadingIcon = {
                            Icon(
                                imageVector = if (uiState.showSavedOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Liked Events",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }

                items(EventCategory.values()) { category ->
                    FilterChip(
                        selected = uiState.selectedCategory == category,
                        onClick = { viewModel.onCategorySelected(category) },
                        label = { Text(category.displayName) }
                    )
                }
            }

            // Events List
            Box(modifier = Modifier.fillMaxSize()) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else {
                    val filteredEvents = uiState.allEvents.filter { event ->
                        (if (uiState.showSavedOnly) uiState.savedEventIds.contains(event.eventId) else (uiState.selectedCategory == null || event.category == uiState.selectedCategory)) &&
                        (uiState.searchQuery.isBlank() || event.title.contains(uiState.searchQuery, ignoreCase = true))
                    }

                    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                    val currentCalendar = java.util.Calendar.getInstance().apply {
                        set(java.util.Calendar.HOUR_OF_DAY, 0)
                        set(java.util.Calendar.MINUTE, 0)
                        set(java.util.Calendar.SECOND, 0)
                        set(java.util.Calendar.MILLISECOND, 0)
                    }
                    val todayDate = currentCalendar.time

                    val (completedEvents, incompleteEvents) = filteredEvents.partition { event ->
                        try {
                            val eventDate = sdf.parse(event.endDate)
                            event.isEventEnded || (eventDate != null && eventDate.before(todayDate))
                        } catch (e: Exception) {
                            event.isEventEnded
                        }
                    }

                    val sortedIncomplete = incompleteEvents.sortedWith(compareByDescending<Event> { it.startDate }.thenByDescending { it.startTime })
                    val sortedCompleted = completedEvents.sortedWith(compareByDescending<Event> { it.startDate }.thenByDescending { it.startTime })

                    if (sortedIncomplete.isEmpty() && sortedCompleted.isEmpty()) {
                        Text(
                            text = "No events found.",
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (sortedIncomplete.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Upcoming & Ongoing Events",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                }
                                items(sortedIncomplete) { event ->
                                    EventCard(
                                        event = event,
                                        onClick = { onNavigateToDetails(event.eventId) }
                                    )
                                }
                            }

                            if (sortedCompleted.isNotEmpty()) {
                                item {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Past & Ended Events",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                }
                                items(sortedCompleted) { event ->
                                    EventCard(
                                        event = event,
                                        onClick = { onNavigateToDetails(event.eventId) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
