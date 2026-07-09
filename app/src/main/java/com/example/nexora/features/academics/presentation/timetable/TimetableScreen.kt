package com.example.nexora.features.academics.presentation.timetable

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.academics.domain.model.TimetableEntry
import com.example.nexora.features.academics.presentation.components.SubjectSelector
import com.example.nexora.features.academics.presentation.components.TargetClassSelector
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun TimetableScreen(
    viewModel: TimetableViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    TimetableContent(
        state = state,
        onAddTimetableEntry = { subject, faculty, room, day, start, end, isLab, _ ->
            viewModel.addTimetableEntry(subject, faculty, room, day, start, end, isLab)
        },
        onDeleteTimetableEntry = { id -> viewModel.deleteTimetableEntry(id) },
        onTargetClassSelected = { branch, semester -> viewModel.onTargetClassSelected(branch, semester) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableContent(
    state: TimetableState,
    onAddTimetableEntry: (String, String, String, Int, String, String, Boolean, String) -> Unit,
    onDeleteTimetableEntry: (String) -> Unit,
    onTargetClassSelected: (String, Int) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Weekly Timetable") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            if (state.canEdit) {
                FloatingActionButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Class")
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.error != null) {
                Text(
                    text = state.error ?: "Unknown error",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (state.entries.isEmpty()) {
                Text(
                    text = "No classes scheduled.",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val grouped = state.entries.groupBy { it.dayOfWeek }.toSortedMap()
                    
                    grouped.forEach { (day, entries) ->
                        item {
                            Text(
                                text = getDayName(day),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                            )
                        }
                        items(entries.sortedBy { it.startTime }) { entry ->
                            TimetableEntryCard(
                                entry = entry,
                                canEdit = state.canEdit,
                                onDelete = { onDeleteTimetableEntry(entry.id) }
                            )
                        }
                    }
                }
            }
        }
        
        if (showAddDialog) {
            AddTimetableDialog(
                availableSubjects = state.availableSubjects,
                onTargetClassSelected = onTargetClassSelected,
                onDismiss = { showAddDialog = false },
                onAdd = { subject, faculty, room, day, start, end, isLab ->
                    onAddTimetableEntry(subject, faculty, room, day, start, end, isLab, "")
                    showAddDialog = false
                }
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun TimetableScreenPreview() {
    MaterialTheme {
        val sampleEntries = listOf(
            TimetableEntry("1", "Data Structures", "Dr. Smith", "Room 101", 1, "09:00", "10:30", false, "batch1"),
            TimetableEntry("2", "Algorithms Lab", "Prof. Johnson", "Lab 3", 1, "11:00", "13:00", true, "batch1")
        )
        TimetableContent(
            state = TimetableState(entries = sampleEntries, isLoading = false, canEdit = true),
            onAddTimetableEntry = { _, _, _, _, _, _, _, _ -> },
            onDeleteTimetableEntry = {},
            onTargetClassSelected = { _, _ -> }
        )
    }
}

@Composable
fun TimetableEntryCard(
    entry: TimetableEntry,
    canEdit: Boolean,
    onDelete: () -> Unit
) {
    // Simple logic for highlighting current class
    val isCurrent = isCurrentClass(entry.startTime, entry.endTime)
    val containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val contentColor = if (isCurrent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCurrent) 8.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = entry.subjectName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                    if (entry.isLab) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = "LAB",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${entry.startTime} - ${entry.endTime}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Room: ${entry.roomNumber} | Prof. ${entry.facultyName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor
                )
            }
            if (canEdit) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Class",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}


@Composable
fun AddTimetableDialog(
    availableSubjects: List<com.example.nexora.features.academics.domain.model.Subject>,
    onTargetClassSelected: (String, Int) -> Unit,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, Int, String, String, Boolean) -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var faculty by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("") }
    var day by remember { mutableIntStateOf(1) }
    var start by remember { mutableStateOf("09:00") }
    var end by remember { mutableStateOf("10:00") }
    var isLab by remember { mutableStateOf(false) }
    var selectedBranch by remember { mutableStateOf("") }
    var selectedSemester by remember { mutableStateOf<Int?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Class") },
        text = {
            Column {
                Text("Target Class", style = MaterialTheme.typography.labelMedium)
                TargetClassSelector(
                    selectedBranch = selectedBranch,
                    selectedSemester = selectedSemester,
                    onBranchChange = { branch ->
                        selectedBranch = branch
                        if (selectedSemester != null) {
                            onTargetClassSelected(branch, selectedSemester!!)
                        }
                    },
                    onSemesterChange = { semester ->
                        selectedSemester = semester
                        if (semester != null && selectedBranch.isNotEmpty()) {
                            onTargetClassSelected(selectedBranch, semester)
                        }
                    }
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                SubjectSelector(
                    subjects = availableSubjects,
                    selectedSubject = subject,
                    onSubjectChange = { subjectName ->
                        subject = subjectName
                        val foundSubject = availableSubjects.find { it.subjectName == subjectName }
                        if (foundSubject != null) {
                            faculty = foundSubject.facultyName
                            room = foundSubject.classroom
                        }
                    },
                    enabled = selectedBranch.isNotBlank() && selectedSemester != null
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(value = faculty, onValueChange = { faculty = it }, label = { Text("Faculty") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Room") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Start Time (HH:MM)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text("End Time (HH:MM)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = { 
                if (subject.isNotBlank()) {
                    onAdd(subject, faculty, room, day, start, end, isLab) 
                }
            }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

fun getDayName(day: Int): String {
    return when(day) {
        1 -> "Monday"
        2 -> "Tuesday"
        3 -> "Wednesday"
        4 -> "Thursday"
        5 -> "Friday"
        6 -> "Saturday"
        7 -> "Sunday"
        else -> "Unknown"
    }
}

fun isCurrentClass(startTime: String, endTime: String): Boolean {
    // For simplicity, just return false, otherwise we'd parse time and check against LocalTime.now()
    return false 
}
