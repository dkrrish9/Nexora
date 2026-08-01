package com.example.nexora.features.mess.presentation.committee

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommitteeDashboardScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToMenuEditor: () -> Unit = {},
    onNavigateToManageTimings: () -> Unit = {},
    onNavigateToManageAnnouncements: () -> Unit = {},
    onNavigateToFeedbackDashboard: () -> Unit = {},
    onNavigateToRoleRequests: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mess Committee Dashboard", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Management tools for the Mess Committee will be here.", style = MaterialTheme.typography.bodyLarge)
            
            Button(onClick = onNavigateToMenuEditor, modifier = Modifier.fillMaxWidth()) {
                Text("Manage Mess Menu")
            }
            
            Button(onClick = onNavigateToManageAnnouncements, modifier = Modifier.fillMaxWidth()) {
                Text("Post Announcement")
            }
            
            Button(onClick = onNavigateToManageTimings, modifier = Modifier.fillMaxWidth()) {
                Text("Manage Timings")
            }
            
            Button(onClick = onNavigateToFeedbackDashboard, modifier = Modifier.fillMaxWidth()) {
                Text("View Student Feedback")
            }
            
            Button(onClick = onNavigateToRoleRequests, modifier = Modifier.fillMaxWidth()) {
                Text("Manage Role Requests")
            }
        }
    }
}
