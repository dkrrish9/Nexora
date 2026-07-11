package com.example.nexora.features.academics.presentation.attendance

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.academics.presentation.components.TargetClassSelector
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarkAttendanceScreen(
    viewModel: MarkAttendanceViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = state.date)

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { viewModel.onDateSelected(it) }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            viewModel.resetSuccess()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mark/Edit Attendance") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            if (state.students.isNotEmpty() && state.selectedClassId.isNotBlank()) {
                FloatingActionButton(
                    onClick = { viewModel.submitAttendance() }
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    } else {
                        Icon(Icons.Default.Check, contentDescription = "Save Attendance")
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Select Target Class", style = MaterialTheme.typography.titleMedium)
                TargetClassSelector(
                    selectedBranch = state.branch,
                    selectedSemester = state.semester,
                    onBranchChange = { viewModel.onTargetClassSelected(it, state.semester) },
                    onSemesterChange = { sem -> if (sem != null) viewModel.onTargetClassSelected(state.branch, sem) },
                    enabled = state.userRole.equals("developer", ignoreCase = true)
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedCard(
                    modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Selected Date", style = MaterialTheme.typography.labelMedium)
                            Text(
                                SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(state.date)),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                        Icon(Icons.Default.DateRange, contentDescription = "Select Date")
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            if (state.branch.isNotBlank() && state.semester > 0) {
                if (state.isLoadingClasses) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                } else if (state.timetableEntries.isEmpty()) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                            Text(
                                "No classes scheduled in the timetable for this date. Please add a class to the timetable first.",
                                modifier = Modifier.padding(16.dp),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                } else {
                    item {
                        Text("Select Class", style = MaterialTheme.typography.titleMedium)
                        var expandedClass by remember { mutableStateOf(false) }
                        val selectedClass = state.timetableEntries.find { it.id == state.selectedClassId }
                        
                        ExposedDropdownMenuBox(
                            expanded = expandedClass,
                            onExpandedChange = { expandedClass = !expandedClass },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = if (selectedClass != null) "${selectedClass.subjectName} (${selectedClass.startTime} - ${selectedClass.endTime})" else "Choose Scheduled Class",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedClass) },
                                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedClass,
                                onDismissRequest = { expandedClass = false }
                            ) {
                                state.timetableEntries.forEach { entry ->
                                    DropdownMenuItem(
                                        text = { Text("${entry.subjectName} (${entry.startTime} - ${entry.endTime})") },
                                        onClick = {
                                            viewModel.onClassSelected(entry.id)
                                            expandedClass = false
                                        }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    
                    if (state.students.isNotEmpty()) {
                        item {
                            Text(
                                text = "Students (${state.attendanceMap.count { it.value }}/${state.students.size} Present)",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        
                        items(state.students) { rollNumber ->
                            val isPresent = state.attendanceMap[rollNumber] ?: true
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { viewModel.toggleAttendance(rollNumber) },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isPresent) MaterialTheme.colorScheme.primaryContainer 
                                                     else MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = rollNumber,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (isPresent) MaterialTheme.colorScheme.onPrimaryContainer
                                                else MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Switch(
                                        checked = isPresent,
                                        onCheckedChange = { viewModel.toggleAttendance(rollNumber) }
                                    )
                                }
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(80.dp))
                        }
                    }
                }
            }
        }
    }
}
