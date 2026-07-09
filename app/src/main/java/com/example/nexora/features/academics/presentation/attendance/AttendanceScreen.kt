package com.example.nexora.features.academics.presentation.attendance

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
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
        onSubjectSelected = { subject -> viewModel.onSubjectSelected(subject) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreenContent(
    state: AttendanceState,
    onNavigateBack: () -> Unit,
    onNavigateToMarkAttendance: () -> Unit,
    onTargetClassSelected: (String, Int) -> Unit = { _, _ -> },
    onSubjectSelected: (String) -> Unit = {}
) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = if (state.canManage) listOf("My Attendance", "Master Record") else listOf("My Attendance")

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
                if (state.canManage) {
                    TabRow(selectedTabIndex = selectedTabIndex) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTabIndex == index,
                                onClick = { selectedTabIndex = index },
                                text = { Text(title) }
                            )
                        }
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
                } else {
                    // Master Record
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("Select Target Class", style = MaterialTheme.typography.titleMedium)
                        TargetClassSelector(
                            selectedBranch = state.targetBranch,
                            selectedSemester = state.targetSemester,
                            onBranchChange = { branch -> onTargetClassSelected(branch, state.targetSemester) },
                            onSemesterChange = { semester -> 
                                if (semester != null) {
                                    onTargetClassSelected(state.targetBranch, semester)
                                }
                            }
                        )

                        SubjectSelector(
                            subjects = state.availableSubjects,
                            selectedSubject = state.selectedSubject,
                            onSubjectChange = { onSubjectSelected(it) },
                            enabled = state.targetBranch.isNotBlank() && state.targetSemester > 0
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        
                        if (state.targetBranch.isNotBlank() && state.selectedSubject.isNotBlank()) {
                            if (state.masterRecords.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("No records found for this subject.")
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    items(state.masterRecords.sortedBy { it.studentId }) { record ->
                                        AttendanceCard(record = record)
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
