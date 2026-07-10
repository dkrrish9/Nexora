package com.example.nexora.features.mess.presentation.student.monthly

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.mess.domain.model.DayOfWeek
import com.example.nexora.features.mess.presentation.components.MealCard
import com.example.nexora.features.mess.presentation.student.weekly.WeeklyMenuViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyMenuScreen(
    viewModel: WeeklyMenuViewModel = hiltViewModel(), // Reusing Weekly ViewModel as it fetches all meals
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Monthly Menu Overview", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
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
            } else if (uiState.allMeals.isEmpty()) {
                Text(
                    "No menu data available.",
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    val days = DayOfWeek.values().filter { it != DayOfWeek.ALL_DAYS }
                    
                    days.forEach { day ->
                        val mealsForDay = uiState.allMeals.filter { it.day == day }.sortedBy { it.type.ordinal }
                        
                        if (mealsForDay.isNotEmpty()) {
                            item {
                                Text(
                                    text = day.displayName,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                            items(mealsForDay) { meal ->
                                val timingObj = uiState.timings.find { it.mealType == meal.type }
                                val timingStr = if (timingObj != null) "${timingObj.startTime} - ${timingObj.endTime}" else "Time TBA"
                                MealCard(meal = meal, modifier = Modifier.padding(bottom = 8.dp), timingString = timingStr)
                            }
                        }
                    }
                }
            }
        }
    }
}
