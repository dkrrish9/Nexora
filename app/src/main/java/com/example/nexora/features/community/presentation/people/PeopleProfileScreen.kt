package com.example.nexora.features.community.presentation.people

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.dashboard.presentation.profile.components.*
import com.example.nexora.ui.components.NexoraBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeopleProfileScreen(
    onNavigateBack: () -> Unit,
    viewModel: PeopleViewModel = hiltViewModel()
) {
    val uiState by viewModel.profileUiState.collectAsState()
    var viewingImageUrl by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        NexoraBackground {
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.user == null) {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    Text("Profile details unavailable")
                }
            } else {
                val user = uiState.user!!
                val privacy = uiState.privacySettings

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 32.dp, top = 8.dp)
                ) {
                    // Profile Header
                    item {
                        ProfileHeader(
                            user = user,
                            onProfilePictureClick = {
                                if (user.profilePicUrl.isNotBlank()) {
                                    viewingImageUrl = user.profilePicUrl
                                }
                            },
                            onChangePictureClick = {} // Not allowed
                        )
                    }

                    // Quick Statistics
                    item {
                        QuickStatistics(
                            achievementsCount = uiState.achievements.size,
                            eventsCount = 0, // Events are private or not fetched for now
                            reputation = user.communityReputation
                        )
                    }

                    // Personal Information (privacy-gated inside or we can just pass filtered user)
                    item {
                        val filteredUser = user.copy(
                            personalEmail = if (privacy.showEmail) user.personalEmail else "Hidden",
                            phoneNumber = if (privacy.showPhoneNumber) user.phoneNumber else "Hidden"
                        )
                        PersonalInformationCard(
                            user = filteredUser,
                            onEditClick = {}, // Not allowed
                            isOwnProfile = false
                        )
                    }

                    // Skills (privacy-gated)
                    if (uiState.skills.isNotEmpty() && privacy.showSkills) {
                        item {
                            SkillsSection(
                                skills = uiState.skills,
                                onAddClick = {},
                                onDeleteSkill = {},
                                onViewAllClick = {},
                                isOwnProfile = false
                            )
                        }
                    }

                    // Achievements (privacy-gated)
                    if (uiState.achievements.isNotEmpty() && privacy.showAchievements) {
                        item {
                            AchievementsSection(
                                achievements = uiState.achievements,
                                onAddClick = {},
                                onDeleteClick = {},
                                onEditClick = {},
                                isOwnProfile = false
                            )
                        }
                    }

                    // Linked Accounts (privacy-gated)
                    if ((uiState.linkedAccounts.githubUrl.isNotBlank() || uiState.linkedAccounts.linkedinUrl.isNotBlank()) && privacy.showAchievements) {
                        item {
                            LinkedAccountsSection(
                                linkedAccounts = uiState.linkedAccounts,
                                onEditClick = {},
                                isOwnProfile = false
                            )
                        }
                    }

                    // Community Activity
                    if (privacy.showCommunityProfile) {
                        item {
                            CommunityActivitySection(
                                stats = mapOf(
                                    "posts" to 5,
                                    "replies" to 14,
                                    "marketplace" to 2,
                                    "teamFinder" to 3,
                                    "lostFound" to 1
                                )
                            )
                        }
                    }
                }
            }
        }
    }
    
    viewingImageUrl?.let { url ->
        com.example.nexora.features.dashboard.presentation.profile.components.ImageViewerDialog(
            imageUrl = url,
            onDismiss = { viewingImageUrl = null }
        )
    }
}
