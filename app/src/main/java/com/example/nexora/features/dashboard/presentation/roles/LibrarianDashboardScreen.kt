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

data class LibraryBookItem(
    val isbn: String = "",
    val title: String = "",
    val author: String = "",
    val category: String = "",
    val availableCopies: Int = 1,
    val totalCopies: Int = 5
)

data class BookIssueRecord(
    val issueId: String = "",
    val bookTitle: String = "",
    val studentName: String = "",
    val rollNumber: String = "",
    val issueDate: String = "",
    val dueDate: String = "",
    val fineAmount: Double = 0.0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibrarianDashboardScreen(
    user: User?,
    permissionManager: PermissionManager,
    onNavigateBack: () -> Unit = {},
    onLogAction: (String, String, String, String) -> Unit = { _, _, _, _ -> }
) {
    val context = LocalContext.current
    val accentColor = RoleType.LIBRARIAN.defaultAccentColor
    val firestore = remember { FirebaseFirestore.getInstance() }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Catalog", "Circulation", "Reservations", "Fines", "Digital Lib")

    var booksList by remember { mutableStateOf<List<LibraryBookItem>>(emptyList()) }
    var issueRecords by remember { mutableStateOf<List<BookIssueRecord>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            val booksSnap = firestore.collection("library_books").get().await()
            booksList = booksSnap.documents.mapNotNull { doc ->
                LibraryBookItem(
                    isbn = doc.id,
                    title = doc.getString("title") ?: "",
                    author = doc.getString("author") ?: "",
                    category = doc.getString("category") ?: "",
                    availableCopies = doc.getLong("availableCopies")?.toInt() ?: 1,
                    totalCopies = doc.getLong("totalCopies")?.toInt() ?: 1
                )
            }

            val issueSnap = firestore.collection("library_issues").get().await()
            issueRecords = issueSnap.documents.mapNotNull { doc ->
                BookIssueRecord(
                    issueId = doc.id,
                    bookTitle = doc.getString("bookTitle") ?: "",
                    studentName = doc.getString("studentName") ?: "",
                    rollNumber = doc.getString("rollNumber") ?: "",
                    issueDate = doc.getString("issueDate") ?: "",
                    dueDate = doc.getString("dueDate") ?: "",
                    fineAmount = doc.getDouble("fineAmount") ?: 0.0
                )
            }
        } catch (e: Exception) {
            android.util.Log.e("LibrarianDashboard", "Failed loading library data", e)
        } finally {
            isLoading = false
        }
    }

    val canManageBooks = permissionManager.hasPermission(user, Permission.MANAGE_BOOKS)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Librarian Portal", fontWeight = FontWeight.Bold, color = accentColor) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val file = ReportExporter.exportReport(
                            context = context,
                            title = "Library_Circulation_Inventory_Report",
                            headers = listOf("Issue ID", "Book Title", "Student Name", "Roll No", "Due Date", "Fine (INR)"),
                            rows = issueRecords.map {
                                listOf(it.issueId, it.bookTitle, it.studentName, it.rollNumber, it.dueDate, "₹${it.fineAmount}")
                            },
                            format = ReportExporter.Format.CSV
                        )
                        file?.let { ReportExporter.shareFile(context, it) }
                        onLogAction("Export Library Report", "Library", "None", "Report Exported")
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
                0 -> LibrarianOverview(booksList.size, issueRecords, accentColor)
                1 -> LibrarianCatalog(booksList, canManageBooks, accentColor)
                2 -> LibrarianCirculation(issueRecords, accentColor)
                3 -> LibrarianReservations(accentColor)
                4 -> LibrarianFines(issueRecords, accentColor)
                5 -> LibrarianDigitalLib(accentColor)
            }
        }
    }
}

@Composable
private fun LibrarianOverview(catalogCount: Int, issues: List<BookIssueRecord>, accentColor: Color) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Library Operations Overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                DashboardStatCard("Catalog Titles", catalogCount.toString(), "Registered Books", Icons.Default.MenuBook, accentColor, Modifier.weight(1f))
                DashboardStatCard("Issued Books", issues.size.toString(), "Currently Active", Icons.Default.AssignmentReturn, accentColor, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                DashboardStatCard("Overdue Books", issues.count { it.fineAmount > 0 }.toString(), "Fines Pending", Icons.Default.Warning, accentColor, Modifier.weight(1f))
                DashboardStatCard("Fine Collected", "₹${issues.sumOf { it.fineAmount }.toInt()}", "Accrued Fines", Icons.Default.AttachMoney, accentColor, Modifier.weight(1f))
            }
        }
        item {
            DashboardQuickActions(
                actions = listOf(
                    Triple("Scan Barcode / QR", Icons.Default.QrCodeScanner) {},
                    Triple("Issue Book", Icons.Default.BookmarkAdd) {},
                    Triple("Return Book", Icons.Default.BookmarkRemove) {}
                ),
                accentColor = accentColor
            )
        }
    }
}

@Composable
private fun LibrarianCatalog(books: List<LibraryBookItem>, canManage: Boolean, accentColor: Color) {
    if (books.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No books cataloged in library database.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(books) { bk ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(bk.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            AssistChip(onClick = {}, label = { Text("${bk.availableCopies} / ${bk.totalCopies} Available", fontSize = 11.sp) })
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Author: ${bk.author} • Category: ${bk.category}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("ISBN: ${bk.isbn}", style = MaterialTheme.typography.labelSmall, color = accentColor)
                    }
                }
            }
        }
    }
}

@Composable
private fun LibrarianCirculation(issues: List<BookIssueRecord>, accentColor: Color) {
    if (issues.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No active book issues.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(issues) { iss ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(iss.bookTitle, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("Due: ${iss.dueDate}", fontSize = 12.sp, color = if (iss.fineAmount > 0) Color.Red else accentColor, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Issued To: ${iss.studentName} (${iss.rollNumber})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun LibrarianReservations(accentColor: Color) {
    Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Pending Book Reservations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Students awaiting notification when reserved titles are returned.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun LibrarianFines(issues: List<BookIssueRecord>, accentColor: Color) {
    val overdue = issues.filter { it.fineAmount > 0 }
    if (overdue.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No overdue fines accrued.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(overdue) { iss ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(iss.studentName, fontWeight = FontWeight.Bold)
                            Text("Book: ${iss.bookTitle} • Overdue", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("₹${iss.fineAmount}", fontWeight = FontWeight.Bold, color = Color.Red, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun LibrarianDigitalLib(accentColor: Color) {
    Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Digital Resources & E-Journals", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("IEEE, ACM, and Springer digital repository access tokens and links.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
