package com.example.nexora.features.community.presentation.teamfinder

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.nexora.features.community.domain.model.Team
import com.example.nexora.features.community.domain.model.TeamApplication

import com.example.nexora.ui.components.NexoraBackground
import com.example.nexora.ui.components.DeleteConfirmationDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: TeamFinderViewModel = hiltViewModel()
) {
    val uiState by viewModel.detailUiState.collectAsState()
    var showApplyDialog by remember { mutableStateOf(false) }
    var applyMessage by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("") }
    var showRoleMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showLeaveDialog by remember { mutableStateOf(false) }

    if (showLeaveDialog && uiState.team != null) {
        DeleteConfirmationDialog(
            title = "Leave Team",
            message = "Are you sure you want to leave this team?",
            onConfirm = {
                viewModel.leaveTeam(uiState.team!!.id)
                showLeaveDialog = false
            },
            onDismiss = { showLeaveDialog = false }
        )
    }

    if (showDeleteDialog && uiState.team != null) {
        DeleteConfirmationDialog(
            title = "Delete Team",
            message = "Are you sure you want to delete this recruitment team? This action cannot be undone.",
            onConfirm = {
                viewModel.deleteTeam(uiState.team!!.id) {
                    onNavigateBack()
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Team Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    uiState.team?.let { team ->
                        val isLeader = team.leaderId == uiState.currentUserId
                        if (isLeader) {
                            IconButton(onClick = { viewModel.toggleCloseRecruitment(team.id, team.isClosed) }) {
                                Icon(
                                    imageVector = if (team.isClosed) Icons.Default.LockOpen else Icons.Default.Lock,
                                    contentDescription = "Toggle Recruitment Status",
                                    tint = if (team.isClosed) MaterialTheme.colorScheme.primary else Color.Gray
                                )
                            }
                            IconButton(onClick = { showDeleteDialog = true }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Team", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        NexoraBackground {
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.team == null) {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    Text("Team details unavailable")
                }
            } else {
                val team = uiState.team!!
                val isLeader = team.leaderId == uiState.currentUserId
                val isMember = team.memberIds.contains(uiState.currentUserId)
                val userApp = team.applicants.firstOrNull { it.userId == uiState.currentUserId }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Title header
                        item {
                            Column {
                                Text(
                                    text = team.projectName,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                team.hackathonName?.let {
                                    Text(
                                        text = "Target: $it",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Leader: ${team.leaderName}", fontSize = 12.sp, color = Color.Gray)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = if (team.isClosed) Color.LightGray.copy(alpha = 0.3f) else MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = if (team.isClosed) Color.Gray else MaterialTheme.colorScheme.primary
                                    ) {
                                        Text(
                                            text = if (team.isClosed) "CLOSED" else "RECRUITING",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Project Description
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("About Project", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(team.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        // Required roles & skills
                        item {
                            Column {
                                Text("Recruitment Specifications", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(8.dp))

                                if (team.requiredRoles.isNotEmpty()) {
                                    Text("Required Roles", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        team.requiredRoles.forEach { role ->
                                            SuggestionChip(onClick = {}, label = { Text(role) })
                                        }
                                    }
                                }

                                if (team.requiredSkills.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Required Skills", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        team.requiredSkills.forEach { skill ->
                                            SuggestionChip(onClick = {}, label = { Text(skill) })
                                        }
                                    }
                                }
                            }
                        }

                        // Team Members
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Team Members (${team.memberIds.size}/${team.maxMembers})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    team.memberNames.forEachIndexed { idx, name ->
                                        val mId = team.memberIds.getOrNull(idx)
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = if (mId == team.leaderId) Icons.Default.Star else Icons.Default.Person,
                                                    contentDescription = null,
                                                    tint = if (mId == team.leaderId) Color(0xFFFFC107) else Color.Gray,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(name, fontSize = 13.sp)
                                            }
                                            // Leader can remove members (except themselves)
                                            if (isLeader && mId != team.leaderId) {
                                                IconButton(
                                                    onClick = { mId?.let { viewModel.removeMember(team.id, it) } },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(Icons.Default.RemoveCircle, contentDescription = "Remove", tint = Color.Red.copy(alpha = 0.6f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Leader-only Applications Management
                        if (isLeader && !team.isClosed) {
                            item {
                                Divider()
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Pending Applications (${team.applicants.filter { it.status == "PENDING" }.size})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }

                            val pendingApps = team.applicants.filter { it.status == "PENDING" }
                            if (pendingApps.isEmpty()) {
                                item {
                                    Text("No pending applications.", fontSize = 13.sp, color = Color.Gray)
                                }
                            } else {
                                items(pendingApps) { app ->
                                    TeamApplicationCard(
                                        app = app,
                                        onRespond = { approve ->
                                            viewModel.respondToApplication(team.id, app.userId, approve)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Apply / Leave actions footer
                    Surface(
                        tonalElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLeader) {
                                Text(
                                    "You are the Leader of this Team",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else if (isMember) {
                                Button(
                                    onClick = { showLeaveDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Leave Team")
                                }
                            } else {
                                if (team.isClosed) {
                                    Text("Recruitment for this team is closed.", color = Color.Gray, fontWeight = FontWeight.Bold)
                                } else if (userApp == null) {
                                    Button(
                                        onClick = {
                                            selectedRole = team.requiredRoles.firstOrNull() ?: "Developer"
                                            showApplyDialog = true
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Apply to Join Team")
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = when (userApp.status) {
                                            "APPROVED" -> Color(0xFFC8E6C9)
                                            "REJECTED" -> Color(0xFFFFCDD2)
                                            else -> Color(0xFFFFF9C4)
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Application: ${userApp.status}",
                                                    fontWeight = FontWeight.Bold,
                                                    color = when (userApp.status) {
                                                        "APPROVED" -> Color(0xFF1B5E20)
                                                        "REJECTED" -> Color(0xFFB71C1C)
                                                        else -> Color(0xFFF57F17)
                                                    }
                                                )
                                                Text("Applied role: ${userApp.role}", fontSize = 11.sp)
                                            }
                                            if (userApp.status == "PENDING") {
                                                TextButton(onClick = { viewModel.withdrawApplication(team.id) }) {
                                                    Text("Withdraw", color = Color.Red)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Apply dialog
    if (showApplyDialog) {
        AlertDialog(
            onDismissRequest = { showApplyDialog = false },
            title = { Text("Apply to Team") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Select the role you are applying for:")
                    
                    Box {
                        OutlinedButton(onClick = { showRoleMenu = true }) {
                            Text(selectedRole)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(expanded = showRoleMenu, onDismissRequest = { showRoleMenu = false }) {
                            val roles = uiState.team?.requiredRoles?.ifEmpty { listOf("Developer", "Designer", "Other") } ?: listOf("Developer")
                            roles.forEach { role ->
                                DropdownMenuItem(text = { Text(role) }, onClick = {
                                    selectedRole = role
                                    showRoleMenu = false
                                })
                            }
                        }
                    }

                    OutlinedTextField(
                        value = applyMessage,
                        onValueChange = { applyMessage = it },
                        label = { Text("Introduction & message") },
                        placeholder = { Text("Why do you want to join? Briefly state experience.") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.applyToTeam(uiState.team!!.id, selectedRole, applyMessage)
                        showApplyDialog = false
                    },
                    enabled = applyMessage.isNotBlank()
                ) {
                    Text("Send Application")
                }
            },
            dismissButton = {
                TextButton(onClick = { showApplyDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun TeamApplicationCard(
    app: TeamApplication,
    onRespond: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(app.userName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Applying for: ${app.role}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(app.message, fontSize = 13.sp)
            
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onRespond(true) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text("Accept")
                }
                OutlinedButton(
                    onClick = { onRespond(false) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                ) {
                    Text("Reject")
                }
            }
        }
    }
}
