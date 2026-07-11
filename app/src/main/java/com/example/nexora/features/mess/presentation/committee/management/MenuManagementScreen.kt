package com.example.nexora.features.mess.presentation.committee.management

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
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

    var showDialog by remember { mutableStateOf(false) }
    var editingMeal by remember { mutableStateOf<Meal?>(null) }
    var selectedDayForNewMeal by remember { mutableStateOf(DayOfWeek.MONDAY) }
    var selectedTypeForNewMeal by remember { mutableStateOf(MealType.BREAKFAST) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Menu Management") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.seedMenu() }) {
                        Text("Seed Default")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val groupedMeals = uiState.meals.groupBy { it.day }

                    DayOfWeek.values().filter { it != DayOfWeek.ALL_DAYS }.forEach { day ->
                        item {
                            Text(
                                text = day.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        val dayMeals = groupedMeals[day] ?: emptyList()

                        MealType.values().forEach { mealType ->
                            item {
                                val mealForType = dayMeals.find { it.type == mealType }
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                    onClick = {
                                        if (mealForType != null) {
                                            editingMeal = mealForType
                                        } else {
                                            editingMeal = null
                                            selectedDayForNewMeal = day
                                            selectedTypeForNewMeal = mealType
                                        }
                                        showDialog = true
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(mealType.displayName, fontWeight = FontWeight.Bold)
                                            if (mealForType != null) {
                                                Text(mealForType.foodItems.joinToString(", "), style = MaterialTheme.typography.bodyMedium)
                                            } else {
                                                Text("Not Set", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        MealEditorDialog(
            initialMeal = editingMeal,
            defaultDay = selectedDayForNewMeal,
            defaultType = selectedTypeForNewMeal,
            onDismiss = { showDialog = false },
            onSave = { meal ->
                viewModel.saveMeal(meal)
                showDialog = false
            }
        )
    }
}

@Composable
fun MealEditorDialog(
    initialMeal: Meal?,
    defaultDay: DayOfWeek,
    defaultType: MealType,
    onDismiss: () -> Unit,
    onSave: (Meal) -> Unit
) {
    var foodItemsText by remember { mutableStateOf(initialMeal?.foodItems?.joinToString(", ") ?: "") }
    var isVeg by remember { mutableStateOf(initialMeal?.isVeg ?: true) }
    val day = initialMeal?.day ?: defaultDay
    val type = initialMeal?.type ?: defaultType

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit ${day.displayName} ${type.displayName}") },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = foodItemsText,
                    onValueChange = { foodItemsText = it },
                    label = { Text("Food Items (comma separated)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Checkbox(checked = isVeg, onCheckedChange = { isVeg = it })
                    Text("Is Vegetarian?")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val meal = Meal(
                        mealId = initialMeal?.mealId ?: UUID.randomUUID().toString(),
                        day = day,
                        type = type,
                        foodItems = foodItemsText.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                        isVeg = isVeg,
                        nutrition = initialMeal?.nutrition,
                        updatedBy = "committee",
                        updatedAt = System.currentTimeMillis()
                    )
                    onSave(meal)
                },
                enabled = foodItemsText.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
