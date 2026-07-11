package com.example.nexora.features.academics.presentation.subjects

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
        onUpdateSubject = { viewModel.updateSubject(it) },
        onDeleteSubject = { id -> viewModel.deleteSubject(id) },
        onClassChange = { branch, semester -> viewModel.setTargetClass(branch, semester) },
        onUploadSyllabus = { id, title, uri -> viewModel.uploadSyllabusPdfFile(id, title, uri) },
        onDeleteSyllabus = { docId -> viewModel.deleteSyllabusPdf(docId) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectsContent(
    state: SubjectsState,
    onAddSubject: (Subject) -> Unit = {},
    onUpdateSubject: (Subject) -> Unit = {},
    onDeleteSubject: (String) -> Unit = {},
    onClassChange: (String, Int) -> Unit = { _, _ -> },
    onUploadSyllabus: (String, String, android.net.Uri) -> Unit = { _, _, _ -> },
    onDeleteSyllabus: (String) -> Unit = {}
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var subjectToEdit by remember { mutableStateOf<com.example.nexora.features.academics.domain.model.Subject?>(null) }
    var showUploadPdfDialog by remember { mutableStateOf<String?>(null) } // SubjectId
    var subjectToDelete by remember { mutableStateOf<Subject?>(null) }
    var selectedUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var documentTitle by remember { mutableStateOf("") }
    
    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        if (uri != null && showUploadPdfDialog != null) {
            selectedUri = uri
        } else {
            showUploadPdfDialog = null
        }
    }
    val canManage = state.userRole in listOf("cr", "developer")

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
                        enabled = state.userRole.equals("developer", ignoreCase = true),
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
                                    canManageSyllabus = state.userRole in listOf("developer", "cr"),
                                    onUploadClick = { 
                                        showUploadPdfDialog = subject.id
                                        launcher.launch("application/pdf")
                                    },
                                    onDeleteSyllabus = { docId -> onDeleteSyllabus(docId) },
                                    onEditSubject = {
                                        subjectToEdit = subject
                                        showAddDialog = true
                                    },
                                    onDeleteSubject = {
                                        subjectToDelete = subject
                                    }
                                )
                            }
                        }
                    }
                }
            }

        if (showAddDialog) {
            AddSubjectDialog(
                userRole = state.userRole,
                userBranch = state.selectedBranch,
                userSemester = state.selectedSemester.takeIf { it > 0 },
                onDismiss = { 
                    showAddDialog = false
                    subjectToEdit = null
                },
                onAdd = {
                    if (subjectToEdit == null) {
                        onAddSubject(it)
                    } else {
                        onUpdateSubject(it.copy(id = subjectToEdit!!.id))
                    }
                    showAddDialog = false
                    subjectToEdit = null
                },
                subjectToEdit = subjectToEdit
            )
        }
        if (subjectToDelete != null) {
            AlertDialog(
                onDismissRequest = { subjectToDelete = null },
                title = { Text("Delete Subject") },
                text = { Text("Are you sure you want to delete ${subjectToDelete?.subjectName}? This will also delete any syllabus associated with it.") },
                confirmButton = {
                    TextButton(onClick = {
                        onDeleteSubject(subjectToDelete!!.id)
                        subjectToDelete = null
                    }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { subjectToDelete = null }) {
                        Text("Cancel")
                    }
                }
            )
        }

        
        if (showUploadPdfDialog != null && selectedUri != null) {
            AlertDialog(
                onDismissRequest = { 
                    showUploadPdfDialog = null
                    selectedUri = null 
                    documentTitle = ""
                },
                title = { Text("Upload Syllabus PDF") },
                text = {
                    Column {
                        Text("Selected file ready to upload.")
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = documentTitle,
                            onValueChange = { documentTitle = it },
                            label = { Text("Document Title (Optional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val title = if (documentTitle.isNotBlank()) documentTitle else "Syllabus PDF"
                        onUploadSyllabus(showUploadPdfDialog!!, title, selectedUri!!)
                        showUploadPdfDialog = null
                        selectedUri = null
                        documentTitle = ""
                    }) {
                        Text("Upload")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { 
                        showUploadPdfDialog = null
                        selectedUri = null 
                        documentTitle = ""
                    }) { Text("Cancel") }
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
            Subject(id = "1", subjectName = "Data Structures", facultyName = "Dr. Smith", credits = 4, branch = "IT", semester = 3),
            Subject(id = "2", subjectName = "Algorithms", facultyName = "Prof. Johnson", credits = 3, branch = "IT", semester = 3)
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
    onDeleteSyllabus: (String) -> Unit = {},
    onEditSubject: () -> Unit = {},
    onDeleteSubject: () -> Unit = {}
) {
    val context = LocalContext.current
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = subject.subjectName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (canManageSyllabus) {
                    Row {
                        IconButton(onClick = onEditSubject) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Subject")
                        }
                        IconButton(onClick = onDeleteSubject) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Subject", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Prof. ${subject.facultyName}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(text = "Credits: ${subject.credits}", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(bottom = 8.dp))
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
                    Text("Upload Syllabus")
                }
            }
        }
    }
}

@Composable
fun AddSubjectDialog(
    userRole: String,
    userBranch: String,
    userSemester: Int?,
    onDismiss: () -> Unit,
    onAdd: (com.example.nexora.features.academics.domain.model.Subject) -> Unit,
    subjectToEdit: com.example.nexora.features.academics.domain.model.Subject?
) {
    var subjectName by remember { mutableStateOf(subjectToEdit?.subjectName ?: "") }
    var facultyName by remember { mutableStateOf(subjectToEdit?.facultyName ?: "") }
    var credits by remember { mutableStateOf(subjectToEdit?.credits?.toString() ?: "") }
    
    var selectedBranch by remember { mutableStateOf(subjectToEdit?.branch ?: if (userRole.equals("cr", true)) userBranch else "") }
    var selectedSemester by remember { mutableStateOf<Int?>(subjectToEdit?.semester ?: if (userRole.equals("cr", true)) userSemester else null) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (subjectToEdit != null) "Edit Subject" else "Add Subject") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (userRole.equals("cr", ignoreCase = true)) {
                    Text("Target Class: $userBranch, Sem $userSemester", style = MaterialTheme.typography.labelMedium)
                } else {
                    Text("Target Class", style = MaterialTheme.typography.labelMedium)
                    TargetClassSelector(
                        selectedBranch = selectedBranch,
                        selectedSemester = selectedSemester,
                        onBranchChange = { selectedBranch = it },
                        onSemesterChange = { selectedSemester = it },
                        enabled = userRole.equals("developer", ignoreCase = true)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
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
                Text(if (subjectToEdit != null) "Save" else "Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
