package com.example.nexora.features.academics.presentation.exams

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Launch
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.academics.domain.model.ExamSchedule
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ExamsScreen(
    viewModel: ExamsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    ExamsContent(state = state)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamsContent(state: ExamsState) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Exam Schedule") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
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
            } else if (state.exams.isEmpty()) {
                Text(
                    text = "No exams scheduled.",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val grouped = state.exams.groupBy { it.type }.toSortedMap()
                    
                    grouped.forEach { (type, exams) ->
                        item {
                            Text(
                                text = type.name.replace("_", " "),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                        items(exams) { exam ->
                            ExamCard(exam = exam)
                        }
                    }
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun ExamsScreenPreview() {
    MaterialTheme {
        val sampleExams = listOf(
            ExamSchedule(
                id = "1",
                title = "Mid Term",
                type = com.example.nexora.features.academics.domain.model.ExamType.MID_SEM,
                subjectName = "Data Structures",
                date = System.currentTimeMillis() + 86400000,
                time = "10:00 AM - 12:00 PM",
                room = "Room 101",
                faculty = "Dr. Smith",
                branch = "IT",
                semester = 3
            ),
            ExamSchedule(
                id = "2",
                title = "Finals",
                type = com.example.nexora.features.academics.domain.model.ExamType.END_SEM,
                subjectName = "Algorithms",
                date = System.currentTimeMillis() + 86400000 * 30L,
                time = "02:00 PM - 05:00 PM",
                room = "Hall A",
                faculty = "Prof. Johnson",
                branch = "IT",
                semester = 3
            )
        )
        ExamsContent(state = ExamsState(exams = sampleExams, isLoading = false))
    }
}

@Composable
fun ExamCard(exam: ExamSchedule) {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val dateStr = sdf.format(Date(exam.date))
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = exam.subjectName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = exam.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(text = "Date: $dateStr", style = MaterialTheme.typography.labelLarge)
                Text(text = "Time: ${exam.time}", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(text = "Room: ${exam.room}", style = MaterialTheme.typography.bodySmall)
                Text(text = "Invigilator: ${exam.faculty}", style = MaterialTheme.typography.bodySmall)
            }
            if (!exam.link.isNullOrBlank()) {
                val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        try {
                            uriHandler.openUri(exam.link)
                        } catch (e: Exception) {
                            // Fallback
                        }
                    },
                    modifier = Modifier.align(androidx.compose.ui.Alignment.End)
                ) {
                    Icon(androidx.compose.material.icons.Icons.AutoMirrored.Filled.Launch, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Open Link", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
