package com.example.nexora.features.academics.presentation.attendance

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.academics.presentation.components.SubjectSelector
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

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            viewModel.resetSuccess()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mark Attendance") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (state.students.isNotEmpty() && !state.isSaving) {
                        TextButton(onClick = viewModel::submitAttendance) {
                            Text("Submit", color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (state.students.isEmpty()) {
                var showDatePicker by remember { mutableStateOf(false) }
                val datePickerState = rememberDatePickerState(initialSelectedDateMillis = state.date)
                val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                
                if (showDatePicker) {
                    DatePickerDialog(
                        onDismissRequest = { showDatePicker = false },
                        confirmButton = {
                            TextButton(onClick = {
                                datePickerState.selectedDateMillis?.let { viewModel.onDateSelected(it) }
                                showDatePicker = false
                            }) { Text("OK") }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
                        }
                    ) {
                        DatePicker(state = datePickerState)
                    }
                }

                // Step 1: Selection
                Column(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Select Target Class", style = MaterialTheme.typography.titleMedium)
                    TargetClassSelector(
                        selectedBranch = state.branch,
                        selectedSemester = state.semester,
                        onBranchChange = { branch -> viewModel.onTargetClassSelected(branch, state.semester) },
                        onSemesterChange = { semester -> 
                            if (semester != null) {
                                viewModel.onTargetClassSelected(state.branch, semester)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Select Subject", style = MaterialTheme.typography.titleMedium)
                    SubjectSelector(
                        subjects = state.availableSubjects,
                        selectedSubject = state.selectedSubject,
                        onSubjectChange = viewModel::onSubjectSelected,
                        enabled = state.branch.isNotBlank() && state.semester > 0
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Select Date", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(sdf.format(Date(state.date)))
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = viewModel::loadStudents,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = state.branch.isNotBlank() && state.selectedSubject.isNotBlank() && state.semester > 0
                    ) {
                        Text("Continue")
                    }
                }
            } else {
                // Step 2: Marking
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header info
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Class: ${state.branch} (Sem ${state.semester})", style = MaterialTheme.typography.titleMedium)
                            Text("Subject: ${state.selectedSubject}", style = MaterialTheme.typography.bodyMedium)
                            Text("Date: ${SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(state.date))}", style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            val presentCount = state.attendanceMap.values.count { it }
                            Text("Total Present: $presentCount / ${state.students.size}", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.students) { rollNumber ->
                            val isPresent = state.attendanceMap[rollNumber] ?: true
                            StudentAttendanceCard(
                                rollNumber = rollNumber,
                                isPresent = isPresent,
                                onToggle = { viewModel.toggleAttendance(rollNumber) }
                            )
                        }
                    }
                }
            }

            if (state.isSaving) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }

            if (state.error != null) {
                Text(
                    text = state.error!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun StudentAttendanceCard(
    rollNumber: String,
    isPresent: Boolean,
    onToggle: () -> Unit
) {
    val containerColor = if (isPresent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
    val contentColor = if (isPresent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onToggle() },
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = rollNumber,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor
            )
            
            Text(
                text = if (isPresent) "Present" else "Absent",
                style = MaterialTheme.typography.labelLarge,
                color = contentColor
            )
        }
    }
}
