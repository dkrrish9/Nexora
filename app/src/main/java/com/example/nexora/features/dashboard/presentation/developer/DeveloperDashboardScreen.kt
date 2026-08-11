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
    val tabs = listOf("Role Requests", "Bug Reports", "App Reviews")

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
                    1 -> BugReportsList(
                        reports = uiState.bugReports,
                        onUpdateStatus = viewModel::updateFeedbackStatus,
                        onDelete = viewModel::deleteFeedback
                    )
                    2 -> AppReviewsList(
                        reviews = uiState.appReviews,
                        onDelete = viewModel::deleteFeedback
                    )
                }
            }
        }
    }
}

@Composable
fun BugReportsList(
    reports: List<com.example.nexora.features.dashboard.domain.model.AppFeedback>,
    onUpdateStatus: (String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    if (reports.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No bug reports.")
        }
        return
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items(reports) { report ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("User: ${report.userName}", fontWeight = FontWeight.Bold)
                        Text(report.status, color = if (report.status == "PENDING") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                    }
                    Text("Email: ${report.userEmail}", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(report.message, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        if (report.status == "PENDING") {
                            Button(onClick = { onUpdateStatus(report.id, "RESOLVED") }) {
                                Text("Mark Resolved")
                            }
                        } else {
                            TextButton(onClick = { onDelete(report.id) }) {
                                Text("Delete", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppReviewsList(
    reviews: List<com.example.nexora.features.dashboard.domain.model.AppFeedback>,
    onDelete: (String) -> Unit
) {
    if (reviews.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No app reviews.")
        }
        return
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items(reviews) { review ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("User: ${review.userName}", fontWeight = FontWeight.Bold)
                    Text("Rating: ${review.rating} / 5", color = Color(0xFFFFC107), fontWeight = FontWeight.Bold)
                    if (review.message.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(review.message, style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { onDelete(review.id) }) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }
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

