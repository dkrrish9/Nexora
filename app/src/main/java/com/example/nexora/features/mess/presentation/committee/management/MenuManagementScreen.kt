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
            FloatingActionButton(onClick = { 
                editingMeal = null
                showDialog = true 
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add Meal")
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Group meals by day
                val groupedMeals = uiState.meals.groupBy { it.day }
                
                DayOfWeek.values().filter { it != DayOfWeek.ALL_DAYS }.forEach { day ->
                    val dayMeals = groupedMeals[day]?.sortedBy { it.type.ordinal } ?: emptyList()
                    if (dayMeals.isNotEmpty()) {
                        item {
                            Text(
                                text = day.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(dayMeals) { meal ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    editingMeal = meal
                                    showDialog = true
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(meal.type.displayName, fontWeight = FontWeight.Bold)
                                        Text(meal.foodItems.joinToString(", "), style = MaterialTheme.typography.bodySmall)
                                    }
                                    Row {
                                        IconButton(onClick = { 
                                            editingMeal = meal
                                            showDialog = true 
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.secondary)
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
            }
        }
    }

    if (showDialog) {
        MealEditorDialog(
            initialMeal = editingMeal,
            onDismiss = { showDialog = false },
            onSave = { meal ->
                viewModel.saveMeal(meal)
                showDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealEditorDialog(
    initialMeal: Meal?,
    onDismiss: () -> Unit,
    onSave: (Meal) -> Unit
) {
    var selectedDay by remember { mutableStateOf(initialMeal?.day ?: DayOfWeek.MONDAY) }
    var selectedType by remember { mutableStateOf(initialMeal?.type ?: MealType.BREAKFAST) }
    var foodItemsText by remember { mutableStateOf(initialMeal?.foodItems?.joinToString(", ") ?: "") }
    var timing by remember { mutableStateOf(initialMeal?.timing ?: "08:00 AM - 10:00 AM") }
    var isVeg by remember { mutableStateOf(initialMeal?.isVeg ?: true) }
    
    var dayDropdownExpanded by remember { mutableStateOf(false) }
    var typeDropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialMeal == null) "Add Meal" else "Edit Meal") },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Day Selection
                ExposedDropdownMenuBox(
                    expanded = dayDropdownExpanded,
                    onExpandedChange = { dayDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedDay.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Day of Week") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dayDropdownExpanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = dayDropdownExpanded,
                        onDismissRequest = { dayDropdownExpanded = false }
                    ) {
                        DayOfWeek.values().filter { it != DayOfWeek.ALL_DAYS }.forEach { day ->
                            DropdownMenuItem(
                                text = { Text(day.displayName) },
                                onClick = {
                                    selectedDay = day
                                    dayDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Type Selection
                ExposedDropdownMenuBox(
                    expanded = typeDropdownExpanded,
                    onExpandedChange = { typeDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedType.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Meal Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeDropdownExpanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = typeDropdownExpanded,
                        onDismissRequest = { typeDropdownExpanded = false }
                    ) {
                        MealType.values().forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.displayName) },
                                onClick = {
                                    selectedType = type
                                    typeDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = foodItemsText,
                    onValueChange = { foodItemsText = it },
                    label = { Text("Food Items (comma separated)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = timing,
                    onValueChange = { timing = it },
                    label = { Text("Timing (e.g. 12:00 PM - 2:00 PM)") },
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
                        day = selectedDay,
                        type = selectedType,
                        foodItems = foodItemsText.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                        timing = timing,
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
