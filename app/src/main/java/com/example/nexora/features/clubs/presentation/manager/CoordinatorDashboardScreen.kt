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

    val tabs = listOf(
        "Overview", "Applications", "Members", "Announcements",
        "Discussions", "Tasks", "Attendance", "Projects",
        "Gallery", "Wall of Fame"
    )

    Scaffold(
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
                "Applications" -> ApplicationsTab(uiState, viewModel)
                "Members" -> MembersTab(uiState, viewModel)
                "Announcements" -> AnnouncementsTab(uiState, viewModel)
                "Discussions" -> DiscussionsTab(uiState, viewModel)
                "Tasks" -> TasksTab(uiState, viewModel)
                "Attendance" -> AttendanceTab(uiState, viewModel)
                "Projects" -> ProjectsTab(uiState, viewModel)
                "Gallery" -> GalleryTab(uiState, viewModel)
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
                StatCard("Pending", uiState.applications.count { it.status == ApplicationStatus.PENDING }.toString(), Color(0xFFFF9800), Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Discussions", uiState.discussions.size.toString(), Color(0xFF4CAF50), Modifier.weight(1f))
                StatCard("Tasks", uiState.tasks.count { it.status != TaskStatus.COMPLETED }.toString(), Color(0xFFF44336), Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Announcements", uiState.announcements.size.toString(), Color(0xFF2196F3), Modifier.weight(1f))
                StatCard("Projects", uiState.projects.size.toString(), Color(0xFF9C27B0), Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Gallery", uiState.gallery.size.toString(), Color(0xFF00BCD4), Modifier.weight(1f))
                StatCard("Achievements", uiState.wallOfFame.size.toString(), Color(0xFFFFC107), Modifier.weight(1f))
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
                    Text("Applicant: ${app.userId}", fontWeight = FontWeight.SemiBold)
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

            if (app.status == ApplicationStatus.PENDING && permissions.canApproveMembers) {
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

// ── Members Tab ──────────────────────────────────────────────────────
@Composable
private fun MembersTab(uiState: DashboardUiState, viewModel: CoordinatorDashboardViewModel) {
    var searchQuery by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            placeholder = { Text("Search members...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        val activeMembers = uiState.members
            .filter { it.status == MemberStatus.ACTIVE }
            .filter { searchQuery.isEmpty() || it.displayName.contains(searchQuery, ignoreCase = true) || it.userId.contains(searchQuery, ignoreCase = true) }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(activeMembers) { member ->
                MemberCard(member, viewModel, uiState.permissions)
            }
        }
    }
}

@Composable
private fun MemberCard(member: OrgMember, viewModel: CoordinatorDashboardViewModel, permissions: RolePermissions) {
    var showActions by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        onClick = { showActions = !showActions }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.tertiaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(member.displayName.take(1).uppercase().ifEmpty { "?" }, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(member.displayName.ifEmpty { member.userId }, fontWeight = FontWeight.SemiBold)
                    Text(member.role.name.replace("_", " "), fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    if (member.rollNumber.isNotEmpty()) {
                        Text("${member.rollNumber} • ${member.branch} • Year ${member.year}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("${member.contributionScore}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("pts", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (showActions && permissions.canPromoteMembers) {
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (member.role != OrgRole.WING_COORDINATOR) {
                        val nextRole = when (member.role) {
                            OrgRole.VOLUNTEER -> OrgRole.MEMBER
                            OrgRole.MEMBER -> OrgRole.SENIOR_MEMBER
                            OrgRole.SENIOR_MEMBER -> OrgRole.WING_COORDINATOR
                            else -> null
                        }
                        nextRole?.let { role ->
                            OutlinedButton(onClick = { viewModel.promoteMember(member, role) }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Promote", fontSize = 12.sp)
                            }
                        }
                    }
                    if (permissions.canRemoveMembers) {
                        OutlinedButton(
                            onClick = { viewModel.removeMember(member) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF44336)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PersonRemove, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Remove", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// ── Announcements Tab ──────────────────────────────────────────────────
@Composable
private fun AnnouncementsTab(uiState: DashboardUiState, viewModel: CoordinatorDashboardViewModel) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.announcements.sortedByDescending { it.isPinned }) { announcement ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (announcement.isPinned) Icon(Icons.Default.PushPin, contentDescription = null, tint = Color(0xFFFF5252), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(announcement.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(announcement.content, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            if (uiState.permissions.canPinAnnouncements) {
                                IconButton(onClick = { viewModel.pinAnnouncement(announcement) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.PushPin, contentDescription = "Pin", modifier = Modifier.size(16.dp))
                                }
                            }
                            if (uiState.permissions.canDeleteAnnouncements) {
                                IconButton(onClick = { viewModel.deleteAnnouncement(announcement) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFF44336), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.permissions.canCreateAnnouncements) {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Announcement")
            }
        }
    }

    if (showCreateDialog) {
        CreateAnnouncementDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title, content, pinned ->
                viewModel.createAnnouncement(title, content, pinned)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CreateAnnouncementDialog(onDismiss: () -> Unit, onCreate: (String, String, Boolean) -> Unit) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isPinned by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Announcement") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Content") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPinned, onCheckedChange = { isPinned = it })
                    Text("Pin this announcement")
                }
            }
        },
        confirmButton = { TextButton(onClick = { if (title.isNotBlank() && content.isNotBlank()) onCreate(title, content, isPinned) }) { Text("Publish") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

// ── Discussions Tab ──────────────────────────────────────────────────
@Composable
private fun DiscussionsTab(uiState: DashboardUiState, viewModel: CoordinatorDashboardViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Discussion Moderation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(uiState.discussions) { discussion ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (discussion.isPinned) Icon(Icons.Default.PushPin, contentDescription = null, tint = Color(0xFF2196F3), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(discussion.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${discussion.upvotes} ↑", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    Text("by ${discussion.authorName}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(discussion.content, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (uiState.permissions.canModerateDiscussions) {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            IconButton(onClick = { viewModel.pinDiscussion(discussion) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.PushPin, contentDescription = "Pin", modifier = Modifier.size(16.dp))
                            }
                            IconButton(onClick = { viewModel.deleteDiscussion(discussion) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFF44336), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Tasks Tab ──────────────────────────────────────────────────────
@Composable
private fun TasksTab(uiState: DashboardUiState, viewModel: CoordinatorDashboardViewModel) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Task Management", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(uiState.tasks) { task ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(task.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            AssistChip(
                                onClick = {},
                                label = { Text(task.status.name, fontSize = 11.sp) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = when (task.status) {
                                        TaskStatus.PENDING -> Color(0xFFFFF3E0)
                                        TaskStatus.IN_PROGRESS -> Color(0xFFE3F2FD)
                                        TaskStatus.COMPLETED -> Color(0xFFE8F5E9)
                                        TaskStatus.LATE -> Color(0xFFFFEBEE)
                                    }
                                )
                            )
                        }
                        Text(task.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                        Spacer(Modifier.height(4.dp))
                        Text("Assigned to: ${task.assignedToName}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        val deadlineStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(task.deadline))
                        Text("Deadline: $deadlineStr", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (uiState.permissions.canAssignTasks && task.status != TaskStatus.COMPLETED) {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (task.status == TaskStatus.PENDING) {
                                    OutlinedButton(onClick = { viewModel.updateTaskStatus(task, TaskStatus.IN_PROGRESS) }) { Text("Start", fontSize = 12.sp) }
                                }
                                if (task.status == TaskStatus.IN_PROGRESS) {
                                    Button(onClick = { viewModel.updateTaskStatus(task, TaskStatus.COMPLETED) }) { Text("Complete", fontSize = 12.sp) }
                                }
                                IconButton(onClick = { viewModel.deleteTask(task) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFF44336))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.permissions.canAssignTasks) {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) { Icon(Icons.Default.Add, contentDescription = "Create Task") }
        }
    }

    if (showCreateDialog) {
        CreateTaskDialog(
            members = uiState.members.filter { it.status == MemberStatus.ACTIVE },
            onDismiss = { showCreateDialog = false },
            onCreate = { title, desc, assignTo, assignName, deadline ->
                viewModel.createTask(title, desc, assignTo, assignName, deadline)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CreateTaskDialog(members: List<OrgMember>, onDismiss: () -> Unit, onCreate: (String, String, String, String, Long) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedMember by remember { mutableStateOf<OrgMember?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Text("Assign to:", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                members.take(5).forEach { member ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        RadioButton(selected = selectedMember == member, onClick = { selectedMember = member })
                        Text(member.displayName.ifEmpty { member.userId }, fontSize = 13.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isNotBlank() && selectedMember != null) {
                    onCreate(title, description, selectedMember!!.userId, selectedMember!!.displayName.ifEmpty { selectedMember!!.userId },
                        System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000) // default 1 week deadline
                }
            }) { Text("Assign") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

// ── Attendance Tab ──────────────────────────────────────────────────
@Composable
private fun AttendanceTab(uiState: DashboardUiState, viewModel: CoordinatorDashboardViewModel) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Attendance Sessions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            if (uiState.attendanceSessions.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("No attendance sessions yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            items(uiState.attendanceSessions) { session ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(session.title, fontWeight = FontWeight.Bold)
                        val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(session.date))
                        Text("$dateStr • ${session.sessionType.name.replace("_", " ")}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        if (uiState.permissions.canMarkAttendance) {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) { Icon(Icons.Default.Add, contentDescription = "New Session") }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var sessionType by remember { mutableStateOf(AttendanceSessionType.MEETING) }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("New Attendance Session") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Session Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Type:", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    AttendanceSessionType.entries.forEach { type ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = sessionType == type, onClick = { sessionType = type })
                            Text(type.name.replace("_", " "), fontSize = 13.sp)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { if (title.isNotBlank()) { viewModel.createAttendanceSession(title, sessionType); showCreateDialog = false } }) { Text("Create") } },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } }
        )
    }
}

// ── Projects Tab ──────────────────────────────────────────────────────
@Composable
private fun ProjectsTab(uiState: DashboardUiState, viewModel: CoordinatorDashboardViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Project Management", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(uiState.projects) { project ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(project.title, fontWeight = FontWeight.Bold)
                    Text(project.description, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (project.technologies.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Tech: ${project.technologies.joinToString(", ")}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    if (uiState.permissions.canManageProjects) {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            IconButton(onClick = { viewModel.deleteProject(project) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFF44336))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Gallery Tab ──────────────────────────────────────────────────────
@Composable
private fun GalleryTab(uiState: DashboardUiState, viewModel: CoordinatorDashboardViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Gallery Management (${uiState.gallery.size} items)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(uiState.gallery) { media ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(media.albumName, fontWeight = FontWeight.SemiBold)
                        val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(media.timestamp))
                        Text(dateStr, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (uiState.permissions.canManageGallery) {
                        IconButton(onClick = { viewModel.deleteGalleryMedia(media) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFF44336))
                        }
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
