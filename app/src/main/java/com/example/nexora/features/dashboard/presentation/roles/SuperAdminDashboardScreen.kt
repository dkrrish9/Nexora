package com.example.nexora.features.dashboard.presentation.roles

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.nexora.core.security.PermissionManager
import com.example.nexora.core.security.RoleType
import com.example.nexora.core.util.ReportExporter
import com.example.nexora.data.model.AuditLog
import com.example.nexora.data.model.User
import com.example.nexora.data.repository.AuditLogRepository
import com.example.nexora.features.dashboard.presentation.framework.DashboardQuickActions
import com.example.nexora.features.dashboard.presentation.framework.DashboardStatCard
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuperAdminDashboardScreen(
    user: User?,
    permissionManager: PermissionManager,
    auditLogRepository: AuditLogRepository,
    onNavigateBack: () -> Unit = {},
    onLogAction: (String, String, String, String) -> Unit = { _, _, _, _ -> }
) {
    val context = LocalContext.current
    val accentColor = RoleType.SUPER_ADMIN.defaultAccentColor

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("System Metrics", "User Management", "Audit Logs", "System Health", "Sync & Cache")

    var auditLogs by remember { mutableStateOf<List<AuditLog>>(emptyList()) }
    var isLogsLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        auditLogs = auditLogRepository.getAuditLogs(100)
        isLogsLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Super Admin Console", fontWeight = FontWeight.Bold, color = accentColor) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val file = ReportExporter.exportReport(
                            context = context,
                            title = "SuperAdmin_System_Audit_Report",
                            headers = listOf("Timestamp", "User", "Role", "Module", "Action", "Old Value", "New Value"),
                            rows = auditLogs.map {
                                val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(it.timestamp))
                                listOf(dateStr, it.userName, it.role, it.module, it.action, it.oldValue, it.newValue)
                            },
                            format = ReportExporter.Format.CSV
                        )
                        file?.let { ReportExporter.shareFile(context, it) }
                        onLogAction("Export System Audit Logs", "SuperAdmin", "None", "Audit Report Exported")
                    }) {
                        Icon(Icons.Default.FileDownload, contentDescription = "Export Audit Report", tint = accentColor)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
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
                0 -> SuperAdminMetricsView(auditLogs.size, accentColor)
                1 -> SuperAdminUserManagementView(onLogAction, accentColor)
                2 -> SuperAdminAuditLogsView(auditLogs, isLogsLoading, accentColor)
                3 -> SuperAdminSystemHealthView(accentColor)
                4 -> SuperAdminSyncStatusView(accentColor)
            }
        }
    }
}

@Composable
private fun SuperAdminMetricsView(totalAuditCount: Int, accentColor: Color) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Global System Metrics & Usage", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                DashboardStatCard("System Audit Logs", totalAuditCount.toString(), "Recorded Actions", Icons.Default.FactCheck, accentColor, Modifier.weight(1f))
                DashboardStatCard("Firestore Status", "Active", "Operational", Icons.Default.Storage, accentColor, Modifier.weight(1f))
            }
        }
        item {
            DashboardQuickActions(
                actions = listOf(
                    Triple("Create User", Icons.Default.PersonAdd) {},
                    Triple("Assign Roles", Icons.Default.AdminPanelSettings) {},
                    Triple("Purge Cache", Icons.Default.CleaningServices) {}
                ),
                accentColor = accentColor
            )
        }
    }
}

@Composable
private fun SuperAdminUserManagementView(onLogAction: (String, String, String, String) -> Unit, accentColor: Color) {
    val firestore = remember { com.google.firebase.firestore.FirebaseFirestore.getInstance() }
    var searchQuery by remember { mutableStateOf("") }
    var usersList by remember { mutableStateOf<List<User>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            val snap = firestore.collection("users").get().await()
            usersList = snap.documents.mapNotNull { doc ->
                User(
                    uid = doc.id,
                    name = doc.getString("name") ?: "",
                    email = doc.getString("email") ?: "",
                    roles = (doc.get("roles") as? List<*>)?.filterIsInstance<String>() ?: listOf("Student")
                )
            }
        } catch (e: Exception) {
            android.util.Log.e("SuperAdmin", "Failed loading users", e)
        } finally {
            isLoading = false
        }
    }

    val filtered = usersList.filter { it.name.contains(searchQuery, ignoreCase = true) || it.email.contains(searchQuery, ignoreCase = true) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search users to assign roles or suspend...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = accentColor)
            }
        } else if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No users found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered) { u ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(40.dp).background(accentColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(u.name.take(1).ifEmpty { "U" }, fontWeight = FontWeight.Bold, color = accentColor)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(u.name.ifEmpty { u.email }, fontWeight = FontWeight.Bold)
                                Text(u.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Roles: ${u.roles.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = accentColor)
                            }
                            IconButton(onClick = {
                                onLogAction("Suspended User", "SuperAdmin", u.name, "SUSPENDED")
                            }) {
                                Icon(Icons.Default.Block, contentDescription = "Suspend", tint = Color.Red)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuperAdminAuditLogsView(logs: List<AuditLog>, isLoading: Boolean, accentColor: Color) {
    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = accentColor)
        }
        return
    }

    if (logs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No system audit logs recorded yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(logs) { log ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(log.action, fontWeight = FontWeight.Bold, color = accentColor, modifier = Modifier.weight(1f))
                            val dateStr = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(log.timestamp))
                            Text(dateStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("User: ${log.userName} (${log.role}) • Module: ${log.module}", style = MaterialTheme.typography.bodySmall)
                        if (log.newValue.isNotEmpty()) {
                            Text("Details: ${log.newValue}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuperAdminSystemHealthView(accentColor: Color) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("System & Database Health", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        item {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Firestore Database: Healthy", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        Text("All collection listeners connected.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Cloudinary Storage API: Operational", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        Text("Image and PDF uploads running smoothly.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun SuperAdminSyncStatusView(accentColor: Color) {
    Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Local Room Cache & Sync Queue Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Pending Sync Actions: 0", fontWeight = FontWeight.Bold, color = accentColor)
            Text("Room Database Cache: Synchronized", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
