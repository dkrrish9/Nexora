package com.example.nexora.features.academics.presentation.attendance

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.core.theme.NexoraTheme
import com.example.nexora.features.academics.domain.model.AttendanceRecord
import com.example.nexora.features.academics.domain.model.PersonalActivity
import com.example.nexora.features.academics.domain.model.PersonalAttendanceRecord
import com.example.nexora.features.academics.presentation.components.SubjectSelector
import com.example.nexora.features.academics.presentation.components.TargetClassSelector
import kotlin.math.ceil

@Composable
fun AttendanceScreen(
    viewModel: AttendanceViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onNavigateToMarkAttendance: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    
    AttendanceScreenContent(
        state = state,
        onNavigateBack = onNavigateBack,
        onNavigateToMarkAttendance = onNavigateToMarkAttendance,
        onTargetClassSelected = { branch, semester -> viewModel.onTargetClassSelected(branch, semester) },
        onSubjectSelected = { subject -> viewModel.onSubjectSelected(subject) },
        onAddPersonalActivity = { name -> viewModel.addPersonalActivity(name) },
        onDeletePersonalActivity = { id -> viewModel.deletePersonalActivity(id) },
        onSelectPersonalActivity = { id -> viewModel.selectPersonalActivity(id) },
        onAddPersonalRecord = { activityId, date, isPresent, remarks -> viewModel.addPersonalAttendanceRecord(activityId, date, isPresent, remarks) },
        onDeletePersonalRecord = { activityId, recordId -> viewModel.deletePersonalAttendanceRecord(activityId, recordId) },
        onDownloadSemesterReport = { context -> 
            viewModel.downloadSemesterReport(context) { file ->
                if (file != null) openCsvFile(context, file)
            }
        },
        onDownloadDailyReport = { context -> 
            viewModel.downloadDailyReport(context) { file ->
                if (file != null) openCsvFile(context, file)
            }
        },
        onSessionSelected = { id -> viewModel.onSessionSelected(id) }
    )
}

fun openCsvFile(context: android.content.Context, file: java.io.File) {
    val uri = androidx.core.content.FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "text/csv")
        flags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_ACTIVITY_NEW_TASK
    }
    try {
        context.startActivity(android.content.Intent.createChooser(intent, "Open CSV with..."))
    } catch (e: Exception) {
        android.widget.Toast.makeText(context, "No app found to open CSV", android.widget.Toast.LENGTH_SHORT).show()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreenContent(
    state: AttendanceState,
    onNavigateBack: () -> Unit,
    onNavigateToMarkAttendance: () -> Unit,
    onTargetClassSelected: (String, Int) -> Unit = { _, _ -> },
    onSubjectSelected: (String) -> Unit = {},
    onAddPersonalActivity: (String) -> Unit = {},
    onDeletePersonalActivity: (String) -> Unit = {},
    onSelectPersonalActivity: (String) -> Unit = {},
    onAddPersonalRecord: (String, Long, Boolean, String) -> Unit = { _, _, _, _ -> },
    onDeletePersonalRecord: (String, String) -> Unit = { _, _ -> },
    onDownloadSemesterReport: (android.content.Context) -> Unit = {},
    onDownloadDailyReport: (android.content.Context) -> Unit = {},
    onSessionSelected: (String) -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = if (state.canManage) listOf("My Attendance", "Master Record", "Personal Tracker") else listOf("My Attendance", "Personal Tracker")

    var showAddActivityDialog by remember { mutableStateOf(false) }
    var showAddRecordDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Attendance Dashboard") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            if (state.canManage) {
                FloatingActionButton(onClick = onNavigateToMarkAttendance) {
                    Icon(Icons.Default.Add, contentDescription = "Manage Attendance")
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                TabRow(selectedTabIndex = selectedTabIndex) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = { Text(title) }
                        )
                    }
                }

                if (selectedTabIndex == 0) {
                    // My Attendance
                    if (state.isLoading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else if (state.error != null) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = state.error, color = MaterialTheme.colorScheme.error)
                        }
                    } else if (state.records.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = "No attendance records found.", style = MaterialTheme.typography.titleMedium)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(state.records) { record ->
                                AttendanceCard(record = record)
                            }
                        }
                    }
                } else if (selectedTabIndex == 1 && state.canManage) {
                    // Master Record
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text("Select Target Class", style = MaterialTheme.typography.titleMedium)
                                TargetClassSelector(
                                    selectedBranch = state.targetBranch,
                                    selectedSemester = state.targetSemester,
                                    onBranchChange = { branch -> onTargetClassSelected(branch, state.targetSemester) },
                                    onSemesterChange = { semester -> 
                                        if (semester != null) {
                                            onTargetClassSelected(state.targetBranch, semester)
                                        }
                                    },
                                    enabled = state.userRole.equals("developer", ignoreCase = true)
                                )

                                SubjectSelector(
                                    subjects = state.availableSubjects,
                                    selectedSubject = state.selectedSubject,
                                    onSubjectChange = { onSubjectSelected(it) },
                                    enabled = state.targetBranch.isNotBlank() && state.targetSemester > 0
                                )
                            }
                        }
                        
                        if (state.targetBranch.isNotBlank() && state.selectedSubject.isNotBlank()) {
                            if (state.masterRecords.isEmpty()) {
                                item {
                                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                                        Text("No records found for this subject.")
                                    }
                                }
                            } else {
                                item {
                                    // Download Reports Section
                                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text("Download Reports", style = MaterialTheme.typography.titleMedium)
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { onDownloadSemesterReport(context) },
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text("Semester Sheet")
                                                }
                                            }
                                            
                                            if (state.sessions.isNotEmpty()) {
                                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                                                Text("Daily Report:", style = MaterialTheme.typography.labelMedium)
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    var expandedSession by remember { mutableStateOf(false) }
                                                    val selectedSession = state.sessions.find { it.id == state.selectedSessionId }
                                                    val sessionText = if (selectedSession != null) {
                                                        java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(selectedSession.date))
                                                    } else "Select Date"
                                                    
                                                    ExposedDropdownMenuBox(
                                                        expanded = expandedSession,
                                                        onExpandedChange = { expandedSession = !expandedSession },
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        OutlinedTextField(
                                                            value = sessionText,
                                                            onValueChange = {},
                                                            readOnly = true,
                                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSession) },
                                                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                                            modifier = Modifier.menuAnchor().fillMaxWidth()
                                                        )
                                                        ExposedDropdownMenu(expanded = expandedSession, onDismissRequest = { expandedSession = false }) {
                                                            state.sessions.forEach { session ->
                                                                val dateStr = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(session.date))
                                                                DropdownMenuItem(
                                                                    text = { Text(dateStr) },
                                                                    onClick = {
                                                                        onSessionSelected(session.id)
                                                                        expandedSession = false
                                                                    }
                                                                )
                                                            }
                                                        }
                                                    }
                                                    
                                                    Button(
                                                        onClick = { onDownloadDailyReport(context) },
                                                        enabled = state.selectedSessionId.isNotBlank()
                                                    ) {
                                                        Text("Daily CSV")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                
                                items(state.masterRecords.sortedBy { it.studentId }) { record ->
                                    AttendanceCard(record = record)
                                }
                            }
                        }
                    }
                } else {
                    // Personal Tracker Tab
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Personal Activities", style = MaterialTheme.typography.titleMedium)
                            TextButton(onClick = { showAddActivityDialog = true }) {
                                Text("Add Activity")
                            }
                        }
                        
                        if (state.personalActivities.isEmpty()) {
                            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text("No personal activities added yet.")
                            }
                        } else {
                            // Activity Tabs
                            val index = state.personalActivities.indexOfFirst { it.id == state.selectedPersonalActivityId }
                            val safeIndex = if (index >= 0 && index < state.personalActivities.size) index else 0
                            
                            ScrollableTabRow(
                                selectedTabIndex = safeIndex,
                                edgePadding = 0.dp,
                                indicator = { tabPositions ->
                                    if (safeIndex < tabPositions.size) {
                                        TabRowDefaults.Indicator(
                                            Modifier.tabIndicatorOffset(tabPositions[safeIndex])
                                        )
                                    }
                                }
                            ) {
                                state.personalActivities.forEach { activity ->
                                    Tab(
                                        selected = activity.id == state.selectedPersonalActivityId,
                                        onClick = { onSelectPersonalActivity(activity.id) },
                                        text = { Text(activity.activityName) }
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            if (state.selectedPersonalActivityId.isNotBlank()) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    OutlinedButton(onClick = { onDeletePersonalActivity(state.selectedPersonalActivityId) }) {
                                        Text("Delete Activity")
                                    }
                                    Button(onClick = { showAddRecordDialog = true }) {
                                        Text("Mark Attendance")
                                    }
                                }
                                
                                val records = state.personalRecords
                                val total = records.size
                                val attended = records.count { it.isPresent }
                                val percentage = if (total > 0) (attended.toFloat() / total) * 100 else 0f
                                
                                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                                    Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column {
                                            Text("Overall Attendance", style = MaterialTheme.typography.titleMedium)
                                            Text("Attended: $attended / $total", style = MaterialTheme.typography.bodyMedium)
                                        }
                                        Text("${percentage.toInt()}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }

                                if (records.isEmpty()) {
                                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                        Text("No attendance marked for this activity.")
                                    }
                                } else {
                                    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(records) { record ->
                                            PersonalRecordCard(record = record, onDelete = { onDeletePersonalRecord(state.selectedPersonalActivityId, record.id) })
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            if (showAddActivityDialog) {
                AddActivityDialog(
                    onDismiss = { showAddActivityDialog = false },
                    onAdd = { name -> 
                        onAddPersonalActivity(name)
                        showAddActivityDialog = false
                    }
                )
            }
            
            if (showAddRecordDialog) {
                AddPersonalRecordDialog(
                    onDismiss = { showAddRecordDialog = false },
                    onAdd = { date, isPresent, remarks ->
                        onAddPersonalRecord(state.selectedPersonalActivityId, date, isPresent, remarks)
                        showAddRecordDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun PersonalRecordCard(record: PersonalAttendanceRecord, onDelete: () -> Unit) {
    val dateStr = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(record.date))
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(dateStr, style = MaterialTheme.typography.titleMedium)
                if (record.remarks.isNotBlank()) {
                    Text(record.remarks, style = MaterialTheme.typography.bodySmall)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (record.isPresent) "Present" else "Absent",
                    color = if (record.isPresent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(16.dp))
                IconButton(onClick = onDelete) {
                    Icon(androidx.compose.material.icons.Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun AddActivityDialog(onDismiss: () -> Unit, onAdd: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Personal Activity") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Activity Name (e.g. Sports, Yoga)") }
            )
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank()) onAdd(name) }) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPersonalRecordDialog(onDismiss: () -> Unit, onAdd: (Long, Boolean, String) -> Unit) {
    var isPresent by remember { mutableStateOf(true) }
    var remarks by remember { mutableStateOf("") }
    
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
    val selectedDateMillis = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
    val dateStr = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(selectedDateMillis))
    
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mark Personal Attendance") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Date:")
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = { showDatePicker = true }) {
                        Text(dateStr)
                    }
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Status:")
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(selected = isPresent, onClick = { isPresent = true }, label = { Text("Present") })
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(selected = !isPresent, onClick = { isPresent = false }, label = { Text("Absent") })
                }
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Remarks (Optional)") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onAdd(selectedDateMillis, isPresent, remarks) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AttendanceCard(record: AttendanceRecord) {
    val percentage = if (record.totalClasses > 0) {
        (record.classesAttended.toFloat() / record.totalClasses) * 100f
    } else {
        0f
    }

    // Predictive Logic
    val targetPercentage = 75f
    val classesRequired = if (percentage < targetPercentage) {
        val required = ceil((0.75 * record.totalClasses - record.classesAttended) / 0.25).toInt()
        if (required > 0) required else 0
    } else {
        0
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.subjectName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Student ID: ${record.studentId}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Attended: ${record.classesAttended} / ${record.totalClasses}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (classesRequired > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Attend next $classesRequired classes to reach 75%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else if (percentage >= targetPercentage) {
                    Spacer(modifier = Modifier.height(4.dp))
                    val skipClasses = ((record.classesAttended - 0.75 * record.totalClasses) / 0.75).toInt()
                    if (skipClasses > 0) {
                        Text(
                            text = "You can skip next $skipClasses classes and maintain 75%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Progress Ring
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
                val animatedProgress by animateFloatAsState(
                    targetValue = percentage / 100f,
                    animationSpec = tween(1000),
                    label = "attendanceProgress"
                )
                val strokeColor = if (percentage >= 75f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = strokeColor,
                        startAngle = -90f,
                        sweepAngle = animatedProgress * 360f,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "${percentage.toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}



@Preview(showBackground = true)
@Composable
fun AttendanceScreenPreview() {
    NexoraTheme {
        AttendanceScreenContent(
            state = AttendanceState(
                records = listOf(
                    AttendanceRecord("1", "Mathematics", 12, 15, "IT", 3, "21IT001"),
                    AttendanceRecord("2", "Physics", 10, 15, "IT", 3, "21IT001"),
                    AttendanceRecord("3", "Computer Science", 15, 15, "IT", 3, "21IT001")
                ),
                isLoading = false,
                canManage = true
            ),
            onNavigateBack = {},
            onNavigateToMarkAttendance = {}
        )
    }
}
