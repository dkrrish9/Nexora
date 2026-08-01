package com.example.nexora.features.community.presentation.people

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.data.model.User
import com.example.nexora.features.dashboard.domain.model.*
import com.example.nexora.features.dashboard.presentation.profile.*
import com.example.nexora.ui.components.NexoraBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeopleProfileScreen(
    onNavigateBack: () -> Unit,
    viewModel: PeopleViewModel = hiltViewModel()
) {
    val uiState by viewModel.profileUiState.collectAsState()
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(ProfileTab.OVERVIEW) }

    // Edit dialog state
    var bio by remember { mutableStateOf("") }
    var skillsInput by remember { mutableStateOf("") }
    var interestsInput by remember { mutableStateOf("") }
    var techStackInput by remember { mutableStateOf("") }
    var githubUrl by remember { mutableStateOf("") }
    var linkedinUrl by remember { mutableStateOf("") }
    var projectsInput by remember { mutableStateOf("") }

    LaunchedEffect(uiState.user) {
        uiState.user?.let { u ->
            bio = u.bio
            skillsInput = u.skills.joinToString(", ")
            interestsInput = u.interests.joinToString(", ")
            techStackInput = u.techStack.joinToString(", ")
            githubUrl = u.githubUrl
            linkedinUrl = u.linkedinUrl
            projectsInput = u.projects.joinToString(", ")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (uiState.isCurrentUser) {
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Profile")
                        }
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
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    // ─── Cover + Avatar + Identity ───
                    item {
                        ProfileCoverHeader(
                            user = user,
                            completenessPct = 0, // Not shown for other students
                            isOwnProfile = false
                        )
                    }

                    // ─── Community Standing ───
                    item {
                        CommunityStatsSection(
                            user = user,
                            stats = mapOf(
                                "reputation" to user.communityReputation,
                                "contribution" to user.contributionScore
                            ),
                            modifier = Modifier.padding(horizontal = 20.dp)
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
                            // Bio
                            if (user.bio.isNotBlank()) {
                                item {
                                    AboutMeSection(
                                        bio = user.bio,
                                        isOwnProfile = false,
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                }
                                item { ProfileSectionDivider(Modifier.padding(horizontal = 20.dp)) }
                            }

                            // Personal Info (privacy-gated)
                            item {
                                PersonalInfoSection(
                                    user = user,
                                    showEmail = privacy.showEmail,
                                    showPhone = privacy.showPhoneNumber,
                                    isOwnProfile = false,
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            }
                        }

                        ProfileTab.PORTFOLIO -> {
                            // Skills (privacy-gated)
                            if (user.skills.isNotEmpty() && privacy.showSkills) {
                                item {
                                    SkillsByCategorySection(
                                        skills = user.skills.map { Skill(name = it) },
                                        isOwnProfile = false,
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                }
                                item { ProfileSectionDivider(Modifier.padding(horizontal = 20.dp)) }
                            }

                            // Tech Stack (privacy-gated)
                            if (user.techStack.isNotEmpty() && privacy.showSkills) {
                                item {
                                    TechStackSection(
                                        techStack = user.techStack,
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                }
                                item { ProfileSectionDivider(Modifier.padding(horizontal = 20.dp)) }
                            }

                            // Interests (privacy-gated)
                            if (user.interests.isNotEmpty() && privacy.showSkills) {
                                item {
                                    InterestsSection(
                                        interests = user.interests,
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                }
                                item { ProfileSectionDivider(Modifier.padding(horizontal = 20.dp)) }
                            }

                            // Projects (privacy-gated)
                            if (user.projects.isNotEmpty() && privacy.showAchievements) {
                                item {
                                    ProjectsSection(
                                        projects = user.projects,
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                }
                                item { ProfileSectionDivider(Modifier.padding(horizontal = 20.dp)) }
                            }

                            // External Links (privacy-gated)
                            if ((user.githubUrl.isNotBlank() || user.linkedinUrl.isNotBlank()) && privacy.showAchievements) {
                                item {
                                    LinkedAccountChips(
                                        linkedAccounts = LinkedAccounts(
                                            githubUrl = user.githubUrl,
                                            linkedinUrl = user.linkedinUrl
                                        ),
                                        isOwnProfile = false,
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                }
                            }
                        }

                        ProfileTab.ACTIVITY -> {
                            item {
                                CommunityStatsSection(
                                    user = user,
                                    stats = emptyMap(),
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            }
                            item {
                                EmptyHint(
                                    "Activity feed coming soon.",
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Profile Dialog (only for own profile)
    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Professional Profile") },
            text = {
                val editScrollState = rememberScrollState()
                Column(
                    modifier = Modifier.verticalScroll(editScrollState),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = skillsInput, onValueChange = { skillsInput = it }, label = { Text("Skills (comma separated)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = techStackInput, onValueChange = { techStackInput = it }, label = { Text("Tech Stack (comma separated)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = interestsInput, onValueChange = { interestsInput = it }, label = { Text("Interests (comma separated)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = projectsInput, onValueChange = { projectsInput = it }, label = { Text("Projects (comma separated)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = githubUrl, onValueChange = { githubUrl = it }, label = { Text("GitHub Profile URL") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = linkedinUrl, onValueChange = { linkedinUrl = it }, label = { Text("LinkedIn Profile URL") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val skills = skillsInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    val interests = interestsInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    val techStack = techStackInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    val projects = projectsInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    viewModel.updateMyProfile(bio, skills, interests, techStack, githubUrl, linkedinUrl, projects) {
                        showEditDialog = false
                    }
                }) { Text("Save Changes") }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Cancel") } }
        )
    }
}


// ═══════════════════════════════════════════════════════════════
//  SIMPLE LIST SECTIONS (used by PeopleProfileScreen for
//  the flat User.skills/techStack/interests/projects lists)
// ═══════════════════════════════════════════════════════════════

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TechStackSection(techStack: List<String>, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(title = "Tech Stack", icon = Icons.Outlined.Code)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            techStack.forEach { tech ->
                SuggestionChip(onClick = {}, label = { Text(tech, fontSize = 12.sp) })
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InterestsSection(interests: List<String>, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(title = "Interests", icon = Icons.Outlined.FavoriteBorder)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            interests.forEach { interest ->
                SuggestionChip(onClick = {}, label = { Text(interest, fontSize = 12.sp) })
            }
        }
    }
}

@Composable
fun ProjectsSection(projects: List<String>, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(title = "Projects", icon = Icons.Outlined.Folder)
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            projects.forEach { proj ->
                Text(
                    text = proj,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}
