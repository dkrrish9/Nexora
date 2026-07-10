package com.example.nexora.features.mess.presentation.student.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.mess.domain.model.MealType
import com.example.nexora.features.mess.presentation.components.AnnouncementBanner
import com.example.nexora.features.mess.presentation.components.MealCard
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessDashboardScreen(
    viewModel: MessDashboardViewModel = hiltViewModel(),
    onNavigateToWeekly: () -> Unit = {},
    onNavigateToMonthly: () -> Unit = {},
    onNavigateToTimings: () -> Unit = {},
    onNavigateToFeedback: () -> Unit = {},
    onNavigateToCommittee: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mess Menu", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                actions = {
                    if (uiState.isCommitteeMember) {
                        IconButton(onClick = onNavigateToCommittee) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Edit,
                                contentDescription = "Manage Menu"
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (uiState.todayMeals.isEmpty() && uiState.announcements.isEmpty()) {
                Text(
                    "No menu available for today.",
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Action Chips
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            FilterChip(selected = false, onClick = onNavigateToWeekly, label = { Text("Weekly") })
                            FilterChip(selected = false, onClick = onNavigateToMonthly, label = { Text("Monthly") })
                            FilterChip(selected = false, onClick = onNavigateToTimings, label = { Text("Timings") })
                            FilterChip(selected = false, onClick = onNavigateToFeedback, label = { Text("Feedback") })
                        }
                    }
                    
                    // Announcements Banner
                    if (uiState.announcements.isNotEmpty()) {
                        item {
                            AnnouncementBanner(announcement = uiState.announcements.first())
                        }
                    }

                    // Special/Festival Meals
                    val specialMeals = uiState.todayMeals.filter { it.type == MealType.SPECIAL || it.type == MealType.FESTIVAL }
                    if (specialMeals.isNotEmpty()) {
                        item {
                            Text(
                                text = "🌟 Today's Special",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        items(specialMeals) { meal ->
                            MealCard(meal = meal)
                        }
                    }

                    // Regular Meals
                    item {
                        Text(
                            text = "Today's Menu",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                        )
                    }

                    val regularMeals = uiState.todayMeals.filter { it.type != MealType.SPECIAL && it.type != MealType.FESTIVAL }
                    val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                    
                    // Rudimentary current meal calculation based on hour
                    val currentMealType = when (currentHour) {
                        in 6..10 -> MealType.BREAKFAST
                        in 11..15 -> MealType.LUNCH
                        in 16..18 -> MealType.SNACKS
                        in 19..23 -> MealType.DINNER
                        else -> null
                    }
                    
                    items(regularMeals) { meal ->
                        val isCurrent = meal.type == currentMealType
                        MealCard(
                            meal = meal,
                            isCurrentMeal = isCurrent
                        )
                    }
                }
            }
        }
    }
}
