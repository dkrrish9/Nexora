package com.example.nexora.features.academics.presentation.subjects

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.academics.domain.model.Subject
import com.example.nexora.features.academics.presentation.components.TargetClassSelector
import com.example.nexora.features.document.domain.model.Document
import com.example.nexora.features.document.presentation.components.DocumentCard
import com.example.nexora.features.document.presentation.components.LinkSubmissionDialog

@Composable
fun SubjectsScreen(
    viewModel: SubjectsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    SubjectsContent(
        state = state,
        onAddSubject = { viewModel.addSubject(it) },
        onClassChange = { branch, semester -> viewModel.setTargetClass(branch, semester) },
        onUploadSyllabus = { id, title, url -> viewModel.uploadSyllabusPdf(id, title, url) },
        onDeleteSyllabus = { docId -> viewModel.deleteSyllabusPdf(docId) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectsContent(
    state: SubjectsState,
    onAddSubject: (Subject) -> Unit = {},
    onClassChange: (String, Int) -> Unit = { _, _ -> },
    onUploadSyllabus: (String, String, String) -> Unit = { _, _, _ -> },
    onDeleteSyllabus: (String) -> Unit = {}
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showUploadPdfDialog by remember { mutableStateOf<String?>(null) } // SubjectId
    val canManage = state.userRole in listOf("cr", "developer", "faculty")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Subjects & Syllabus") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            if (canManage) {
                FloatingActionButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Subject")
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
                if (canManage) {
                    TargetClassSelector(
                        selectedBranch = state.selectedBranch,
                        selectedSemester = state.selectedSemester.takeIf { it > 0 },
                        onBranchChange = { branch ->
                            onClassChange(branch, state.selectedSemester)
                        },
                        onSemesterChange = { semester ->
                            if (semester != null) {
                                onClassChange(state.selectedBranch, semester)
                            }
                        },
                        modifier = Modifier.padding(16.dp)
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (state.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    } else if (state.error != null) {
                        Text(
                            text = state.error ?: "Unknown error",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else if (state.subjects.isEmpty()) {
                        Text(
                            text = "No subjects found for your class.",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(state.subjects) { subject ->
                                val doc = state.syllabusPdfs[subject.id]
                                SubjectCard(
                                    subject = subject,
                                    syllabusDocument = doc,
                                    canManageSyllabus = state.userRole in listOf("developer", "faculty"),
                                    onUploadClick = { showUploadPdfDialog = subject.id },
                                    onDeleteSyllabus = { docId -> onDeleteSyllabus(docId) }
                                )
                            }
                        }
                    }
                }
            }

        if (showAddDialog) {
            AddSubjectDialog(
                onDismiss = { showAddDialog = false },
                onAdd = {
                    onAddSubject(it)
                    showAddDialog = false
                }
            )
        }
        
        if (showUploadPdfDialog != null) {
            LinkSubmissionDialog(
                title = "Upload Syllabus PDF Link",
                onDismiss = { showUploadPdfDialog = null },
                onSubmit = { title, url ->
                    onUploadSyllabus(showUploadPdfDialog!!, title, url)
                    showUploadPdfDialog = null
                }
            )
        }
    }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun SubjectsScreenPreview() {
    MaterialTheme {
        val sampleSubjects = listOf(
            Subject(id = "1", subjectName = "Data Structures", facultyName = "Dr. Smith", credits = 4, classroom = "Room 101", branch = "IT", semester = 3),
            Subject(id = "2", subjectName = "Algorithms", facultyName = "Prof. Johnson", credits = 3, classroom = "Room 102", branch = "IT", semester = 3)
        )
        SubjectsContent(state = SubjectsState(subjects = sampleSubjects, isLoading = false))
    }
}

@Composable
fun SubjectCard(
    subject: Subject,
    syllabusDocument: Document? = null,
    canManageSyllabus: Boolean = false,
    onUploadClick: () -> Unit = {},
    onDeleteSyllabus: (String) -> Unit = {}
) {
    val context = LocalContext.current
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = subject.subjectName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Prof. ${subject.facultyName}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(text = "Credits: ${subject.credits}", style = MaterialTheme.typography.labelMedium)
                Text(text = "Room: ${subject.classroom}", style = MaterialTheme.typography.labelMedium)
            }
            
            if (subject.courseDescription.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = subject.courseDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (syllabusDocument != null) {
                Text("Syllabus", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(bottom = 4.dp))
                DocumentCard(
                    document = syllabusDocument,
                    canEdit = canManageSyllabus,
                    onDelete = onDeleteSyllabus
                )
            } else if (canManageSyllabus) {
                OutlinedButton(
                    onClick = onUploadClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Upload Syllabus")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Upload Syllabus Link")
                }
            }
        }
    }
}

@Composable
fun AddSubjectDialog(
    onDismiss: () -> Unit,
    onAdd: (Subject) -> Unit
) {
    var subjectName by remember { mutableStateOf("") }
    var facultyName by remember { mutableStateOf("") }
    var credits by remember { mutableStateOf("") }
    
    var selectedBranch by remember { mutableStateOf("") }
    var selectedSemester by remember { mutableStateOf<Int?>(null) }
    var expandedYear by remember { mutableStateOf(false) }
    var expandedSemester by remember { mutableStateOf(false) }
    var expandedBranch by remember { mutableStateOf(false) }
    
    var internalYear by remember { mutableStateOf(selectedSemester?.let { (it + 1) / 2 }?.toString() ?: "") }
    
    LaunchedEffect(selectedSemester) {
        if (selectedSemester != null) {
            internalYear = ((selectedSemester!! + 1) / 2).toString()
        }
    }
    
    val years = listOf("1", "2", "3", "4")
    val availableSemesters = if (internalYear.isNotEmpty()) {
        val y = internalYear.toIntOrNull() ?: 1
        listOf(y * 2 - 1, y * 2)
    } else emptyList()
    val branches = listOf("CS", "CSAI", "CSB", "IT")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Subject") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = subjectName,
                    onValueChange = { subjectName = it },
                    label = { Text("Subject Name (e.g. CS101)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = facultyName,
                    onValueChange = { facultyName = it },
                    label = { Text("Faculty Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = credits,
                    onValueChange = { credits = it },
                    label = { Text("Credits") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Text("Target Class", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        Button(onClick = { expandedYear = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (internalYear.isEmpty()) "Year" else internalYear)
                        }
                        DropdownMenu(expanded = expandedYear, onDismissRequest = { expandedYear = false }) {
                            years.forEach { y ->
                                DropdownMenuItem(text = { Text(y) }, onClick = { 
                                    expandedYear = false
                                    internalYear = y
                                    selectedSemester = null // Reset semester when year changes
                                })
                            }
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        Button(onClick = { expandedSemester = true }, modifier = Modifier.fillMaxWidth(), enabled = availableSemesters.isNotEmpty()) {
                            Text(if (selectedSemester == null) "Sem" else selectedSemester.toString())
                        }
                        DropdownMenu(expanded = expandedSemester, onDismissRequest = { expandedSemester = false }) {
                            availableSemesters.forEach { s ->
                                DropdownMenuItem(text = { Text(s.toString()) }, onClick = { 
                                    selectedSemester = s
                                    expandedSemester = false
                                })
                            }
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        Button(onClick = { expandedBranch = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (selectedBranch.isEmpty()) "Branch" else selectedBranch)
                        }
                        DropdownMenu(expanded = expandedBranch, onDismissRequest = { expandedBranch = false }) {
                            branches.forEach { b ->
                                DropdownMenuItem(text = { Text(b) }, onClick = { 
                                    selectedBranch = b
                                    expandedBranch = false
                                })
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (subjectName.isNotBlank() && selectedBranch.isNotBlank() && selectedSemester != null) {
                        onAdd(Subject(
                            id = java.util.UUID.randomUUID().toString(),
                            subjectName = subjectName,
                            facultyName = facultyName,
                            credits = credits.toIntOrNull() ?: 0,
                            branch = selectedBranch,
                            semester = selectedSemester!!
                        ))
                    }
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
