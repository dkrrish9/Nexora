package com.example.nexora.features.academics.presentation.timetable

import android.app.DatePickerDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.academics.domain.model.TimetableEntry
import com.example.nexora.features.academics.presentation.components.SubjectSelector
import com.example.nexora.features.academics.presentation.components.TargetClassSelector
import com.example.nexora.features.document.presentation.components.DocumentCard
import com.example.nexora.features.document.presentation.components.LinkSubmissionDialog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun TimetableScreen(
    viewModel: TimetableViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    TimetableContent(
        state = state,
        onAddTimetableEntry = { subject, faculty, room, date, start, end, isLab ->
            viewModel.addTimetableEntry(subject, faculty, room, date, start, end, isLab)
        },
        onDeleteTimetableEntry = { id -> viewModel.deleteTimetableEntry(id) },
        onTargetClassSelected = { branch, semester -> viewModel.onTargetClassSelected(branch, semester) },
        onUploadTimetablePdf = { title, url -> viewModel.uploadTimetablePdf(title, url) },
        onDeleteTimetablePdf = { id -> viewModel.deleteTimetablePdf(id) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableContent(
    state: TimetableState,
    onAddTimetableEntry: (String, String, String, Long, String, String, Boolean) -> Unit,
    onDeleteTimetableEntry: (String) -> Unit,
    onTargetClassSelected: (String, Int) -> Unit,
    onUploadTimetablePdf: (String, String) -> Unit,
    onDeleteTimetablePdf: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showUploadPdfDialog by remember { mutableStateOf(false) }
    
    val calendar = Calendar.getInstance()
    calendar.firstDayOfWeek = Calendar.MONDAY
    calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    val startOfWeek = calendar.timeInMillis
    
    calendar.add(Calendar.DAY_OF_YEAR, 6)
    calendar.set(Calendar.HOUR_OF_DAY, 23)
    calendar.set(Calendar.MINUTE, 59)
    calendar.set(Calendar.SECOND, 59)
    val endOfWeek = calendar.timeInMillis
    
    val startOfToday = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val isFacultyOrDev = state.userRole == "faculty" || state.userRole == "developer"
            
            if (isFacultyOrDev) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Select Target Class", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
                    TargetClassSelector(
                        selectedBranch = state.targetBranch,
                        selectedSemester = if (state.targetSemester > 0) state.targetSemester else null,
                        onBranchChange = { b -> onTargetClassSelected(b, state.targetSemester) },
                        onSemesterChange = { s -> if (s != null) onTargetClassSelected(state.targetBranch, s) }
                    )
                }
                HorizontalDivider()
            }
            
            // Timetable PDF Section
            val isTargetSelected = !isFacultyOrDev || state.targetBranch.isNotEmpty()
            if (isTargetSelected && !state.isLoading) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Official Timetable Document", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
                    if (state.timetablePdf != null) {
                        DocumentCard(
                            document = state.timetablePdf,
                            canEdit = state.canEdit,
                            onDelete = onDeleteTimetablePdf
                        )
                    } else {
                        if (state.canEdit) {
                            OutlinedButton(
                                onClick = { showUploadPdfDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Upload Official Timetable PDF Link")
                            }
                        } else {
                            Text("No official timetable uploaded yet.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                HorizontalDivider()
            }

            Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else if (state.error != null) {
                    Text(
                        text = state.error ?: "Unknown error",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else if (isFacultyOrDev && state.targetBranch.isEmpty()) {
                    Text(
                        text = "Please select a target class to view the timetable.",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    val filteredEntries = state.entries.filter { it.date in startOfWeek..endOfWeek }
                    
                    if (filteredEntries.isEmpty()) {
                        Text(
                            text = "No classes scheduled for the current week.",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val grouped = filteredEntries.groupBy { 
                                val c = Calendar.getInstance().apply { timeInMillis = it.date }
                                c.set(Calendar.HOUR_OF_DAY, 0)
                                c.set(Calendar.MINUTE, 0)
                                c.set(Calendar.SECOND, 0)
                                c.set(Calendar.MILLISECOND, 0)
                                c.timeInMillis
                            }.toSortedMap(compareByDescending { it })
                            
                            val sdf = SimpleDateFormat("EEEE (dd/MM/yyyy)", Locale.getDefault())
                            val todayStr = sdf.format(Date(startOfToday))

                            grouped.forEach { (dateMillis, entries) ->
                                item {
                                    val dateStr = sdf.format(Date(dateMillis))
                                    val heading = if (dateStr == todayStr) "$dateStr : Today" else dateStr
                                    Text(
                                        text = heading,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                                    )
                                }
                                items(entries.sortedBy { it.startTime }) { entry ->
                                    val isCurrentDayOrFuture = dateMillis >= startOfToday
                                    TimetableEntryCard(
                                        entry = entry,
                                        canEdit = state.canEdit && isCurrentDayOrFuture,
                                        onDelete = { onDeleteTimetableEntry(entry.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        
        if (showAddDialog) {
            AddTimetableDialog(
                userRole = state.userRole,
                userBranch = state.branch ?: "",
                userSemester = state.semester ?: 1,
                availableSubjects = state.availableSubjects,
                onTargetClassSelected = onTargetClassSelected,
                onDismiss = { showAddDialog = false },
                onAdd = { subject, faculty, room, date, start, end, isLab ->
                    onAddTimetableEntry(subject, faculty, room, date, start, end, isLab)
                    showAddDialog = false
                }
            )
        }
        
        if (showUploadPdfDialog) {
            LinkSubmissionDialog(
                title = "Upload Timetable PDF Link",
                onDismiss = { showUploadPdfDialog = false },
                onSubmit = { title, url ->
                    onUploadTimetablePdf(title, url)
                    showUploadPdfDialog = false
                }
            )
        }
    }
}

@Composable
fun TimetableEntryCard(
    entry: TimetableEntry,
    canEdit: Boolean,
    onDelete: () -> Unit
) {
    val containerColor = MaterialTheme.colorScheme.surfaceVariant
    val contentColor = MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
    userRole: String,
    userBranch: String,
    userSemester: Int,
    availableSubjects: List<com.example.nexora.features.academics.domain.model.Subject>,
    onTargetClassSelected: (String, Int) -> Unit,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, Long, String, String, Boolean) -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var faculty by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("") }
    
    val context = LocalContext.current
    var dateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val dateStr = sdf.format(Date(dateMillis))

    var start by remember { mutableStateOf("09:00") }
    var end by remember { mutableStateOf("10:00") }
    var isLab by remember { mutableStateOf(false) }
    
    val isCR = userRole == "cr"
    var selectedBranch by remember { mutableStateOf(if (isCR) userBranch else "") }
    var selectedSemester by remember { mutableStateOf<Int?>(if (isCR) userSemester else null) }

    LaunchedEffect(Unit) {
        if (isCR) {
            onTargetClassSelected(userBranch, userSemester)
        }
    }

    val calendar = Calendar.getInstance().apply { timeInMillis = dateMillis }
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val newCal = Calendar.getInstance().apply {
                set(year, month, dayOfMonth, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
            dateMillis = newCal.timeInMillis
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Class") },
        text = {
            Column {
                if (isCR) {
                    Text("Target Class: $userBranch, Sem $userSemester", style = MaterialTheme.typography.labelMedium)
                } else {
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
                }
                
                Spacer(modifier = Modifier.height(8.dp))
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
                
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { datePickerDialog.show() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Date: $dateStr")
                }
                
                OutlinedTextField(value = faculty, onValueChange = { faculty = it }, label = { Text("Faculty") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Room") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Start Time (HH:MM)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text("End Time (HH:MM)") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isLab, onCheckedChange = { isLab = it })
                    Text("Is Lab Session")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { 
                if (subject.isNotBlank()) {
                    onAdd(subject, faculty, room, dateMillis, start, end, isLab) 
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
