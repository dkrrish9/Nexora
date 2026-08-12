package com.example.nexora.features.dashboard.presentation.developer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
                    0 -> RoleRequestsTabSection(
                        roleRequests = uiState.allRoleRequests,
                        userMap = uiState.userMap,
                        onApprove = viewModel::approveRoleRequest,
                        onReject = viewModel::rejectRoleRequest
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleRequestsTabSection(
    roleRequests: List<com.example.nexora.features.dashboard.domain.model.RoleRequest>,
    userMap: Map<String, User>,
    onApprove: (com.example.nexora.features.dashboard.domain.model.RoleRequest) -> Unit,
    onReject: (com.example.nexora.features.dashboard.domain.model.RoleRequest) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) }
    
    val pendingList = remember(roleRequests) { roleRequests.filter { it.status == com.example.nexora.features.dashboard.domain.model.RoleRequestStatus.PENDING }.sortedByDescending { it.createdAt } }
    val approvedList = remember(roleRequests) { roleRequests.filter { it.status == com.example.nexora.features.dashboard.domain.model.RoleRequestStatus.APPROVED }.sortedByDescending { it.reviewedAt ?: it.createdAt } }
    val rejectedList = remember(roleRequests) { roleRequests.filter { it.status == com.example.nexora.features.dashboard.domain.model.RoleRequestStatus.REJECTED }.sortedByDescending { it.reviewedAt ?: it.createdAt } }

    val subTabs = listOf(
        "Pending (${pendingList.size})",
        "Approved (${approvedList.size})",
        "Rejected (${rejectedList.size})"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        SecondaryTabRow(selectedTabIndex = subTab) {
            subTabs.forEachIndexed { index, title ->
                Tab(
                    selected = subTab == index,
                    onClick = { subTab = index },
                    text = { 
                        Text(
                            text = title, 
                            fontWeight = if (subTab == index) FontWeight.Bold else FontWeight.Normal
                        ) 
                    }
                )
            }
        }

        val currentList = when (subTab) {
            0 -> pendingList
            1 -> approvedList
            else -> rejectedList
        }

        val emptyText = when (subTab) {
            0 -> "No pending role requests."
            1 -> "No approved role requests."
            else -> "No rejected role requests."
        }

        if (currentList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = emptyText, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            var rejectingRequest by remember { mutableStateOf<com.example.nexora.features.dashboard.domain.model.RoleRequest?>(null) }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(currentList, key = { it.id }) { request ->
                    val user = userMap[request.userId]
                    val studentName = user?.name ?: request.userName.ifBlank { "Student" }
                    val rollNo = user?.rollNumber?.ifBlank { null } ?: user?.uid?.take(8)?.uppercase() ?: "N/A"
                    val email = user?.email?.ifBlank { null } ?: "N/A"
                    
                    val roleTitle = when (request.requestedRole.uppercase().trim()) {
                        "CR", "CLASS_REPRESENTATIVE" -> "Class Representative (CR)"
                        "MESS_COMMITTEE" -> "Mess Committee"
                        "EVENT_MANAGER" -> "Event Manager"
                        "SENIOR_EVENT_MANAGER" -> "Senior Event Manager"
                        "PLACEMENT_CELL" -> "Placement Cell"
                        else -> request.requestedRole.replace("_", " ").lowercase().split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                    }

                    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                    val requestedTime = dateFormat.format(Date(request.createdAt))
                    val reviewedTime = request.reviewedAt?.let { dateFormat.format(Date(it)) } ?: "N/A"

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = studentName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(text = "Roll No: $rollNo • $email", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                val (badgeBg, badgeFg, badgeText) = when (request.status) {
                                    com.example.nexora.features.dashboard.domain.model.RoleRequestStatus.APPROVED -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), "✓ APPROVED")
                                    com.example.nexora.features.dashboard.domain.model.RoleRequestStatus.REJECTED -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), "✕ REJECTED")
                                    else -> Triple(Color(0xFFFFF8E1), Color(0xFFF57F17), "⏳ PENDING")
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = badgeBg,
                                    modifier = Modifier.padding(start = 8.dp)
                                ) {
                                    Text(
                                        text = badgeText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeFg,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Requested Role: $roleTitle", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                            if (request.organization.isNotBlank()) {
                                Text(text = "Organization: ${request.organization}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (request.reason.isNotBlank()) {
                                Text(text = "Reason: ${request.reason}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Requested: $requestedTime", fontSize = 11.sp, color = Color.Gray)

                            if (request.status != com.example.nexora.features.dashboard.domain.model.RoleRequestStatus.PENDING) {
                                Text(
                                    text = "${if (request.status == com.example.nexora.features.dashboard.domain.model.RoleRequestStatus.APPROVED) "Approved" else "Rejected"}: $reviewedTime by ${request.reviewedBy ?: "Developer"}",
                                    fontSize = 11.sp,
                                    color = if (request.status == com.example.nexora.features.dashboard.domain.model.RoleRequestStatus.APPROVED) Color(0xFF2E7D32) else Color(0xFFC62828),
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            if (request.status == com.example.nexora.features.dashboard.domain.model.RoleRequestStatus.PENDING) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    OutlinedButton(
                                        onClick = { rejectingRequest = request },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                    ) {
                                        Text("Reject")
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = { onApprove(request) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Text("Approve")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            rejectingRequest?.let { req ->
                val rUser = userMap[req.userId]
                val sName = rUser?.name ?: req.userName.ifBlank { "Student" }
                AlertDialog(
                    onDismissRequest = { rejectingRequest = null },
                    title = { Text("Reject Role Request?") },
                    text = { Text("Are you sure you want to reject the request for '${req.requestedRole}' submitted by $sName?") },
                    confirmButton = {
                        Button(
                            onClick = {
                                onReject(req)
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
    }
}
