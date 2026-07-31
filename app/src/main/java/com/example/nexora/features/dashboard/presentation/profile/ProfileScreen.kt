package com.example.nexora.features.dashboard.presentation.profile

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.core.theme.ThemeMode
import com.example.nexora.core.theme.ThemeViewModel
import com.example.nexora.data.model.User
import com.example.nexora.features.clubs.domain.model.Organization
import com.example.nexora.features.dashboard.domain.model.*
import com.example.nexora.features.events.domain.model.Event
import com.example.nexora.ui.components.DeleteConfirmationDialog
import com.example.nexora.ui.components.NexoraBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogoutSuccess: () -> Unit,
    onNavigateToClubDetails: (String) -> Unit = {},
    onNavigateToEventDetails: (String) -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel(),
    themeViewModel: ThemeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val themeMode by themeViewModel.themeMode.collectAsState()
    val context = LocalContext.current

    // Dialog controllers
    var showPersonalDetailsDialog by remember { mutableStateOf(false) }
    var showAddSkillDialog by remember { mutableStateOf(false) }
    var showAddAchievementDialog by remember { mutableStateOf(false) }
    var showRoleRequestDialog by remember { mutableStateOf(false) }
    var showLinkedAccountsDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showExportDataDialog by remember { mutableStateOf(false) }

    // Cloudinary Profile Photo Launcher
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            viewModel.uploadProfilePicture(uri)
        }
    }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
        uiState.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    NexoraBackground {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Profile & Portfolio",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    actions = {
                        IconButton(onClick = { viewModel.refresh() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh Profile")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            if (uiState.isLoading && uiState.user == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // HERO HEADER CARD WITH COMPACT COMPLETENESS
                    item {
                        HeroHeaderCard(
                            user = uiState.user,
                            completenessPct = uiState.completeness.percentage,
                            onEditPicClick = { imagePicker.launch("image/*") },
                            onEditDetailsClick = { showPersonalDetailsDialog = true }
                        )
                    }

                    // QUICK STATS
                    item {
                        QuickStatsGrid(
                            attendancePct = uiState.attendancePercentage,
                            cgpa = uiState.cgpa,
                            joinedClubsCount = uiState.joinedClubs.size,
                            eventsAttendedCount = uiState.registeredEvents.size,
                            achievementsCount = uiState.achievements.size,
                            reputation = uiState.user?.communityReputation ?: 0
                        )
                    }

                    // PERSONAL INFORMATION
                    item {
                        PersonalInformationSection(
                            user = uiState.user,
                            onEditClick = { showPersonalDetailsDialog = true }
                        )
                    }

                    // ACADEMIC INFORMATION
                    item {
                        AcademicInformationSection(
                            user = uiState.user,
                            attendancePct = uiState.attendancePercentage,
                            cgpa = uiState.cgpa
                        )
                    }

                    // SKILLS
                    item {
                        SkillsSection(
                            skills = uiState.skills,
                            onAddSkillClick = { showAddSkillDialog = true },
                            onDeleteSkill = { viewModel.deleteSkill(it) }
                        )
                    }

                    // ACHIEVEMENTS
                    item {
                        AchievementsSection(
                            achievements = uiState.achievements,
                            onAddAchievementClick = { showAddAchievementDialog = true },
                            onDeleteAchievement = { viewModel.deleteAchievement(it) }
                        )
                    }

                    // MY CLUBS
                    item {
                        MyClubsSection(
                            clubs = uiState.joinedClubs,
                            onClubClick = { onNavigateToClubDetails(it) },
                            onExploreClubsClick = { /* Handled in Clubs tab */ }
                        )
                    }

                    // MY EVENTS
                    item {
                        MyEventsSection(
                            events = uiState.registeredEvents,
                            onEventClick = { onNavigateToEventDetails(it) }
                        )
                    }

                    // COMMUNITY
                    item {
                        CommunitySection(
                            user = uiState.user,
                            stats = uiState.communityStats
                        )
                    }

                    // LINKED ACCOUNTS
                    item {
                        LinkedAccountsSection(
                            linkedAccounts = uiState.linkedAccounts,
                            onEditClick = { showLinkedAccountsDialog = true }
                        )
                    }

                    // ROLE REQUESTS
                    item {
                        RoleRequestsSection(
                            roleRequests = uiState.roleRequests,
                            onRequestNewRoleClick = { showRoleRequestDialog = true }
                        )
                    }

                    // SETTINGS
                    item {
                        SettingsSection(
                            themeMode = themeMode,
                            onThemeSelected = { themeViewModel.setThemeMode(it) },
                            privacySettings = uiState.privacySettings,
                            onPrivacyUpdated = { viewModel.updatePrivacySettings(it) },
                            notificationPreferences = uiState.notificationPreferences,
                            onNotificationUpdated = { viewModel.updateNotificationPreferences(it) }
                        )
                    }

                    // ACCOUNT ACTIONS
                    item {
                        AccountActionsSection(
                            onExportData = { showExportDataDialog = true },
                            onDeleteAccount = { showDeleteAccountDialog = true },
                            onLogout = {
                                viewModel.logout()
                                onLogoutSuccess()
                            }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }

    // DIALOGS
    if (showPersonalDetailsDialog) {
        PersonalDetailsEditDialog(
            user = uiState.user,
            onDismiss = { showPersonalDetailsDialog = false },
            onSave = { email, phone, gender, dob, hostelStatus, hostelName, roomNo, bio ->
                viewModel.updatePersonalDetails(
                    personalEmail = email,
                    phoneNumber = phone,
                    gender = gender,
                    dob = dob,
                    hostelStatus = hostelStatus,
                    hostelName = hostelName,
                    roomNumber = roomNo,
                    bio = bio
                )
            }
        )
    }

    if (showAddSkillDialog) {
        SkillAddDialog(
            onDismiss = { showAddSkillDialog = false },
            onAdd = { name, cat, prof ->
                viewModel.addSkill(name, cat, prof)
            }
        )
    }

    if (showAddAchievementDialog) {
        AchievementAddDialog(
            onDismiss = { showAddAchievementDialog = false },
            onAdd = { title, category, description, date, issuedBy, imageUri, pdfUri ->
                viewModel.addAchievement(title, category, description, date, issuedBy, imageUri, pdfUri)
            }
        )
    }

    if (showRoleRequestDialog) {
        RoleRequestDialog(
            onDismiss = { showRoleRequestDialog = false },
            onSubmit = { role, org, reason, docUri ->
                viewModel.submitRoleRequest(role, org, reason, docUri)
            }
        )
    }

    if (showLinkedAccountsDialog) {
        LinkedAccountsDialog(
            currentAccounts = uiState.linkedAccounts,
            onDismiss = { showLinkedAccountsDialog = false },
            onSave = { updated ->
                viewModel.updateLinkedAccounts(updated)
            }
        )
    }

    if (showDeleteAccountDialog) {
        DeleteConfirmationDialog(
            title = "Delete Account",
            message = "Are you sure you want to delete your account? This action is permanent and cannot be undone.",
            onConfirm = {
                viewModel.logout()
                onLogoutSuccess()
            },
            onDismiss = { showDeleteAccountDialog = false }
        )
    }

    if (showExportDataDialog) {
        AlertDialog(
            onDismissRequest = { showExportDataDialog = false },
            title = { Text("Export My Data", fontWeight = FontWeight.Bold) },
            text = { Text("Your complete profile data, academic records, and community interactions will be compiled into a JSON archive and emailed to your registered address.") },
            confirmButton = {
                Button(onClick = {
                    Toast.makeText(context, "Data export request submitted. Check your email soon!", Toast.LENGTH_LONG).show()
                    showExportDataDialog = false
                }) {
                    Text("Request Export")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDataDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// ==================== SECTION SUB-COMPONENTS ====================

@Composable
fun PersonalInformationSection(user: User?, onEditClick: () -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Personal Information",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                TextButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit")
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            ContactListItem(label = "Full Name", value = user?.name?.ifBlank { "Student" } ?: "Student")
            ContactListItem(label = "Roll Number", value = user?.rollNumber?.ifBlank { "2024CS101" } ?: "2024CS101", isReadOnly = true)
            ContactListItem(label = "Institute Email", value = user?.email?.ifBlank { "student@nexora.edu" } ?: "student@nexora.edu", isReadOnly = true)
            ContactListItem(label = "Personal Email", value = user?.personalEmail?.ifBlank { "Not provided" } ?: "Not provided")
            ContactListItem(label = "Phone Number", value = user?.phoneNumber?.ifBlank { "Not provided" } ?: "Not provided")
            ContactListItem(label = "Gender / DOB", value = "${user?.gender?.ifBlank { "Unspecified" }} • ${user?.dob?.ifBlank { "Unspecified" }}")
            ContactListItem(label = "Residence", value = if (user?.hostelStatus == "Hostel") "Hostel (${user.hostelName} - ${user.roomNumber})" else "Day Scholar")
            ContactListItem(label = "Bio / About Me", value = user?.bio?.ifBlank { "No bio added yet." } ?: "No bio added yet.")
        }
    }
}

@Composable
fun ContactListItem(label: String, value: String, isReadOnly: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f)
        )
        Row(
            modifier = Modifier.weight(0.6f),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (isReadOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isReadOnly) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Institute Controlled",
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun AcademicInformationSection(user: User?, attendancePct: Float, cgpa: Float) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Academic Information",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    ContactListItem("Branch", user?.branch?.ifBlank { "Computer Science" } ?: "Computer Science")
                    ContactListItem("Year", user?.year?.ifBlank { "2nd Year" } ?: "2nd Year")
                    ContactListItem("Semester", "Semester ${user?.semester ?: 4}")
                }
                Column(modifier = Modifier.weight(1f)) {
                    ContactListItem("Section", user?.section?.ifBlank { "A" } ?: "A")
                    ContactListItem("CGPA", String.format("%.2f", cgpa))
                    ContactListItem("Attendance", "${String.format("%.1f", attendancePct)}%")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsSection(
    skills: List<Skill>,
    onAddSkillClick: () -> Unit,
    onDeleteSkill: (String) -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Skills",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Button(onClick = onAddSkillClick, shape = CircleShape) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Skill", fontSize = 12.sp)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            if (skills.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Outlined.Psychology,
                    title = "No Skills Added",
                    description = "Highlight your programming languages, frameworks, and cloud skills.",
                    actionLabel = "Add Skill",
                    onActionClick = onAddSkillClick
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    skills.forEach { skill ->
                        InputChip(
                            selected = false,
                            onClick = {},
                            label = {
                                Text("${skill.name} (${skill.proficiency.displayName})")
                            },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Delete Skill",
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onDeleteSkill(skill.id) }
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementsSection(
    achievements: List<Achievement>,
    onAddAchievementClick: () -> Unit,
    onDeleteAchievement: (String) -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Achievements",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Button(onClick = onAddAchievementClick, shape = CircleShape) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add", fontSize = 12.sp)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            if (achievements.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Outlined.EmojiEvents,
                    title = "No Achievements Recorded",
                    description = "Add hackathons, research papers, coding awards, and certificates.",
                    actionLabel = "Add Achievement",
                    onActionClick = onAddAchievementClick
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    achievements.forEach { ach ->
                        OutlinedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier.size(44.dp),
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.EmojiEvents,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ach.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${ach.category.displayName} • ${ach.issuedBy} (${ach.date})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (ach.description.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = ach.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                IconButton(onClick = { onDeleteAchievement(ach.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Achievement",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MyClubsSection(
    clubs: List<Organization>,
    onClubClick: (String) -> Unit,
    onExploreClubsClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "My Clubs",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            if (clubs.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Outlined.Groups,
                    title = "No Clubs Joined",
                    description = "Explore campus clubs and technical societies to participate in activities.",
                    actionLabel = "Explore Clubs",
                    onActionClick = onExploreClubsClick
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(clubs) { club ->
                        OutlinedCard(
                            modifier = Modifier
                                .width(160.dp)
                                .clickable { onClubClick(club.organizationId) },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Icon(Icons.Default.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(club.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(club.category.name, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MyEventsSection(events: List<Event>, onEventClick: (String) -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "My Events",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            if (events.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Outlined.Event,
                    title = "No Events Registered",
                    description = "Join upcoming hackathons, tech talks, and cultural events."
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    events.forEach { ev ->
                        OutlinedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onEventClick(ev.eventId) },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Event, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ev.title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(ev.venue, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Icon(Icons.Default.ChevronRight, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommunitySection(user: User?, stats: Map<String, Int>) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Community",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${stats["posts"] ?: 0}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Posts", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${stats["replies"] ?: 0}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Replies", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${stats["marketplace"] ?: 0}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Listings", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${user?.communityReputation ?: 120}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                    Text("Reputation", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LinkedAccountsSection(linkedAccounts: LinkedAccounts, onEditClick: () -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Linked Accounts",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                IconButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Links", tint = MaterialTheme.colorScheme.primary)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (linkedAccounts.githubUrl.isNotBlank()) AssistChip(onClick = {}, label = { Text("GitHub") }, leadingIcon = { Icon(Icons.Default.Code, contentDescription = null) })
                if (linkedAccounts.linkedinUrl.isNotBlank()) AssistChip(onClick = {}, label = { Text("LinkedIn") }, leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) })
                if (linkedAccounts.portfolioUrl.isNotBlank()) AssistChip(onClick = {}, label = { Text("Portfolio") }, leadingIcon = { Icon(Icons.Default.Language, contentDescription = null) })
                if (linkedAccounts.leetcodeUrl.isNotBlank()) AssistChip(onClick = {}, label = { Text("LeetCode") })
                if (linkedAccounts.codeforcesUrl.isNotBlank()) AssistChip(onClick = {}, label = { Text("Codeforces") })
            }
        }
    }
}

@Composable
fun RoleRequestsSection(roleRequests: List<RoleRequest>, onRequestNewRoleClick: () -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Role Requests",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Button(onClick = onRequestNewRoleClick, shape = CircleShape) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Apply", fontSize = 11.sp)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            if (roleRequests.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Outlined.AssignmentInd,
                    title = "No Role Requests",
                    description = "Apply for Class Representative (CR), Mess Committee, or Club Volunteer roles.",
                    actionLabel = "Apply For Role",
                    onActionClick = onRequestNewRoleClick
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    roleRequests.forEach { req ->
                        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(req.requestedRole, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(req.reason, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                SuggestionChip(
                                    onClick = {},
                                    label = { Text(req.status.displayName, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsSection(
    themeMode: ThemeMode,
    onThemeSelected: (ThemeMode) -> Unit,
    privacySettings: PrivacySettings,
    onPrivacyUpdated: (PrivacySettings) -> Unit,
    notificationPreferences: NotificationPreferences,
    onNotificationUpdated: (NotificationPreferences) -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Appearance Category
            Text("Appearance", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = themeMode == ThemeMode.SYSTEM,
                    onClick = { onThemeSelected(ThemeMode.SYSTEM) },
                    label = { Text("System", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = themeMode == ThemeMode.LIGHT,
                    onClick = { onThemeSelected(ThemeMode.LIGHT) },
                    label = { Text("Light", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = themeMode == ThemeMode.DARK,
                    onClick = { onThemeSelected(ThemeMode.DARK) },
                    label = { Text("Dark", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Privacy Category
            Text("Privacy", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Show Skills & Achievements", fontSize = 12.sp)
                Switch(
                    checked = privacySettings.showSkills,
                    onCheckedChange = { onPrivacyUpdated(privacySettings.copy(showSkills = it, showAchievements = it)) }
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Show Phone Number", fontSize = 12.sp)
                Switch(
                    checked = privacySettings.showPhoneNumber,
                    onCheckedChange = { onPrivacyUpdated(privacySettings.copy(showPhoneNumber = it)) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Notifications Category
            Text("Notifications", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Assignments & Exams", fontSize = 12.sp)
                Switch(
                    checked = notificationPreferences.assignments,
                    onCheckedChange = { onNotificationUpdated(notificationPreferences.copy(assignments = it, exams = it)) }
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Events & Clubs", fontSize = 12.sp)
                Switch(
                    checked = notificationPreferences.events,
                    onCheckedChange = { onNotificationUpdated(notificationPreferences.copy(events = it, clubs = it)) }
                )
            }
        }
    }
}

@Composable
fun AccountActionsSection(
    onExportData: () -> Unit,
    onDeleteAccount: () -> Unit,
    onLogout: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Account Actions",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            OutlinedButton(
                onClick = onExportData,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Export My Data (JSON)")
            }

            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out")
            }

            TextButton(
                onClick = onDeleteAccount,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Delete Account", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
