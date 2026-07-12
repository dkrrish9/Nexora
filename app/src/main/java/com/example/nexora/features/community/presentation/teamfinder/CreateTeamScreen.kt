package com.example.nexora.features.community.presentation.teamfinder

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.ui.components.NexoraBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTeamScreen(
    onNavigateBack: () -> Unit,
    viewModel: TeamFinderViewModel = hiltViewModel()
) {
    var projectName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var hackathonName by remember { mutableStateOf("") }
    var maxMembers by remember { mutableStateOf("4") }
    var contact by remember { mutableStateOf("") }
    var deadlineDays by remember { mutableStateOf("7") }

    // Dynamic Lists for Roles & Skills
    val requiredRoles = remember { mutableStateListOf("") }
    val requiredSkills = remember { mutableStateListOf("") }

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recruit Team", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            val roles = requiredRoles.filter { it.isNotBlank() }
                            val skills = requiredSkills.filter { it.isNotBlank() }
                            val limit = maxMembers.toIntOrNull() ?: 4
                            val days = deadlineDays.toLongOrNull() ?: 7
                            val deadlineTimestamp = System.currentTimeMillis() + (days * 24 * 60 * 60 * 1000L)
                            
                            viewModel.createTeam(
                                projectName = projectName,
                                description = description,
                                hackathonName = hackathonName.ifBlank { null },
                                requiredRoles = roles,
                                requiredSkills = skills,
                                maxMembers = limit,
                                deadline = deadlineTimestamp,
                                contact = contact,
                                onSuccess = onNavigateBack
                            )
                        },
                        enabled = projectName.isNotBlank() && description.isNotBlank() && contact.isNotBlank() && requiredRoles.any { it.isNotBlank() },
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text("Post")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        NexoraBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Project Name
                OutlinedTextField(
                    value = projectName,
                    onValueChange = { projectName = it },
                    label = { Text("Project / Team Name") },
                    placeholder = { Text("e.g. Nexora Mobile App / CP Practice") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Project Description") },
                    placeholder = { Text("What are you building? Explain the goals.") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    shape = RoundedCornerShape(12.dp)
                )

                // Hackathon Name
                OutlinedTextField(
                    value = hackathonName,
                    onValueChange = { hackathonName = it },
                    label = { Text("Hackathon Target (optional)") },
                    placeholder = { Text("e.g. Smart India Hackathon 2026") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Team Cap & Deadline
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = maxMembers,
                        onValueChange = { maxMembers = it },
                        label = { Text("Max Size") },
                        placeholder = { Text("4") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = deadlineDays,
                        onValueChange = { deadlineDays = it },
                        label = { Text("Close in (Days)") },
                        placeholder = { Text("7") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                // Contact
                OutlinedTextField(
                    value = contact,
                    onValueChange = { contact = it },
                    label = { Text("Contact info") },
                    placeholder = { Text("e.g. Discord Tag / Phone Number") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Dynamic Roles
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Roles Needed (At least 1)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    requiredRoles.forEachIndexed { index, role ->
                        OutlinedTextField(
                            value = role,
                            onValueChange = { requiredRoles[index] = it },
                            placeholder = { Text("e.g. UI/UX Designer / Android dev") },
                            trailingIcon = {
                                if (requiredRoles.size > 1) {
                                    IconButton(onClick = { requiredRoles.removeAt(index) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.6f))
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    TextButton(onClick = { requiredRoles.add("") }) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Role")
                    }
                }

                // Dynamic Skills
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Skills Desired", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    requiredSkills.forEachIndexed { index, skill ->
                        OutlinedTextField(
                            value = skill,
                            onValueChange = { requiredSkills[index] = it },
                            placeholder = { Text("e.g. Kotlin, Figma, Git") },
                            trailingIcon = {
                                if (requiredSkills.size > 0) {
                                    IconButton(onClick = { requiredSkills.removeAt(index) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.6f))
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    TextButton(onClick = { requiredSkills.add("") }) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Skill")
                    }
                }
            }
        }
    }
}
