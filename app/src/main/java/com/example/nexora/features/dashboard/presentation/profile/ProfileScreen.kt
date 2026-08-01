package com.example.nexora.features.dashboard.presentation.profile

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.core.theme.ThemeMode
import com.example.nexora.core.theme.ThemeViewModel
import com.example.nexora.features.dashboard.domain.model.*
import com.example.nexora.ui.components.DeleteConfirmationDialog
import com.example.nexora.ui.components.NexoraBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogoutSuccess: () -> Unit,
    onNavigateToClubDetails: (String) -> Unit = {},
    onNavigateToClubs: () -> Unit = {},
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

    var skillToDelete by remember { mutableStateOf<String?>(null) }
    var achievementToDelete by remember { mutableStateOf<String?>(null) }

    // Tab state
    var selectedTab by remember { mutableStateOf(ProfileTab.OVERVIEW) }

    // Cloudinary Photo Launchers
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) viewModel.uploadProfilePicture(uri)
    }
    val bannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) viewModel.uploadBannerPicture(uri)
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
        if (uiState.isLoading && uiState.user == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                // ─── Cover + Avatar + Identity ───
                item {
                    ProfileCoverHeader(
                        user = uiState.user,
                        completenessPct = uiState.completeness.percentage,
                        isOwnProfile = true,
                        onEditPicClick = { imagePicker.launch("image/*") },
                        onEditBannerClick = { bannerPicker.launch("image/*") },
                        onEditDetailsClick = { showPersonalDetailsDialog = true }
                    )
                }

                // ─── Stats Grid ───
                item {
                    ProfileStatsRow(
                        attendancePct = uiState.attendancePercentage,
                        cgpa = uiState.cgpa,
                        clubsCount = uiState.joinedClubs.size,
                        eventsCount = uiState.registeredEvents.size,
                        achievementsCount = uiState.achievements.size,
                        reputation = uiState.user?.communityReputation ?: 0,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // ─── Tab Row ───
                item {
                    Spacer(Modifier.height(16.dp))
                    ProfileTabRow(
                        selectedTab = selectedTab,
                        onTabSelected = { selectedTab = it },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                }

                // ─── Tab Content ───
                when (selectedTab) {
                    ProfileTab.OVERVIEW -> {
                        // About
                        item {
                            AboutMeSection(
                                bio = uiState.user?.bio,
                                isOwnProfile = true,
                                onEditClick = { showPersonalDetailsDialog = true },
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                        item { ProfileSectionDivider(Modifier.padding(horizontal = 20.dp)) }

                        // Personal Info
                        item {
                            PersonalInfoSection(
                                user = uiState.user,
                                isOwnProfile = true,
                                onEditClick = { showPersonalDetailsDialog = true },
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                        item { ProfileSectionDivider(Modifier.padding(horizontal = 20.dp)) }

                        // Academic Snapshot
                        item {
                            AcademicSnapshotSection(
                                user = uiState.user,
                                attendancePct = uiState.attendancePercentage,
                                cgpa = uiState.cgpa,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    }

                    ProfileTab.PORTFOLIO -> {
                        // Skills by Category
                        item {
                            SkillsByCategorySection(
                                skills = uiState.skills,
                                isOwnProfile = true,
                                onAddSkillClick = { showAddSkillDialog = true },
                                onDeleteSkill = { skillToDelete = it },
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                        item { ProfileSectionDivider(Modifier.padding(horizontal = 20.dp)) }

                        // Achievements
                        item {
                            AchievementsList(
                                achievements = uiState.achievements,
                                isOwnProfile = true,
                                onAddClick = { showAddAchievementDialog = true },
                                onDeleteClick = { achievementToDelete = it },
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                        item { ProfileSectionDivider(Modifier.padding(horizontal = 20.dp)) }

                        // Linked Accounts
                        item {
                            LinkedAccountChips(
                                linkedAccounts = uiState.linkedAccounts,
                                isOwnProfile = true,
                                onEditClick = { showLinkedAccountsDialog = true },
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    }

                    ProfileTab.ACTIVITY -> {
                        // Community Stats
                        item {
                            CommunityStatsSection(
                                user = uiState.user,
                                stats = uiState.communityStats,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                        item { ProfileSectionDivider(Modifier.padding(horizontal = 20.dp)) }

                        // Events
                        item {
                            EventsList(
                                events = uiState.registeredEvents,
                                onEventClick = { onNavigateToEventDetails(it) },
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                        item { ProfileSectionDivider(Modifier.padding(horizontal = 20.dp)) }

                        // Clubs
                        item {
                            ClubsList(
                                clubs = uiState.joinedClubs,
                                isOwnProfile = true,
                                onClubClick = { onNavigateToClubDetails(it) },
                                onExploreClick = onNavigateToClubs,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    }
                }

                // ─── Role Requests (always visible, below tabs) ───
                item { ProfileSectionDivider(Modifier.padding(horizontal = 20.dp)) }
                item {
                    RoleRequestsSection(
                        roleRequests = uiState.roleRequests,
                        onRequestNewRoleClick = { showRoleRequestDialog = true },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                // ─── Settings (always visible, below tabs) ───
                item { ProfileSectionDivider(Modifier.padding(horizontal = 20.dp)) }
                item {
                    SettingsSection(
                        themeMode = themeMode,
                        onThemeSelected = { themeViewModel.setThemeMode(it) },
                        privacySettings = uiState.privacySettings,
                        onPrivacyUpdated = { viewModel.updatePrivacySettings(it) },
                        notificationPreferences = uiState.notificationPreferences,
                        onNotificationUpdated = { viewModel.updateNotificationPreferences(it) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                // ─── Account Actions ───
                item { ProfileSectionDivider(Modifier.padding(horizontal = 20.dp)) }
                item {
                    AccountActionsSection(
                        onExportData = { showExportDataDialog = true },
                        onDeleteAccount = { showDeleteAccountDialog = true },
                        onLogout = {
                            viewModel.logout()
                            onLogoutSuccess()
                        },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }

    // ═══════════════════ DIALOGS ═══════════════════

    if (showPersonalDetailsDialog) {
        PersonalDetailsEditDialog(
            user = uiState.user,
            onDismiss = { showPersonalDetailsDialog = false },
            onSave = { email, phone, gender, dob, hostelStatus, hostelName, roomNo, bio ->
                viewModel.updatePersonalDetails(email, phone, gender, dob, hostelStatus, hostelName, roomNo, bio)
            }
        )
    }

    if (showAddSkillDialog) {
        SkillAddDialog(
            onDismiss = { showAddSkillDialog = false },
            onAdd = { name, cat, prof -> viewModel.addSkill(name, cat, prof) }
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
            onSubmit = { role, org, reason, docUri -> viewModel.submitRoleRequest(role, org, reason, docUri) }
        )
    }

    if (showLinkedAccountsDialog) {
        LinkedAccountsDialog(
            currentAccounts = uiState.linkedAccounts,
            onDismiss = { showLinkedAccountsDialog = false },
            onSave = { updated -> viewModel.updateLinkedAccounts(updated) }
        )
    }

    if (showDeleteAccountDialog) {
        DeleteConfirmationDialog(
            title = "Delete Account",
            message = "Are you sure you want to delete your account? This action is permanent and cannot be undone.",
            onConfirm = { viewModel.logout(); onLogoutSuccess() },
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
                }) { Text("Request Export") }
            },
            dismissButton = { TextButton(onClick = { showExportDataDialog = false }) { Text("Cancel") } }
        )
    }

    if (skillToDelete != null) {
        DeleteConfirmationDialog(
            title = "Delete Skill",
            message = "Are you sure you want to remove this skill from your profile?",
            onConfirm = { viewModel.deleteSkill(skillToDelete!!); skillToDelete = null },
            onDismiss = { skillToDelete = null }
        )
    }

    if (achievementToDelete != null) {
        DeleteConfirmationDialog(
            title = "Delete Achievement",
            message = "Are you sure you want to remove this achievement? This action cannot be undone.",
            onConfirm = { viewModel.deleteAchievement(achievementToDelete!!); achievementToDelete = null },
            onDismiss = { achievementToDelete = null }
        )
    }
}


// ═══════════════════════════════════════════════════════════════
//  ROLE REQUESTS SECTION (own profile only)
// ═══════════════════════════════════════════════════════════════

@Composable
fun RoleRequestsSection(
    roleRequests: List<RoleRequest>,
    onRequestNewRoleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(
            title = "Role Requests",
            icon = Icons.Outlined.AssignmentInd,
            trailingAction = {
                FilledTonalButton(
                    onClick = onRequestNewRoleClick,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Apply", fontSize = 12.sp)
                }
            }
        )
        Spacer(Modifier.height(8.dp))

        if (roleRequests.isEmpty()) {
            EmptyHint("No role requests. Apply for CR, Mess Committee, or Club Volunteer roles.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                roleRequests.forEach { req ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(req.requestedRole, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
                            if (req.reason.isNotBlank()) {
                                Text(req.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                        SuggestionChip(
                            onClick = {},
                            label = {
                                Text(
                                    req.status.displayName,
                                    fontSize = 11.sp,
                                    color = when (req.status) {
                                        RoleRequestStatus.APPROVED -> Color(0xFF4CAF50)
                                        RoleRequestStatus.REJECTED -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}


// ═══════════════════════════════════════════════════════════════
//  SETTINGS SECTION (own profile only)
// ═══════════════════════════════════════════════════════════════

@Composable
fun SettingsSection(
    themeMode: ThemeMode,
    onThemeSelected: (ThemeMode) -> Unit,
    privacySettings: PrivacySettings,
    onPrivacyUpdated: (PrivacySettings) -> Unit,
    notificationPreferences: NotificationPreferences,
    onNotificationUpdated: (NotificationPreferences) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(title = "Settings", icon = Icons.Outlined.Settings)
        Spacer(Modifier.height(8.dp))

        // Appearance
        Text("Appearance", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = themeMode == ThemeMode.SYSTEM, onClick = { onThemeSelected(ThemeMode.SYSTEM) }, label = { Text("System", fontSize = 11.sp) }, modifier = Modifier.weight(1f))
            FilterChip(selected = themeMode == ThemeMode.LIGHT, onClick = { onThemeSelected(ThemeMode.LIGHT) }, label = { Text("Light", fontSize = 11.sp) }, modifier = Modifier.weight(1f))
            FilterChip(selected = themeMode == ThemeMode.DARK, onClick = { onThemeSelected(ThemeMode.DARK) }, label = { Text("Dark", fontSize = 11.sp) }, modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))

        // Privacy
        Text("Privacy", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(4.dp))
        SettingsToggle("Show Skills & Achievements", privacySettings.showSkills) { onPrivacyUpdated(privacySettings.copy(showSkills = it, showAchievements = it)) }
        SettingsToggle("Show Phone Number", privacySettings.showPhoneNumber) { onPrivacyUpdated(privacySettings.copy(showPhoneNumber = it)) }

        Spacer(Modifier.height(12.dp))

        // Notifications
        Text("Notifications", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(4.dp))
        SettingsToggle("Assignments & Exams", notificationPreferences.assignments) { onNotificationUpdated(notificationPreferences.copy(assignments = it, exams = it)) }
        SettingsToggle("Events & Clubs", notificationPreferences.events) { onNotificationUpdated(notificationPreferences.copy(events = it, clubs = it)) }
    }
}

@Composable
private fun SettingsToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}


// ═══════════════════════════════════════════════════════════════
//  ACCOUNT ACTIONS (own profile only)
// ═══════════════════════════════════════════════════════════════

@Composable
fun AccountActionsSection(
    onExportData: () -> Unit,
    onDeleteAccount: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(title = "Account", icon = Icons.Outlined.ManageAccounts)
        Spacer(Modifier.height(4.dp))

        OutlinedButton(onClick = onExportData, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Icon(Icons.Default.Download, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Export My Data (JSON)")
        }

        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Sign Out")
        }

        TextButton(onClick = onDeleteAccount, modifier = Modifier.fillMaxWidth()) {
            Text("Delete Account", color = MaterialTheme.colorScheme.error)
        }
    }
}
