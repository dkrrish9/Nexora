package com.example.nexora.features.mess.presentation.committee.management

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.mess.domain.model.DayOfWeek
import com.example.nexora.features.mess.domain.model.Meal
import com.example.nexora.features.mess.domain.model.MealType
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuManagementScreen(
    viewModel: MenuManagementViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Menu Management") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Meal")
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.meals) { meal ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${meal.day.displayName} - ${meal.type.displayName}", fontWeight = FontWeight.Bold)
                                Text(meal.foodItems.joinToString(", "), style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { viewModel.deleteMeal(meal.mealId) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        MealEditorDialog(
            onDismiss = { showAddDialog = false },
            onSave = { meal ->
                viewModel.saveMeal(meal)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun MealEditorDialog(
    onDismiss: () -> Unit,
    onSave: (Meal) -> Unit
) {
    var foodItemsText by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Quick Meal (Sample)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = foodItemsText,
                    onValueChange = { foodItemsText = it },
                    label = { Text("Food Items (comma separated)") }
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val meal = Meal(
                    mealId = UUID.randomUUID().toString(),
                    day = DayOfWeek.MONDAY,
                    type = MealType.LUNCH,
                    foodItems = foodItemsText.split(",").map { it.trim() },
                    timing = "12:00 PM - 2:00 PM",
                    isVeg = true,
                    nutrition = null,
                    updatedBy = "committee",
                    updatedAt = System.currentTimeMillis()
                )
                onSave(meal)
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
