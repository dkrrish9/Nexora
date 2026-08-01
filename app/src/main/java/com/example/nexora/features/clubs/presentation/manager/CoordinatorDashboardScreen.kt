package com.example.nexora.features.clubs.presentation.manager

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.clubs.domain.model.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoordinatorDashboardScreen(
    onNavigateBack: () -> Unit,
    viewModel: CoordinatorDashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    
    LaunchedEffect(uiState.error, uiState.successMessage) {
        if (uiState.error != null) {
            snackbarHostState.showSnackbar(uiState.error!!)
            viewModel.clearMessages()
        }
        if (uiState.successMessage != null) {
            snackbarHostState.showSnackbar(uiState.successMessage!!)
            viewModel.clearMessages()
        }
    }

    val tabs = remember(uiState.permissions) {
        val list = mutableListOf<String>()
        if (uiState.permissions.canManageRecruitment) {
            list.addAll(listOf("Overview", "Recruitment", "Applications", "Volunteer Requests", "Wall of Fame"))
        } else if (uiState.permissions.canManageApplications) {
            list.addAll(listOf("Applications", "Volunteer Requests"))
        } else {
            list.add("Overview")
        }
        list
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            uiState.orgName.ifEmpty { "Dashboard" },
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        uiState.currentUserRole?.let { role ->
                            Text(
                                role.name.replace("_", " "),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontSize = 13.sp) }
                    )
                }
            }

            when (tabs[selectedTab]) {
                "Overview" -> OverviewTab(uiState)
                "Recruitment" -> RecruitmentTab(uiState, viewModel)
                "Applications" -> ApplicationsTab(uiState, viewModel)
                "Volunteer Requests" -> VolunteerRequestsTab(uiState, viewModel)
                "Wall of Fame" -> WallOfFameTab(uiState, viewModel)
            }
        }
    }
}

// ── Overview Tab ──────────────────────────────────────────────────────
@Composable
private fun OverviewTab(uiState: DashboardUiState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Analytics", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Members", uiState.members.count { it.status == MemberStatus.ACTIVE }.toString(), Color(0xFF6200EE), Modifier.weight(1f))
                StatCard("Discussions", uiState.discussions.size.toString(), Color(0xFF4CAF50), Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Announcements", uiState.announcements.size.toString(), Color(0xFF2196F3), Modifier.weight(1f))
                StatCard("Gallery", uiState.gallery.size.toString(), Color(0xFF00BCD4), Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Achievements", uiState.wallOfFame.size.toString(), Color(0xFFFFC107), Modifier.weight(0.5f))
                Spacer(Modifier.weight(0.5f))
            }
        }

        // Top contributors
        if (uiState.members.isNotEmpty()) {
            item {
                Text("Top Contributors", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            }
            val topMembers = uiState.members.filter { it.status == MemberStatus.ACTIVE }.sortedByDescending { it.contributionScore }.take(5)
            items(topMembers) { member ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(36.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(member.displayName.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(member.displayName.ifEmpty { member.userId }, fontWeight = FontWeight.Medium)
                            Text(member.role.name.replace("_", " "), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("${member.contributionScore} pts", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = color)
            Text(label, fontSize = 13.sp, color = color.copy(alpha = 0.8f))
        }
    }
}

// ── Volunteer Requests Tab ───────────────────────────────────────────
@Composable
private fun VolunteerRequestsTab(uiState: DashboardUiState, viewModel: CoordinatorDashboardViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (uiState.volunteerRequests.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("No pending volunteer requests.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        items(uiState.volunteerRequests) { request ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Student: ${request.userName}", fontWeight = FontWeight.Bold)
                    Text(text = "Reason: ${request.reason}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { viewModel.rejectVolunteerRequest(request) }) {
                            Text("Reject", color = MaterialTheme.colorScheme.error)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = { viewModel.approveVolunteerRequest(request) }) {
                            Text("Approve")
                        }
                    }
                }
            }
        }
    }
}

// ── Applications Tab ──────────────────────────────────────────────────
@Composable
private fun ApplicationsTab(uiState: DashboardUiState, viewModel: CoordinatorDashboardViewModel) {
    var filterStatus by remember { mutableStateOf<ApplicationStatus?>(ApplicationStatus.PENDING) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = filterStatus == ApplicationStatus.PENDING, onClick = { filterStatus = ApplicationStatus.PENDING }, label = { Text("Pending") })
            FilterChip(selected = filterStatus == ApplicationStatus.APPROVED, onClick = { filterStatus = ApplicationStatus.APPROVED }, label = { Text("Approved") })
            FilterChip(selected = filterStatus == ApplicationStatus.REJECTED, onClick = { filterStatus = ApplicationStatus.REJECTED }, label = { Text("Rejected") })
            FilterChip(selected = filterStatus == null, onClick = { filterStatus = null }, label = { Text("All") })
        }

        val filtered = if (filterStatus != null) uiState.applications.filter { it.status == filterStatus } else uiState.applications

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("No applications found", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            items(filtered) { app ->
                ApplicationManagementCard(app, viewModel, uiState.permissions)
            }
        }
    }
}

@Composable
private fun ApplicationManagementCard(app: OrgApplication, viewModel: CoordinatorDashboardViewModel, permissions: RolePermissions) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(app.userId.take(2).uppercase(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Applicant: ${app.applicantName.ifEmpty { app.userId }}", fontWeight = FontWeight.SemiBold)
                    Text("Target Role: ${app.targetRole.name.replace("_", " ")}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(app.appliedAt))
                    Text("Applied: $dateStr", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                AssistChip(
                    onClick = {},
                    label = { Text(app.status.name, fontSize = 11.sp) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = when (app.status) {
                            ApplicationStatus.PENDING -> Color(0xFFFFF3E0)
                            ApplicationStatus.APPROVED -> Color(0xFFE8F5E9)
                            ApplicationStatus.REJECTED -> Color(0xFFFFEBEE)
                        }
                    )
                )
            }

            if (app.answers.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                app.answers.forEach { (key, value) ->
                    Text("$key: $value", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }

            if (app.resumeUrl.isNotEmpty() || app.githubUrl.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (app.resumeUrl.isNotEmpty()) AssistChip(onClick = {}, label = { Text("Resume", fontSize = 11.sp) })
                    if (app.githubUrl.isNotEmpty()) AssistChip(onClick = {}, label = { Text("GitHub", fontSize = 11.sp) })
                    if (app.portfolioUrl.isNotEmpty()) AssistChip(onClick = {}, label = { Text("Portfolio", fontSize = 11.sp) })
                }
            }

            if (app.status == ApplicationStatus.PENDING && permissions.canManageApplications) {
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(onClick = { viewModel.rejectApplication(app) }, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF44336))) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reject")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { viewModel.approveApplication(app) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Approve")
                    }
                }
            }
        }
    }
}



// ── Wall of Fame Tab ──────────────────────────────────────────────────
@Composable
private fun WallOfFameTab(uiState: DashboardUiState, viewModel: CoordinatorDashboardViewModel) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Wall of Fame Management", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(uiState.wallOfFame) { entry ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(32.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.studentName, fontWeight = FontWeight.Bold)
                            Text(entry.title, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                            Text(entry.achievement, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(entry.year, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (uiState.permissions.canManageWallOfFame) {
                            IconButton(onClick = { viewModel.deleteWallOfFameEntry(entry) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFF44336))
                            }
                        }
                    }
                }
            }
        }

        if (uiState.permissions.canManageWallOfFame) {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) { Icon(Icons.Default.Add, contentDescription = "Add Achievement") }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var studentName by remember { mutableStateOf("") }
        var achievement by remember { mutableStateOf("") }
        var year by remember { mutableStateOf("2026") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Add Achievement") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = studentName, onValueChange = { studentName = it }, label = { Text("Student Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title (e.g., ICPC Finalist)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = achievement, onValueChange = { achievement = it }, label = { Text("Achievement Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("Year") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (studentName.isNotBlank() && title.isNotBlank()) {
                        viewModel.addWallOfFameEntry(title, studentName, achievement, year)
                        showCreateDialog = false
                    }
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } }
        )
    }
}

// ── Recruitment Tab ──────────────────────────────────────────────────────
@Composable
private fun RecruitmentTab(uiState: DashboardUiState, viewModel: CoordinatorDashboardViewModel) {
    var cycleStatus by remember(uiState.currentCycle) { mutableStateOf(uiState.currentCycle?.status ?: uiState.recruitmentStatus) }
    var targetRole by remember(uiState.currentCycle) { mutableStateOf(uiState.currentCycle?.targetRole ?: OrgRole.VOLUNTEER) }
    var requiredRole by remember(uiState.currentCycle) { mutableStateOf(uiState.currentCycle?.requiredCurrentRole) }
    var description by remember(uiState.currentCycle) { mutableStateOf(uiState.currentCycle?.description ?: "") }
    var questions by remember(uiState.currentCycle) { mutableStateOf(uiState.currentCycle?.customQuestions?.joinToString("\n") ?: "") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Text("Manage Recruitment Cycle", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        
        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Recruitment Status", fontWeight = FontWeight.SemiBold)
                    
                    val options = listOf(
                        RecruitmentStatus.OPEN to "Open",
                        RecruitmentStatus.CLOSED to "Closed",
                        RecruitmentStatus.COMING_SOON to "Coming Soon",
                        RecruitmentStatus.PAUSED to "Paused"
                    )
                    
                    options.forEach { (status, label) ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            RadioButton(
                                selected = cycleStatus == status,
                                onClick = { cycleStatus = status },
                                enabled = uiState.permissions.canManageRecruitment
                            )
                            Text(label, modifier = Modifier.padding(start = 8.dp))
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text("Role Configurations", fontWeight = FontWeight.SemiBold)

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Recruitment Description") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    OutlinedTextField(
                        value = questions,
                        onValueChange = { questions = it },
                        label = { Text("Custom Questions (One per line)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        maxLines = 10
                    )

                    Spacer(Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val cycleId = uiState.currentCycle?.cycleId ?: java.util.UUID.randomUUID().toString()
                            val cycle = RecruitmentCycle(
                                cycleId = cycleId,
                                orgId = viewModel.childOrgId?.takeIf { it != "none" } ?: viewModel.orgId,
                                status = cycleStatus,
                                targetRole = targetRole,
                                requiredCurrentRole = requiredRole,
                                description = description,
                                customQuestions = questions.split("\n").filter { it.isNotBlank() }.map { it.trim() },
                                updatedBy = uiState.currentUserRole?.name ?: ""
                            )
                            viewModel.saveRecruitmentCycle(cycle)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = uiState.permissions.canManageRecruitment
                    ) {
                        Text("Save Recruitment Cycle")
                    }
                }
            }
        }
    }
}


