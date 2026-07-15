package com.example.nexora.features.dashboard.presentation.developer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.data.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperDashboardScreen(
    onNavigateBack: () -> Unit,
    viewModel: DeveloperDashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Pending Requests", "Assign Roles")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Developer Dashboard", fontWeight = FontWeight.Bold) },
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
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.error != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Error: ${uiState.error}", color = MaterialTheme.colorScheme.error)
                }
            } else {
                when (selectedTab) {
                    0 -> PendingRequestsList(
                        users = uiState.pendingRequestsUsers,
                        onApprove = viewModel::approveRequest,
                        onReject = viewModel::rejectRequest
                    )
                    1 -> AssignRolesList(
                        users = uiState.users,
                        onAssign = viewModel::assignManualRoles
                    )
                }
            }
        }
    }
}

@Composable
fun PendingRequestsList(
    users: List<User>,
    onApprove: (User, String) -> Unit,
    onReject: (User, String) -> Unit
) {
    if (users.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No pending role requests.")
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(users) { user ->
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                user.pendingRoleRequests.forEach { roleRequest ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "User: ${user.name} (${user.email})", fontWeight = FontWeight.Bold)
                            Text(text = "Requested Role: $roleRequest", style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { onReject(user, roleRequest) }) {
                                    Text("Reject", color = MaterialTheme.colorScheme.error)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(onClick = { onApprove(user, roleRequest) }) {
                                    Text("Approve")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

val AVAILABLE_ROLES = listOf(
    "Developer", "super_admin",
    "CR", "MessCommittee", "ClubManager", "PlacementCell",
    "axios_overall_coordinator"
) + listOf("cp", "appdev", "webdev", "foss", "infosec", "ml", "web3", "design").flatMap { wing ->
    listOf(
        "coordinator_axios_$wing",
        "senior_member_axios_$wing",
        "member_axios_$wing",
        "volunteer_axios_$wing",
        "applicant_axios_$wing"
    )
} + listOf(
    "cultural_overall_coordinator"
) + listOf("goonj", "zephyr", "crotonia", "estrella", "utkrisht", "afterdark").flatMap { club ->
    listOf(
        "coordinator_$club",
        "senior_member_$club",
        "member_$club",
        "volunteer_$club",
        "applicant_$club"
    )
} + listOf(
    "placement_coordinator", "placement_incharge"
)

@Composable
fun AssignRolesList(
    users: List<User>,
    onAssign: (User, List<String>) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    
    val filteredUsers = users.filter { 
        it.email.contains(searchQuery, ignoreCase = true) || 
        it.name.contains(searchQuery, ignoreCase = true) ||
        it.rollNumber.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search by name, email, or roll no.") },
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredUsers) { user ->
                var showDialog by remember { mutableStateOf(false) }
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = user.name, fontWeight = FontWeight.Bold)
                            Text(text = user.email, style = MaterialTheme.typography.bodySmall)
                            Text(text = "Roles: ${user.roles.joinToString()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Button(onClick = { showDialog = true }) {
                            Text("Assign")
                        }
                    }
                }

                if (showDialog) {
                    val selectedRoles = remember(user.roles) { mutableStateListOf(*user.roles.toTypedArray()) }
                    
                    AlertDialog(
                        onDismissRequest = { showDialog = false },
                        title = { Text("Assign Roles") },
                        text = {
                            Column {
                                Text("Select roles to assign to ${user.name}:")
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyColumn(
                                    modifier = Modifier.heightIn(max = 300.dp)
                                ) {
                                    items(AVAILABLE_ROLES) { role ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth().clickable {
                                                if (selectedRoles.contains(role)) selectedRoles.remove(role)
                                                else selectedRoles.add(role)
                                            }.padding(vertical = 4.dp)
                                        ) {
                                            Checkbox(
                                                checked = selectedRoles.contains(role),
                                                onCheckedChange = { checked ->
                                                    if (checked) selectedRoles.add(role)
                                                    else selectedRoles.remove(role)
                                                }
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(text = role)
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    if (selectedRoles.isNotEmpty()) {
                                        onAssign(user, selectedRoles.toList())
                                        showDialog = false
                                    }
                                }
                            ) {
                                Text("Assign")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDialog = false }) {
                                Text("Cancel")
                            }
                        }
                    )
                }
            }
        }
    }
}
