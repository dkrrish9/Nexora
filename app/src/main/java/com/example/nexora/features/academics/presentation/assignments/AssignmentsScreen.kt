package com.example.nexora.features.academics.presentation.assignments

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.academics.domain.model.AssignmentStatus
import com.example.nexora.features.academics.domain.model.GoogleClassroomAssignment
import com.example.nexora.features.academics.domain.model.GoogleClassroomCourse

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentsScreen(
    viewModel: AssignmentsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    val authLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        viewModel.onAuthResult(context, result.resultCode == Activity.RESULT_OK)
    }

    LaunchedEffect(Unit) {
        viewModel.initialize(context)
    }

    LaunchedEffect(state.authIntent) {
        state.authIntent?.let { intent ->
            authLauncher.launch(intent)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Google Classroom Assignments") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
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
            when {
                state.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                state.error != null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = state.error!!, color = MaterialTheme.colorScheme.error, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.initialize(context) }) {
                            Text("Retry")
                        }
                    }
                }
                !state.isAuthenticated -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Authenticating with Google Classroom...")
                    }
                }
                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Courses Row
                        if (state.courses.isNotEmpty()) {
                            Text(
                                "Your Courses",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(16.dp, 16.dp, 16.dp, 8.dp)
                            )
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(state.courses) { course ->
                                    FilterChip(
                                        selected = course.id == state.selectedCourseId,
                                        onClick = { viewModel.selectCourse(course.id) },
                                        label = { Text(course.name) }
                                    )
                                }
                            }
                        } else {
                            Text(
                                "No courses found.",
                                modifier = Modifier.padding(16.dp)
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        if (state.selectedCourseId != null) {
                            ScrollableTabRow(
                                selectedTabIndex = if (state.selectedFilter == null) 0 else state.selectedFilter!!.ordinal + 1,
                                edgePadding = 16.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Tab(
                                    selected = state.selectedFilter == null,
                                    onClick = { viewModel.setFilter(null) },
                                    text = { Text("All") }
                                )
                                AssignmentStatus.entries.filter { it != AssignmentStatus.UNKNOWN }.forEachIndexed { index, status ->
                                    Tab(
                                        selected = state.selectedFilter == status,
                                        onClick = { viewModel.setFilter(status) },
                                        text = { 
                                            Text(when(status) {
                                                AssignmentStatus.PENDING -> "Pending"
                                                AssignmentStatus.COMPLETED -> "Completed"
                                                AssignmentStatus.MISSED -> "Missed"
                                                AssignmentStatus.TURNED_IN_LATE -> "Late"
                                                AssignmentStatus.GRADED -> "Graded"
                                                else -> ""
                                            })
                                        }
                                    )
                                }
                            }
                        }


                        // Assignments List
                        if (state.selectedCourseId != null) {
                            val filteredAssignments = if (state.selectedFilter == null) {
                                state.assignments
                            } else {
                                state.assignments.filter { it.status == state.selectedFilter }
                            }
                            if (filteredAssignments.isEmpty()) {
                                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                    Text("No assignments found.")
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    items(filteredAssignments) { assignment ->
                                        AssignmentCard(assignment = assignment)
                                    }
                                }
                            }
                        } else {
                            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                Text("Select a course to view assignments.")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AssignmentCard(assignment: GoogleClassroomAssignment) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Assignment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = assignment.title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = when(assignment.status) {
                        AssignmentStatus.COMPLETED, AssignmentStatus.GRADED -> MaterialTheme.colorScheme.tertiaryContainer
                        AssignmentStatus.MISSED -> MaterialTheme.colorScheme.errorContainer
                        AssignmentStatus.TURNED_IN_LATE -> MaterialTheme.colorScheme.secondaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Text(
                        text = when(assignment.status) {
                            AssignmentStatus.PENDING -> "Pending"
                            AssignmentStatus.COMPLETED -> "Completed"
                            AssignmentStatus.MISSED -> "Missed"
                            AssignmentStatus.TURNED_IN_LATE -> "Late"
                            AssignmentStatus.GRADED -> "Graded"
                            else -> "Unknown"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = when(assignment.status) {
                            AssignmentStatus.COMPLETED, AssignmentStatus.GRADED -> MaterialTheme.colorScheme.onTertiaryContainer
                            AssignmentStatus.MISSED -> MaterialTheme.colorScheme.onErrorContainer
                            AssignmentStatus.TURNED_IN_LATE -> MaterialTheme.colorScheme.onSecondaryContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            if (assignment.description != null) {
                Text(
                    text = assignment.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                val dueText = assignment.dueDate?.let { "Due: $it" } ?: "No due date"
                Text(
                    text = dueText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                
                TextButton(onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(assignment.alternateLink))
                    context.startActivity(intent)
                }) {
                    Text("View in Classroom")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
