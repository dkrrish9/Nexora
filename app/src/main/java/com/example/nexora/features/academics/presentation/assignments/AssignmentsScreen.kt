package com.example.nexora.features.academics.presentation.assignments

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.academics.domain.model.Assignment
import com.example.nexora.features.academics.presentation.components.SubjectSelector
import com.example.nexora.features.academics.presentation.components.TargetClassSelector
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AssignmentsScreen(
    viewModel: AssignmentsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    AssignmentsContent(
        state = state,
        onUploadAssignment = { subject, title, desc, due, prio, uri, _ -> 
            viewModel.uploadAssignment(subject, title, desc, due, prio, uri)
        },
        onDeleteAssignment = { id, url -> viewModel.deleteAssignment(id, url) },
        onTargetClassSelected = { branch, semester -> viewModel.onTargetClassSelected(branch, semester) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentsContent(
    state: AssignmentsState,
    onUploadAssignment: (String, String, String, Long, Int, Uri?, String) -> Unit,
    onDeleteAssignment: (String, String?) -> Unit,
    onTargetClassSelected: (String, Int) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Assignments") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            if (state.canUpload) {
                FloatingActionButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Assignment")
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
            } else if (state.assignments.isEmpty()) {
                Text(
                    text = "No assignments right now.",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.assignments.sortedBy { it.dueDate }) { assignment ->
                        AssignmentCard(
                            assignment = assignment,
                            canDelete = state.canUpload,
                            onDelete = { onDeleteAssignment(assignment.id, assignment.fileUrl) }
                        )
                    }
                }
            }
            
            if (state.isUploading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                        modifier = Modifier.fillMaxSize()
                    ) {}
                    CircularProgressIndicator()
                }
            }
        }
        
        if (showAddDialog) {
            AddAssignmentDialog(
                availableSubjects = state.availableSubjects,
                onTargetClassSelected = onTargetClassSelected,
                onDismiss = { showAddDialog = false },
                onAdd = { subject, title, desc, due, prio, uri ->
                    onUploadAssignment(subject, title, desc, due, prio, uri, "")
                    showAddDialog = false
                }
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun AssignmentsScreenPreview() {
    MaterialTheme {
        val sampleAssignments = listOf(
            Assignment("1", "Data Structures", "Linked Lists", "Implement linked list operations", System.currentTimeMillis() + 86400000, 2, "Dr. Smith", "url", "batch1"),
            Assignment("2", "Algorithms", "Sorting", "Analysis of sorting algos", System.currentTimeMillis() + 172800000, 1, "Prof. Johnson", "", "batch1")
        )
        AssignmentsContent(
            state = AssignmentsState(assignments = sampleAssignments, isLoading = false, canUpload = true),
            onUploadAssignment = { _, _, _, _, _, _, _ -> },
            onDeleteAssignment = { _, _ -> },
            onTargetClassSelected = { _, _ -> }
        )
    }
}

@Composable
fun AssignmentCard(
    assignment: Assignment,
    canDelete: Boolean,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    val dueDateStr = sdf.format(Date(assignment.dueDate))

    val priorityColor = when (assignment.priority) {
        2 -> MaterialTheme.colorScheme.error
        1 -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.secondary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (assignment.fileUrl.isNotEmpty()) {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(assignment.fileUrl))
                    context.startActivity(intent)
                }
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = assignment.subjectName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (canDelete) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = assignment.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = assignment.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = "PDF",
                    tint = if (assignment.fileUrl.isNotEmpty()) MaterialTheme.colorScheme.primary else Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Due: $dueDateStr",
                        style = MaterialTheme.typography.bodySmall,
                        color = priorityColor,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "By ${assignment.uploadedBy}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}


@Composable
fun AddAssignmentDialog(
    availableSubjects: List<com.example.nexora.features.academics.domain.model.Subject>,
    onTargetClassSelected: (String, Int) -> Unit,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, Long, Int, Uri?) -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var selectedBranch by remember { mutableStateOf("") }
    var selectedSemester by remember { mutableStateOf<Int?>(null) }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Upload Assignment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    onSubjectChange = { subject = it },
                    enabled = selectedBranch.isNotBlank() && selectedSemester != null
                )
                
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                
                Button(onClick = { launcher.launch("application/pdf") }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (selectedUri != null) "PDF Selected" else "Select PDF")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { 
                // Defaulting to +7 days for demo if DatePicker is absent
                val due = System.currentTimeMillis() + (7L * 24 * 60 * 60 * 1000)
                if (subject.isNotBlank()) {
                    onAdd(subject, title, desc, due, 1, selectedUri) 
                }
            }) {
                Text("Upload")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
