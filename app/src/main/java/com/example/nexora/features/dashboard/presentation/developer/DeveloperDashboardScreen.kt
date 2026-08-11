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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.data.model.User
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperDashboardScreen(
    onNavigateBack: () -> Unit,
    viewModel: DeveloperDashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Pending Requests", "Assign Roles", "Testing")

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
                    2 -> TestingTab()
                }
            }
        }
    }
}

@Composable
fun TestingTab() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var isTriggered by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (!isTriggered) {
            Button(onClick = {
                val workRequest = androidx.work.OneTimeWorkRequestBuilder<com.example.nexora.features.academics.data.worker.BackgroundSyncWorker>().build()
                androidx.work.WorkManager.getInstance(context).enqueue(workRequest)
                isTriggered = true
            }) {
                Text("Force Run Background Sync (Alarms)")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Clicking this will instantly run the BackgroundSyncWorker.\n" +
                "Any pending notifications (Events in <30 mins, Assignments in <24h) will instantly pop up.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        } else {
            Text("Background Sync Triggered!", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Check your notifications panel.")
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { isTriggered = false }) {
                Text("Run Again")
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
    var verifyingRequest by remember { mutableStateOf<Pair<User, String>?>(null) }
    var rejectingRequest by remember { mutableStateOf<Pair<User, String>?>(null) }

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
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = user.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "PENDING",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            val rollNo = if (user.rollNumber.isNotBlank()) user.rollNumber else user.uid.take(8).uppercase()
                            Text(text = "Roll Number: $rollNo • ${user.year} Year • ${user.branch}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = "Requested Role: $roleRequest", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                            val org = if (user.branch.isNotBlank()) user.branch else "Nexora Campus"
                            Text(text = "Organization: $org", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            
                            val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                            val subTime = dateFormat.format(Date())
                            Text(text = "Submitted: $subTime", fontSize = 11.sp, color = Color.Gray)
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                OutlinedButton(onClick = { verifyingRequest = Pair(user, roleRequest) }) {
                                    Text("Verify")
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                TextButton(onClick = { rejectingRequest = Pair(user, roleRequest) }) {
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

    verifyingRequest?.let { (user, roleReq) ->
        AlertDialog(
            onDismissRequest = { verifyingRequest = null },
            title = { Text("Verify Role Request", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Student Details", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("Name: ${user.name}")
                    Text("Roll No: ${user.rollNumber.ifBlank { user.uid.take(8).uppercase() }}")
                    Text("Branch: ${user.branch.ifBlank { "N/A" }} • Year: ${user.year}")
                    Text("Email: ${user.email}")
                    if (user.hostelName.isNotBlank()) Text("Hostel: ${user.hostelName} - ${user.roomNumber}")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Requested Role: $roleReq", fontWeight = FontWeight.Bold)
                    Text("Status: PENDING Verification")
                }
            },
            confirmButton = {
                Button(onClick = {
                    onApprove(user, roleReq)
                    verifyingRequest = null
                }) {
                    Text("Approve Request")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    rejectingRequest = Pair(user, roleReq)
                    verifyingRequest = null
                }) {
                    Text("Reject", color = MaterialTheme.colorScheme.error)
                }
            }
        )
    }

    rejectingRequest?.let { (user, roleReq) ->
        AlertDialog(
            onDismissRequest = { rejectingRequest = null },
            title = { Text("Reject Role Request?") },
            text = { Text("Are you sure you want to reject the role request '$roleReq' for ${user.name}?") },
            confirmButton = {
                Button(
                    onClick = {
                        onReject(user, roleReq)
                        rejectingRequest = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Reject")
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectingRequest = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

val AVAILABLE_ROLES = listOf(
    "Developer", "super_admin", "CR", "MessCommittee", "event_manager", "senior_event_manager", "PlacementCell"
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
