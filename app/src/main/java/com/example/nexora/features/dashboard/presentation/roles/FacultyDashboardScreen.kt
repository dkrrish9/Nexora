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

data class AttendanceCorrectionRequest(
    val id: String = "",
    val studentName: String = "",
    val rollNumber: String = "",
    val subject: String = "",
    val date: String = "",
    val reason: String = "",
    var status: String = "PENDING"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacultyDashboardScreen(
    user: User?,
    permissionManager: PermissionManager,
    onNavigateBack: () -> Unit = {},
    onLogAction: (String, String, String, String) -> Unit = { _, _, _, _ -> }
) {
    val context = LocalContext.current
    val accentColor = RoleType.FACULTY.defaultAccentColor
    val firestore = remember { FirebaseFirestore.getInstance() }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Subjects", "Attendance", "Assignments", "Exams & Marks", "Corrections")

    var correctionsList by remember { mutableStateOf<List<AttendanceCorrectionRequest>>(emptyList()) }
    var subjectsList by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            val corrSnap = firestore.collection("attendance_corrections").get().await()
            correctionsList = corrSnap.documents.mapNotNull { doc ->
                AttendanceCorrectionRequest(
                    id = doc.id,
                    studentName = doc.getString("studentName") ?: "",
                    rollNumber = doc.getString("rollNumber") ?: "",
                    subject = doc.getString("subject") ?: "",
                    date = doc.getString("date") ?: "",
                    reason = doc.getString("reason") ?: "",
                    status = doc.getString("status") ?: "PENDING"
                )
            }

            val subSnap = firestore.collection("subjects").get().await()
            subjectsList = subSnap.documents.mapNotNull { it.getString("name") }
        } catch (e: Exception) {
            android.util.Log.e("FacultyDashboard", "Failed loading Firestore data", e)
        } finally {
            isLoading = false
        }
    }

    val canManageAttendance = permissionManager.hasPermission(user, Permission.MANAGE_ATTENDANCE)
    val canPublishGrades = permissionManager.hasPermission(user, Permission.PUBLISH_GRADES)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Faculty Portal", fontWeight = FontWeight.Bold, color = accentColor) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val file = ReportExporter.exportReport(
                            context = context,
                            title = "Faculty_Subject_Attendance_Report",
                            headers = listOf("Subject", "Total Corrections", "Pending Status"),
                            rows = subjectsList.map { sub ->
                                listOf(sub, correctionsList.count { it.subject == sub }.toString(), "Active")
                            },
                            format = ReportExporter.Format.CSV
                        )
                        file?.let { ReportExporter.shareFile(context, it) }
                        onLogAction("Export Faculty Report", "Faculty", "None", "Report Generated")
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
                0 -> FacultyOverview(subjectsList.size, correctionsList, accentColor)
                1 -> FacultySubjects(subjectsList, accentColor)
                2 -> FacultyAttendance(canManage = canManageAttendance, accentColor = accentColor)
                3 -> FacultyAssignments(accentColor)
                4 -> FacultyExamsMarks(canPublish = canPublishGrades, accentColor = accentColor)
                5 -> FacultyCorrections(
                    requests = correctionsList,
                    onApprove = { req ->
                        correctionsList = correctionsList.map { if (it.id == req.id) it.copy(status = "APPROVED") else it }
                        firestore.collection("attendance_corrections").document(req.id).update("status", "APPROVED")
                        onLogAction("Approved Attendance Correction", "Faculty", req.studentName, "APPROVED")
                    },
                    onReject = { req ->
                        correctionsList = correctionsList.map { if (it.id == req.id) it.copy(status = "REJECTED") else it }
                        firestore.collection("attendance_corrections").document(req.id).update("status", "REJECTED")
                        onLogAction("Rejected Attendance Correction", "Faculty", req.studentName, "REJECTED")
                    },
                    accentColor = accentColor
                )
            }
        }
    }
}

@Composable
private fun FacultyOverview(subjectCount: Int, corrections: List<AttendanceCorrectionRequest>, accentColor: Color) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Teaching Overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                DashboardStatCard("Assigned Subjects", subjectCount.toString(), "Department Courses", Icons.Default.Book, accentColor, Modifier.weight(1f))
                DashboardStatCard("Pending Corrections", corrections.count { it.status == "PENDING" }.toString(), "Requires Approval", Icons.Default.FactCheck, accentColor, Modifier.weight(1f))
            }
        }
        item {
            DashboardQuickActions(
                actions = listOf(
                    Triple("Mark Attendance", Icons.Default.CheckCircle) {},
                    Triple("Upload Study Notes", Icons.Default.UploadFile) {},
                    Triple("Publish Grades", Icons.Default.Grade) {}
                ),
                accentColor = accentColor
            )
        }
    }
}

@Composable
private fun FacultySubjects(subjects: List<String>, accentColor: Color) {
    if (subjects.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No assigned subjects found in Firestore.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(subjects) { sub ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, tint = accentColor, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sub, fontWeight = FontWeight.Bold)
                            Text("Assigned Course", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FacultyAttendance(canManage: Boolean, accentColor: Color) {
    Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Record Class Attendance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Select subject and batch to start attendance marking.", style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = {},
                enabled = canManage,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.HowToReg, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Start Attendance Session")
            }
        }
    }
}

@Composable
private fun FacultyAssignments(accentColor: Color) {
    Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Course Assignments & Submissions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Assignments are synchronized automatically from the Academics repository.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun FacultyExamsMarks(canPublish: Boolean, accentColor: Color) {
    Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Mid-Semester Examinations & Marks Entry", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Button(
                onClick = {},
                enabled = canPublish,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Publish, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Publish Grade Sheets")
            }
        }
    }
}

@Composable
private fun FacultyCorrections(
    requests: List<AttendanceCorrectionRequest>,
    onApprove: (AttendanceCorrectionRequest) -> Unit,
    onReject: (AttendanceCorrectionRequest) -> Unit,
    accentColor: Color
) {
    if (requests.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No pending attendance correction requests.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(requests) { req ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(req.studentName, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            AssistChip(onClick = {}, label = { Text(req.status, fontSize = 11.sp) })
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Roll: ${req.rollNumber} • Subject: ${req.subject} • Date: ${req.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Reason: ${req.reason}", style = MaterialTheme.typography.bodyMedium)

                        if (req.status == "PENDING") {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(onClick = { onReject(req) }) {
                                    Text("Reject", color = Color.Red)
                                }
                                Spacer(Modifier.width(8.dp))
                                Button(onClick = { onApprove(req) }, colors = ButtonDefaults.buttonColors(containerColor = accentColor)) {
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
