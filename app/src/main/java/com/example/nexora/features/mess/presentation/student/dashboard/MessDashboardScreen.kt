package com.example.nexora.features.mess.presentation.student.dashboard

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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

    onNavigateToTimings: () -> Unit = {},
    onNavigateToMyFeedback: () -> Unit = {},
    onNavigateToSubmitFeedback: () -> Unit = {},
    onNavigateToCommittee: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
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
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(selected = false, onClick = onNavigateToWeekly, label = { Text("Weekly") })

                            FilterChip(selected = false, onClick = onNavigateToTimings, label = { Text("Timings") })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(selected = false, onClick = onNavigateToMyFeedback, label = { Text("My Feedback") })
                            FilterChip(selected = false, onClick = onNavigateToSubmitFeedback, label = { Text("Submit Feedback") })
                        }
                    }
                    
                    // Announcements
                    if (uiState.announcements.isNotEmpty()) {
                        item {
                            Text(
                                text = "📢 Announcements",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                            )
                        }
                        items(uiState.announcements) { announcement ->
                            AnnouncementBanner(announcement = announcement)
                        }
                    }

                    // Special/Festival Meals
                    val specialMeals = uiState.todayMeals.filter { it.type == MealType.SPECIAL || it.type == MealType.FESTIVAL }
                    if (specialMeals.isNotEmpty()) {
                        item {
                            Text(
                                text = "🌟 Today's Special",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                            )
                        }
                        items(specialMeals) { meal ->
                            val timingObj = uiState.timings.find { it.mealType == meal.type }
                            val timingStr = if (timingObj != null) "${timingObj.startTime} - ${timingObj.endTime}" else "Time TBA"
                            MealCard(meal = meal, timingString = timingStr)
                        }
                    }

                    // Regular Meals
                    item {
                        Text(
                            text = "Today's Menu",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                        )
                    }

                    val regularMeals = uiState.todayMeals
                        .filter { it.type != MealType.SPECIAL && it.type != MealType.FESTIVAL }
                        .groupBy { it.type }
                        .map { it.value.first() }
                        .sortedBy { it.type.ordinal }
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
                        val timingObj = uiState.timings.find { it.mealType == meal.type }
                        val timingStr = if (timingObj != null) "${timingObj.startTime} - ${timingObj.endTime}" else "Time TBA"
                        MealCard(
                            meal = meal,
                            isCurrentMeal = isCurrent,
                            timingString = timingStr
                        )
                    }
                }
            }
        }
    }
}
