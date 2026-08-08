package com.example.nexora.features.dashboard.presentation.profile

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.dashboard.presentation.profile.components.*
import com.example.nexora.ui.components.NexoraBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogoutSuccess: () -> Unit,
    onNavigateToClubDetails: (String) -> Unit = {},
    onNavigateToClubs: () -> Unit = {},
    onNavigateToEventDetails: (String) -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showExportDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    // Dialog States
    var showEditPersonalInfo by remember { mutableStateOf(false) }
    var showRoleRequest by remember { mutableStateOf(false) }
    var showAddSkill by remember { mutableStateOf(false) }
    var showAddAchievement by remember { mutableStateOf(false) }
    var showEditLinkedAccounts by remember { mutableStateOf(false) }
    var viewingImageUrl by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.uploadProfilePicture(uri)
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    NexoraBackground {
        var showParticipatedEvents by remember { mutableStateOf(false) }

    if (showParticipatedEvents) {
        com.example.nexora.features.dashboard.presentation.profile.components.ParticipatedEventsScreen(
            events = uiState.registeredEvents,
            onBackClick = { showParticipatedEvents = false },
            onEventClick = onNavigateToEventDetails
        )
    } else {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Profile & Portfolio",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { /* TODO: Back navigation if needed */ }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = { showEditPersonalInfo = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Profile")
                        }
                        IconButton(onClick = { /* TODO: Navigate to Settings */ }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            
            // --- Profile Dialogs ---
            if (showEditPersonalInfo && uiState.user != null) {
                EditPersonalInfoDialog(
                    user = uiState.user!!,
                    onDismiss = { showEditPersonalInfo = false },
                    onSave = { updatedUser ->
                        showEditPersonalInfo = false
                        viewModel.updatePersonalDetails(
                            phoneNumber = updatedUser.phoneNumber,
                            personalEmail = updatedUser.personalEmail,
                            hostelName = updatedUser.hostelName,
                            roomNumber = updatedUser.roomNumber,
                            dob = updatedUser.dob,
                            gender = updatedUser.gender,
                            hostelStatus = updatedUser.hostelStatus,
                            bio = updatedUser.bio
                        )
                    }
                )
            }

            if (showRoleRequest) {
                RoleRequestDialog(
                    onDismiss = { showRoleRequest = false },
                    onSubmit = { roleType ->
                        showRoleRequest = false
                        viewModel.submitRoleRequest(
                            requestedRole = roleType.name,
                            organization = "Nexora Platform",
                            reason = "Requested via App",
                            docUri = null
                        )
                    }
                )
            }

            if (showAddSkill) {
                AddSkillDialog(
                    onDismiss = { showAddSkill = false },
                    onAdd = { name, cat ->
                        showAddSkill = false
                        val skillCategory = try { com.example.nexora.features.dashboard.domain.model.SkillCategory.valueOf(cat.uppercase().replace(" ", "_")) } catch (e: Exception) { com.example.nexora.features.dashboard.domain.model.SkillCategory.OTHER }
                        viewModel.addSkill(name, skillCategory, com.example.nexora.features.dashboard.domain.model.SkillProficiency.INTERMEDIATE)
                    }
                )
            }

            if (showAddAchievement) {
                AddAchievementDialog(
                    onDismiss = { showAddAchievement = false },
                    onAdd = { title, desc, date, issuedBy ->
                        showAddAchievement = false
                        viewModel.addAchievement(
                            title = title, 
                            description = desc, 
                            date = date, 
                            category = com.example.nexora.features.dashboard.domain.model.AchievementCategory.OTHER,
                            issuedBy = issuedBy,
                            imageUri = null,
                            pdfUri = null
                        )
                    }
                )
            }

            if (showEditLinkedAccounts) {
                EditLinkedAccountsDialog(
                    accounts = uiState.linkedAccounts,
                    onDismiss = { showEditLinkedAccounts = false },
                    onSave = { updatedAccounts ->
                        showEditLinkedAccounts = false
                        viewModel.updateLinkedAccounts(updatedAccounts)
                    }
                )
            }

            viewingImageUrl?.let { url ->
                ImageViewerDialog(
                    imageUrl = url,
                    onDismiss = { viewingImageUrl = null }
                )
            }

            // UI Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 32.dp, top = 8.dp)
            ) {
                if (uiState.user == null && uiState.isLoading) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(300.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                } else {
                    // Profile Header
                    item {
                        ProfileHeader(
                            user = uiState.user,
                            onProfilePictureClick = {
                                if (uiState.user?.profilePicUrl?.isNotBlank() == true) {
                                    viewingImageUrl = uiState.user?.profilePicUrl
                                }
                            },
                            onChangePictureClick = { photoPickerLauncher.launch("image/*") }
                        )
                    }

                    // Profile Completion
                    item {
                        ProfileCompletionCard(
                            completeness = uiState.completeness
                        )
                    }

                    // Quick Statistics
                    item {
                        QuickStatistics(
                            clubsCount = uiState.joinedClubs.size,
                            achievementsCount = uiState.achievements.size,
                            eventsCount = uiState.registeredEvents.size,
                            reputation = (uiState.completeness.percentage * 2)
                        )
                    }

                    // Personal Information
                    item {
                        uiState.user?.let { PersonalInformationCard(user = it, onEditClick = { showEditPersonalInfo = true }) }
                    }

                    // Role Requests
                    item {
                        RoleRequestsCard(
                            requests = uiState.roleRequests,
                            onApplyClick = { showRoleRequest = true }
                        )
                    }

                    // Skills
                    item {
                        SkillsSection(
                            skills = uiState.skills,
                            onAddClick = { showAddSkill = true },
                            onDeleteSkill = { viewModel.deleteSkill(it) },
                            onViewAllClick = { Toast.makeText(context, "Viewing all skills", Toast.LENGTH_SHORT).show() }
                        )
                    }

                    // Achievements
                    item {
                        AchievementsSection(
                            achievements = uiState.achievements,
                            onAddClick = { showAddAchievement = true },
                            onDeleteAchievement = { viewModel.deleteAchievement(it) }
                        )
                    }

                    // Linked Accounts
                    item {
                        LinkedAccountsSection(
                            linkedAccounts = uiState.linkedAccounts,
                            onEditClick = { showEditLinkedAccounts = true }
                        )
                    }

                    // Community Activity
                    item {
                        CommunityActivitySection(stats = uiState.communityStats)
                    }

                    // Events Participated
                    item {
                        EventsSection(
                            events = uiState.registeredEvents,
                            onViewAllClick = { showParticipatedEvents = true },
                            onEventClick = onNavigateToEventDetails
                        )
                    }

                    // Clubs & Societies
                    item {
                        ClubsSection(
                            clubs = uiState.joinedClubs,
                            onViewAllClick = onNavigateToClubs,
                            onClubClick = onNavigateToClubDetails
                        )
                    }

                    // Account Section
                    item {
                        AccountSection(
                            onExportClick = { showExportDialog = true },
                            onSignOutClick = { showSignOutDialog = true },
                            onDeleteAccountClick = { showDeleteDialog = true }
                        )
                    }
                }
            }
        }

        // Action Dialogs
        ConfirmationDialogs(
            showExportDialog = showExportDialog,
            onExportConfirm = {
                showExportDialog = false
                viewModel.exportData(context)
            },
            onExportCancel = { showExportDialog = false },
            showSignOutDialog = showSignOutDialog,
            onSignOutConfirm = {
                showSignOutDialog = false
                viewModel.logout()
                onLogoutSuccess()
            },
            onSignOutCancel = { showSignOutDialog = false },
            showDeleteDialog = showDeleteDialog,
            onDeleteConfirm = {
                showDeleteDialog = false
                viewModel.deleteAccount()
                onLogoutSuccess()
            },
            onDeleteCancel = { showDeleteDialog = false }
        )
        }
    }
}
