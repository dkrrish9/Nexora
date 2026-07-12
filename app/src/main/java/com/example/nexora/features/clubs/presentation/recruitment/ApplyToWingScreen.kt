package com.example.nexora.features.clubs.presentation.recruitment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplyToWingScreen(
    onNavigateBack: () -> Unit,
    viewModel: ApplyToWingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val answers by viewModel.answers.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Application Form") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (uiState.success) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Application Submitted Successfully!", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onNavigateBack) {
                        Text("Return to Wing")
                    }
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Please fill out the application to join the team.", style = MaterialTheme.typography.bodyLarge)

            OutlinedTextField(
                value = answers["skills"] ?: "",
                onValueChange = { viewModel.updateAnswer("skills", it) },
                label = { Text("Relevant Skills") },
                placeholder = { Text("e.g. Kotlin, Android, Figma...") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = answers["why_join"] ?: "",
                onValueChange = { viewModel.updateAnswer("why_join", it) },
                label = { Text("Why do you want to join?") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            OutlinedTextField(
                value = answers["github"] ?: "",
                onValueChange = { viewModel.updateAnswer("github", it) },
                label = { Text("GitHub/Portfolio URL (Optional)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = answers["resume"] ?: "",
                onValueChange = { viewModel.updateAnswer("resume", it) },
                label = { Text("Resume Link (Optional)") },
                modifier = Modifier.fillMaxWidth()
            )

            if (uiState.error != null) {
                Text(uiState.error!!, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { viewModel.submitApplication() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Submit Application")
                }
            }
        }
    }
}
