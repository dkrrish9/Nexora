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
        onUploadPdf = { title, url -> viewModel.uploadExamSchedulePdf(title, url) },
        onDeletePdf = { docId -> viewModel.deleteExamSchedulePdf(docId) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamScheduleContent(
    state: ExamScheduleState,
    onClassChange: (String, Int) -> Unit = { _, _ -> },
    onUploadPdf: (String, String) -> Unit = { _, _ -> },
    onDeletePdf: (String) -> Unit = {}
) {
    var showUploadPdfDialog by remember { mutableStateOf(false) }
    val canManage = state.userRole in listOf("cr", "developer")
    
    val isFacultyOrDev = state.userRole in listOf("developer", "faculty")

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
                    Icon(Icons.Default.Add, contentDescription = "Upload Exam Schedule")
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
                if (isFacultyOrDev) {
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
                    HorizontalDivider()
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
                LinkSubmissionDialog(
                    title = "Upload Exam Schedule PDF Link",
                    onDismiss = { showUploadPdfDialog = false },
                    onSubmit = { title, url ->
                        onUploadPdf(title, url)
                        showUploadPdfDialog = false
                    }
                )
            }
        }
    }
}
