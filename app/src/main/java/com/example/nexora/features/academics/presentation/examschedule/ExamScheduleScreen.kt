package com.example.nexora.features.academics.presentation.examschedule

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.academics.presentation.components.TargetClassSelector
import com.example.nexora.features.document.presentation.components.DocumentCard
import com.example.nexora.features.document.presentation.components.LinkSubmissionDialog

@Composable
fun ExamScheduleScreen(
    viewModel: ExamScheduleViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    ExamScheduleContent(
        state = state,
        onClassChange = { branch, semester -> viewModel.setTargetClass(branch, semester) },
        onUploadPdf = { title, uri -> viewModel.uploadExamSchedulePdf(title, uri) { success -> 
            if (success) {
                // optional success handling
            }
        }},
        onDeletePdf = { docId -> 
            val doc = state.examSchedules.find { it.id == docId }
            if (doc != null) viewModel.deleteExamSchedulePdf(doc)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamScheduleContent(
    state: ExamScheduleState,
    onClassChange: (String, Int) -> Unit = { _, _ -> },
    onUploadPdf: (String, android.net.Uri) -> Unit = { _, _ -> },
    onDeletePdf: (String) -> Unit = {}
) {
    var showUploadPdfDialog by remember { mutableStateOf(false) }
    var selectedUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var documentTitle by remember { mutableStateOf("") }
    var attachmentType by remember { mutableStateOf("file") } // "file" or "link"
    var linkUrl by remember { mutableStateOf("") }
    
    val canManage = state.userRole in listOf("developer", "cr", "super_admin", "faculty")
    
    val filePickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            selectedUri = uri
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Exam Schedules") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            if (canManage) {
                FloatingActionButton(onClick = { showUploadPdfDialog = true }) {
                    if (state.isUploading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    } else {
                        Icon(Icons.Default.Add, contentDescription = "Add Exam Schedule")
                    }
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

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (state.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    } else if (state.error != null) {
                        Text(
                            text = state.error ?: "Unknown error",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else if (state.examSchedules.isEmpty()) {
                        Text(
                            text = "No exam schedules uploaded yet.",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(state.examSchedules) { doc ->
                                DocumentCard(
                                    document = doc,
                                    canEdit = canManage,
                                    onDelete = onDeletePdf
                                )
                            }
                        }
                    }
                }
            }

            if (showUploadPdfDialog) {
                AlertDialog(
                    onDismissRequest = { 
                        showUploadPdfDialog = false
                        selectedUri = null 
                        documentTitle = ""
                        linkUrl = ""
                        attachmentType = "file"
                    },
                    title = { Text("Add Exam Attachment") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = documentTitle,
                                onValueChange = { documentTitle = it },
                                label = { Text("Title (e.g. Midterms 2026)") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("Attachment Type", style = MaterialTheme.typography.labelLarge)
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = attachmentType == "file",
                                    onClick = { 
                                        attachmentType = "file" 
                                        linkUrl = ""
                                    },
                                    label = { Text("Upload File") },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = attachmentType == "link",
                                    onClick = { 
                                        attachmentType = "link" 
                                        selectedUri = null
                                    },
                                    label = { Text("Add Link") },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (attachmentType == "file") {
                                OutlinedButton(
                                    onClick = { filePickerLauncher.launch("*/*") },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (selectedUri != null) "File Selected: ${selectedUri?.lastPathSegment?.takeLast(20)}" else "Select File")
                                }
                            } else {
                                OutlinedTextField(
                                    value = linkUrl,
                                    onValueChange = { linkUrl = it },
                                    label = { Text("Link (Paste URL)") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (documentTitle.isNotBlank()) {
                                    if (attachmentType == "file" && selectedUri != null) {
                                        onUploadPdf(documentTitle, selectedUri!!)
                                    } else if (attachmentType == "link" && linkUrl.isNotBlank()) {
                                        onUploadPdf(documentTitle, android.net.Uri.parse(linkUrl))
                                    }
                                    showUploadPdfDialog = false
                                    selectedUri = null
                                    documentTitle = ""
                                    linkUrl = ""
                                }
                            },
                            enabled = documentTitle.isNotBlank() && ((attachmentType == "file" && selectedUri != null) || (attachmentType == "link" && linkUrl.isNotBlank()))
                        ) {
                            Text("Save")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { 
                            showUploadPdfDialog = false
                            selectedUri = null
                            documentTitle = ""
                            linkUrl = ""
                        }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}
