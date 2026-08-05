package com.example.nexora.features.dashboard.presentation.roles

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.nexora.core.security.Permission
import com.example.nexora.core.security.PermissionManager
import com.example.nexora.core.security.RoleType
import com.example.nexora.core.util.ReportExporter
import com.example.nexora.data.model.User
import com.example.nexora.features.dashboard.presentation.framework.DashboardQuickActions
import com.example.nexora.features.dashboard.presentation.framework.DashboardStatCard
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class PlacementDrive(
    val id: String = "",
    val companyName: String = "",
    val role: String = "",
    val ctc: String = "",
    val eligibleBranches: String = "",
    val date: String = "",
    val status: String = "ACTIVE"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlacementDashboardScreen(
    user: User?,
    permissionManager: PermissionManager,
    onNavigateBack: () -> Unit = {},
    onLogAction: (String, String, String, String) -> Unit = { _, _, _, _ -> }
) {
    val context = LocalContext.current
    val accentColor = RoleType.PLACEMENT_CELL.defaultAccentColor
    val firestore = remember { FirebaseFirestore.getInstance() }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Analytics", "Drives", "Companies", "Experiences", "Eligible Students")

    var drivesList by remember { mutableStateOf<List<PlacementDrive>>(emptyList()) }
    var companiesList by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            val drivesSnap = firestore.collection("placement_drives").get().await()
            drivesList = drivesSnap.documents.mapNotNull { doc ->
                PlacementDrive(
                    id = doc.id,
                    companyName = doc.getString("companyName") ?: "",
                    role = doc.getString("role") ?: "",
                    ctc = doc.getString("ctc") ?: "",
                    eligibleBranches = doc.getString("eligibleBranches") ?: "",
                    date = doc.getString("date") ?: "",
                    status = doc.getString("status") ?: "ACTIVE"
                )
            }

            val compSnap = firestore.collection("placement_companies").get().await()
            companiesList = compSnap.documents.mapNotNull { it.getString("name") }
        } catch (e: Exception) {
            android.util.Log.e("PlacementDashboard", "Failed loading placement data", e)
        } finally {
            isLoading = false
        }
    }

    val canManageDrives = permissionManager.hasPermission(user, Permission.MANAGE_PLACEMENT_DRIVES)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Placement Cell Dashboard", fontWeight = FontWeight.Bold, color = accentColor) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val file = ReportExporter.exportReport(
                            context = context,
                            title = "Campus_Placement_Statistics_Report",
                            headers = listOf("Company", "Role", "CTC Package", "Date", "Status"),
                            rows = drivesList.map {
                                listOf(it.companyName, it.role, it.ctc, it.date, it.status)
                            },
                            format = ReportExporter.Format.CSV
                        )
                        file?.let { ReportExporter.shareFile(context, it) }
                        onLogAction("Export Placement Report", "Placement", "None", "Report Exported")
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
                0 -> PlacementAnalyticsView(drivesList.size, companiesList.size, accentColor)
                1 -> PlacementDrivesView(drivesList, canManageDrives, accentColor)
                2 -> PlacementCompaniesView(companiesList, accentColor)
                3 -> PlacementExperiencesView(accentColor)
                4 -> PlacementEligibleStudentsView(accentColor)
            }
        }
    }
}

@Composable
private fun PlacementAnalyticsView(drivesCount: Int, companiesCount: Int, accentColor: Color) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Campus Placement Statistics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                DashboardStatCard("Active Drives", drivesCount.toString(), "Campus Drives", Icons.Default.TrendingUp, accentColor, Modifier.weight(1f))
                DashboardStatCard("Recruiters Joined", companiesCount.toString(), "Registered MNCs", Icons.Default.Business, accentColor, Modifier.weight(1f))
            }
        }
        item {
            DashboardQuickActions(
                actions = listOf(
                    Triple("New Placement Drive", Icons.Default.AddBusiness) {},
                    Triple("Upload Recruiter List", Icons.Default.UploadFile) {},
                    Triple("Export Statistics", Icons.Default.Download) {}
                ),
                accentColor = accentColor
            )
        }
    }
}

@Composable
private fun PlacementDrivesView(drives: List<PlacementDrive>, canManage: Boolean, accentColor: Color) {
    if (drives.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No active placement drives found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(drives) { drive ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(drive.companyName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            AssistChip(onClick = {}, label = { Text(drive.status, fontSize = 11.sp) })
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Role: ${drive.role} • Package: ${drive.ctc}", style = MaterialTheme.typography.bodyMedium, color = accentColor, fontWeight = FontWeight.SemiBold)
                        Text("Branches: ${drive.eligibleBranches} • Date: ${drive.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlacementCompaniesView(companies: List<String>, accentColor: Color) {
    if (companies.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No partner companies registered yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(companies) { comp ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Business, contentDescription = null, tint = accentColor)
                        Spacer(Modifier.width(12.dp))
                        Text(comp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text("Partner Recruiter", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlacementExperiencesView(accentColor: Color) {
    Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Student Interview Experiences", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Verified interview preparation logs shared by senior placed students.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun PlacementEligibleStudentsView(accentColor: Color) {
    Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Placement Eligibility & Shortlists", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Filter students by CGPA (>7.5), active backlogs (0), and unplaced status.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
