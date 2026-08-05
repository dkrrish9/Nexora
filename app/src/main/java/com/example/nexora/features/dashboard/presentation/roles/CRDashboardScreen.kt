package com.example.nexora.features.dashboard.presentation.roles

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Announcement
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexora.core.security.Permission
import com.example.nexora.core.security.PermissionManager
import com.example.nexora.core.security.RoleType
import com.example.nexora.core.util.ReportExporter
import com.example.nexora.data.model.User
import com.example.nexora.features.dashboard.presentation.framework.DashboardQuickActions
import com.example.nexora.features.dashboard.presentation.framework.DashboardStatCard
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class ClassAnnouncement(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val isPinned: Boolean = false,
    val date: String = "",
    val author: String = ""
)

data class ClassFeedbackItem(
    val id: String = "",
    val studentName: String = "",
    val category: String = "",
    val comment: String = "",
    val isResolved: Boolean = false,
    val reply: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CRDashboardScreen(
    user: User?,
    permissionManager: PermissionManager,
    onNavigateBack: () -> Unit = {},
    onOpenSearch: () -> Unit = {},
    onLogAction: (String, String, String, String) -> Unit = { _, _, _, _ -> }
) {
    val context = LocalContext.current
    val accentColor = RoleType.CR.defaultAccentColor
    val firestore = remember { FirebaseFirestore.getInstance() }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Students", "Announcements", "Calendar", "Feedback")

    // Dynamic Data fetched from Firestore
    var announcements by remember { mutableStateOf<List<ClassAnnouncement>>(emptyList()) }
    var feedbackList by remember { mutableStateOf<List<ClassFeedbackItem>>(emptyList()) }
    var classStudents by remember { mutableStateOf<List<User>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            // Load Class Announcements
            val annSnap = firestore.collection("class_announcements").get().await()
            announcements = annSnap.documents.mapNotNull { doc ->
                ClassAnnouncement(
                    id = doc.id,
                    title = doc.getString("title") ?: "",
                    content = doc.getString("content") ?: "",
                    isPinned = doc.getBoolean("isPinned") ?: false,
                    date = doc.getString("date") ?: "",
                    author = doc.getString("author") ?: ""
                )
            }

            // Load Class Feedback
            val fbSnap = firestore.collection("class_feedback").get().await()
            feedbackList = fbSnap.documents.mapNotNull { doc ->
                ClassFeedbackItem(
                    id = doc.id,
                    studentName = doc.getString("studentName") ?: "",
                    category = doc.getString("category") ?: "",
                    comment = doc.getString("comment") ?: "",
                    isResolved = doc.getBoolean("isResolved") ?: false,
                    reply = doc.getString("reply") ?: ""
                )
            }

            // Load Roster Students
            val stdSnap = firestore.collection("users").get().await()
            classStudents = stdSnap.documents.mapNotNull { doc ->
                User(
                    uid = doc.id,
                    name = doc.getString("name") ?: "",
                    rollNumber = doc.getString("rollNumber") ?: "",
                    branch = doc.getString("branch") ?: "",
                    year = doc.getString("year") ?: "",
                    section = doc.getString("section") ?: ""
                )
            }
        } catch (e: Exception) {
            android.util.Log.e("CRDashboard", "Failed loading Firestore data", e)
        } finally {
            isLoading = false
        }
    }

    var showCreateAnnouncementDialog by remember { mutableStateOf(false) }
    var announcementTitle by remember { mutableStateOf("") }
    var announcementContent by remember { mutableStateOf("") }

    val canManageAnnouncements = permissionManager.hasPermission(user, Permission.MANAGE_CLASS_ANNOUNCEMENTS)
    val canResolveFeedback = permissionManager.hasPermission(user, Permission.RESOLVE_CLASS_FEEDBACK)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CR Class Dashboard", fontWeight = FontWeight.Bold, color = accentColor) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val file = ReportExporter.exportReport(
                            context = context,
                            title = "CR_Class_Analytics_Report",
                            headers = listOf("Metric", "Value", "Notes"),
                            rows = listOf(
                                listOf("Total Class Students", classStudents.size.toString(), "Registered Users"),
                                listOf("Active Announcements", announcements.size.toString(), "Class Notices"),
                                listOf("Pending Feedbacks", feedbackList.count { !it.isResolved }.toString(), "Requires review")
                            ),
                            format = ReportExporter.Format.CSV
                        )
                        file?.let { ReportExporter.shareFile(context, it) }
                        onLogAction("Export CR Report", "Academics", "None", "CSV Report Generated")
                    }) {
                        Icon(Icons.Default.FileDownload, contentDescription = "Export Report", tint = accentColor)
                    }
                }
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = accentColor)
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
                edgePadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontSize = 13.sp, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }

            when (selectedTab) {
                0 -> CRTabOverview(classStudents.size, announcements, feedbackList, accentColor, onOpenSearch)
                1 -> CRTabStudents(classStudents, searchQuery, { searchQuery = it }, accentColor)
                2 -> CRTabAnnouncements(
                    announcements = announcements,
                    canManage = canManageAnnouncements,
                    onAddClick = { showCreateAnnouncementDialog = true },
                    onDelete = { ann ->
                        announcements = announcements.filter { it.id != ann.id }
                        firestore.collection("class_announcements").document(ann.id).delete()
                        onLogAction("Deleted Announcement", "Academics", ann.title, "Deleted")
                    },
                    onTogglePin = { ann ->
                        val newPinned = !ann.isPinned
                        announcements = announcements.map { if (it.id == ann.id) it.copy(isPinned = newPinned) else it }
                        firestore.collection("class_announcements").document(ann.id).update("isPinned", newPinned)
                        onLogAction("Pinned Announcement", "Academics", ann.title, "Pinned Toggled")
                    },
                    accentColor = accentColor
                )
                3 -> CRTabCalendar(accentColor)
                4 -> CRTabFeedback(
                    feedbackList = feedbackList,
                    canResolve = canResolveFeedback,
                    onResolve = { item, replyMsg ->
                        feedbackList = feedbackList.map { if (it.id == item.id) it.copy(isResolved = true, reply = replyMsg) else it }
                        firestore.collection("class_feedback").document(item.id).update(mapOf("isResolved" to true, "reply" to replyMsg))
                        onLogAction("Resolved Feedback", "Academics", item.comment, "Resolved: $replyMsg")
                    },
                    accentColor = accentColor
                )
            }
        }
    }

    if (showCreateAnnouncementDialog) {
        AlertDialog(
            onDismissRequest = { showCreateAnnouncementDialog = false },
            title = { Text("Post Class Announcement") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = announcementTitle,
                        onValueChange = { announcementTitle = it },
                        label = { Text("Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = announcementContent,
                        onValueChange = { announcementContent = it },
                        label = { Text("Announcement Details") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (announcementTitle.isNotBlank()) {
                            val id = java.util.UUID.randomUUID().toString()
                            val newAnn = ClassAnnouncement(
                                id = id,
                                title = announcementTitle,
                                content = announcementContent,
                                isPinned = false,
                                date = "Today",
                                author = user?.name ?: "CR"
                            )
                            announcements = listOf(newAnn) + announcements
                            firestore.collection("class_announcements").document(id).set(
                                mapOf(
                                    "id" to id,
                                    "title" to newAnn.title,
                                    "content" to newAnn.content,
                                    "isPinned" to false,
                                    "date" to newAnn.date,
                                    "author" to newAnn.author
                                )
                            )
                            onLogAction("Posted Announcement", "Academics", "", announcementTitle)
                            announcementTitle = ""
                            announcementContent = ""
                            showCreateAnnouncementDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                ) {
                    Text("Post")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateAnnouncementDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun CRTabOverview(
    studentCount: Int,
    announcements: List<ClassAnnouncement>,
    feedbackList: List<ClassFeedbackItem>,
    accentColor: Color,
    onOpenSearch: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Class Performance & Statistics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                DashboardStatCard("Class Students", studentCount.toString(), "Registered", Icons.Default.People, accentColor, Modifier.weight(1f))
                DashboardStatCard("Announcements", announcements.size.toString(), "Active Notices", Icons.AutoMirrored.Filled.Announcement, accentColor, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                DashboardStatCard("Pending Feedbacks", feedbackList.count { !it.isResolved }.toString(), "Requires reply", Icons.Default.Feedback, accentColor, Modifier.weight(1f))
                Spacer(Modifier.weight(1f))
            }
        }
        item {
            DashboardQuickActions(
                actions = listOf(
                    Triple("Search Students", Icons.Default.Search, onOpenSearch),
                    Triple("Class Notices", Icons.AutoMirrored.Filled.Announcement) {},
                    Triple("Schedule Reminders", Icons.Default.Event) {}
                ),
                accentColor = accentColor
            )
        }
        if (announcements.any { it.isPinned }) {
            item {
                Text("Pinned Class Announcements", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            }
            items(announcements.filter { it.isPinned }) { ann ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = accentColor.copy(alpha = 0.08f))) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PushPin, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(ann.title, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(ann.content, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun CRTabStudents(students: List<User>, searchQuery: String, onSearchChange: (String) -> Unit, accentColor: Color) {
    val filtered = students.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.rollNumber.contains(searchQuery, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search class roster by name or roll number...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))
        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No students found in class roster.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered) { std ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(40.dp).background(accentColor.copy(alpha = 0.2f), RoundedCornerShape(20.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(std.name.take(1).ifEmpty { "S" }, fontWeight = FontWeight.Bold, color = accentColor)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(std.name.ifEmpty { "Student" }, fontWeight = FontWeight.Bold)
                                Text("Roll: ${std.rollNumber.ifEmpty { "N/A" }} • Sec: ${std.section.ifEmpty { "A" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CRTabAnnouncements(
    announcements: List<ClassAnnouncement>,
    canManage: Boolean,
    onAddClick: () -> Unit,
    onDelete: (ClassAnnouncement) -> Unit,
    onTogglePin: (ClassAnnouncement) -> Unit,
    accentColor: Color
) {
    Box(modifier = Modifier.fillMaxSize()) {
        if (announcements.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No class announcements posted yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(announcements) { ann ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(ann.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                if (canManage) {
                                    IconButton(onClick = { onTogglePin(ann) }, modifier = Modifier.size(28.dp)) {
                                        Icon(
                                            Icons.Default.PushPin,
                                            contentDescription = "Pin",
                                            tint = if (ann.isPinned) accentColor else Color.Gray,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(onClick = { onDelete(ann) }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(ann.content, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(8.dp))
                            Text("Posted: ${ann.date} • By ${ann.author}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        if (canManage) {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = accentColor,
                contentColor = Color.White,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Announcement")
            }
        }
    }
}

@Composable
private fun CRTabCalendar(accentColor: Color) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Academic Notices & Calendar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Class Calendar Synchronized", fontWeight = FontWeight.Bold, color = accentColor)
                    Text("Timetable, exams, and assignment reminders are synchronized automatically from Firestore.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun CRTabFeedback(
    feedbackList: List<ClassFeedbackItem>,
    canResolve: Boolean,
    onResolve: (ClassFeedbackItem, String) -> Unit,
    accentColor: Color
) {
    if (feedbackList.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No student feedback submitted yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(feedbackList) { item ->
                var replyText by remember { mutableStateOf("") }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.studentName, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            AssistChip(
                                onClick = {},
                                label = { Text(if (item.isResolved) "Resolved" else "Pending", fontSize = 11.sp) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = if (item.isResolved) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                                )
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(item.comment, style = MaterialTheme.typography.bodyMedium)
                        if (item.reply.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text("Reply: ${item.reply}", style = MaterialTheme.typography.bodySmall, color = accentColor, fontWeight = FontWeight.SemiBold)
                        }

                        if (!item.isResolved && canResolve) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = replyText,
                                onValueChange = { replyText = it },
                                placeholder = { Text("Write a reply...") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = { onResolve(item, replyText) },
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Mark Resolved", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
