package com.example.nexora.features.clubs.presentation.recruitment

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubApplicationScreen(
    onBackClick: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: ClubApplicationViewModel = hiltViewModel()
) {
    var phone by remember { mutableStateOf("") }
    var whyJoin by remember { mutableStateOf("") }
    var previousExperience by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Apply for Club") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = whyJoin,
                onValueChange = { whyJoin = it },
                label = { Text("Why do you want to join?") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            OutlinedTextField(
                value = previousExperience,
                onValueChange = { previousExperience = it },
                label = { Text("Previous Experience") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            Button(
                onClick = {
                    if (phone.isNotBlank() && whyJoin.isNotBlank()) {
                        viewModel.submitApplication(phone, whyJoin, previousExperience) {
                            onSuccess()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit Application")
            }
        }
    }
}
