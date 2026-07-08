package com.example.nexora.features.academics.presentation.cgpa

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.academics.domain.model.Grade

@Composable
fun CgpaScreen(
    viewModel: CgpaViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    CgpaContent(
        state = state,
        onAddGrade = { subject, credits, gradeVal, sem -> 
            viewModel.addGrade(subject, credits, gradeVal, sem)
        },
        onDeleteGrade = { id -> viewModel.deleteGrade(id) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CgpaContent(
    state: CgpaState,
    onAddGrade: (String, Int, Float, Int) -> Unit,
    onDeleteGrade: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CGPA Calculator") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Grade")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Overall CGPA",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = String.format("%.2f", state.cgpa),
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Course Grades",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            if (state.grades.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Add your grades to calculate CGPA", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val grouped = state.grades.groupBy { it.semester }.toSortedMap()
                    
                    grouped.forEach { (semester, grades) ->
                        item {
                            Text(
                                text = "Semester $semester",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                        items(grades) { grade ->
                            GradeCard(
                                grade = grade,
                                onDelete = { onDeleteGrade(grade.id) }
                            )
                        }
                    }
                }
            }
        }
        
        if (showAddDialog) {
            AddGradeDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { subject, credits, gradeVal, sem ->
                    onAddGrade(subject, credits, gradeVal, sem)
                    showAddDialog = false
                }
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun CgpaScreenPreview() {
    MaterialTheme {
        val sampleGrades = listOf(
            Grade("1", "Mathematics", 4, 9.0f, 1),
            Grade("2", "Physics", 4, 8.5f, 1),
            Grade("3", "Chemistry", 4, 9.5f, 2)
        )
        CgpaContent(
            state = CgpaState(grades = sampleGrades, cgpa = 9.0f, isLoading = false),
            onAddGrade = { _, _, _, _ -> },
            onDeleteGrade = {}
        )
    }
}

@Composable
fun GradeCard(grade: Grade, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = grade.subjectName, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Credits: ${grade.credits} | Grade Points: ${grade.gradeValue}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun AddGradeDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Int, Float, Int) -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var credits by remember { mutableStateOf("") }
    var gradeVal by remember { mutableStateOf("") }
    var sem by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Grade") },
        text = {
            Column {
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") })
                OutlinedTextField(value = credits, onValueChange = { credits = it }, label = { Text("Credits") })
                OutlinedTextField(value = gradeVal, onValueChange = { gradeVal = it }, label = { Text("Grade Points (e.g. 9.0)") })
                OutlinedTextField(value = sem, onValueChange = { sem = it }, label = { Text("Semester (1-8)") })
            }
        },
        confirmButton = {
            TextButton(onClick = { 
                onAdd(
                    subject,
                    credits.toIntOrNull() ?: 0,
                    gradeVal.toFloatOrNull() ?: 0f,
                    sem.toIntOrNull() ?: 1
                ) 
            }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
