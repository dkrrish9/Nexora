package com.example.nexora.features.mess.presentation.committee.timings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.mess.domain.model.MessTiming

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageTimingsScreen(
    viewModel: ManageTimingsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var editingTiming by remember { mutableStateOf<MessTiming?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Timings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (uiState.error != null) {
                Text(text = "Error: ${uiState.error}", color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(uiState.timings) { timing ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { editingTiming = timing }
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = timing.mealType.displayName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = "${timing.startTime} - ${timing.endTime}", style = MaterialTheme.typography.bodyLarge)
                                }
                                IconButton(onClick = { editingTiming = timing }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Timing", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingTiming != null) {
        TimingEditorDialog(
            timing = editingTiming!!,
            onDismiss = { editingTiming = null },
            onSave = { updatedTiming ->
                viewModel.updateTiming(updatedTiming)
                editingTiming = null
            }
        )
    }
}

@Composable
fun TimingEditorDialog(
    timing: MessTiming,
    onDismiss: () -> Unit,
    onSave: (MessTiming) -> Unit
) {
    var startTime by remember { mutableStateOf(timing.startTime) }
    var endTime by remember { mutableStateOf(timing.endTime) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit ${timing.mealType.displayName} Timing") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = startTime,
                    onValueChange = { startTime = it },
                    label = { Text("Start Time") },
                    placeholder = { Text("e.g. 08:30 AM") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = endTime,
                    onValueChange = { endTime = it },
                    label = { Text("End Time") },
                    placeholder = { Text("e.g. 10:00 AM") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        timing.copy(
                            startTime = startTime,
                            endTime = endTime,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
