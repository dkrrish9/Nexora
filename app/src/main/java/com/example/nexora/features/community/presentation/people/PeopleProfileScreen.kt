package com.example.nexora.features.community.presentation.people

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.data.model.User
import com.example.nexora.ui.components.NexoraBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeopleProfileScreen(
    onNavigateBack: () -> Unit,
    viewModel: PeopleViewModel = hiltViewModel()
) {
    val uiState by viewModel.profileUiState.collectAsState()
    var showEditDialog by remember { mutableStateOf(false) }

    // Dialog state variables
    var bio by remember { mutableStateOf("") }
    var skillsInput by remember { mutableStateOf("") }
    var interestsInput by remember { mutableStateOf("") }
    var techStackInput by remember { mutableStateOf("") }
    var githubUrl by remember { mutableStateOf("") }
    var linkedinUrl by remember { mutableStateOf("") }
    var projectsInput by remember { mutableStateOf("") }

    // Synchronize edit state when user details load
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
                title = { Text("Student Profile", fontWeight = FontWeight.Bold) },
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

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Card (Avatar + Basic Info)
                    item {
                        ProfileHeaderCard(user = user)
                    }

                    // Reputation stats
                    item {
                        var showGamificationInfo by remember { mutableStateOf(false) }
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Community Standing", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                IconButton(onClick = { showGamificationInfo = true }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Info, contentDescription = "Info", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            ReputationStatsRow(user = user)
                        }

                        if (showGamificationInfo) {
                            AlertDialog(
                                onDismissRequest = { showGamificationInfo = false },
                                title = { Text("Gamification Metrics") },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Reputation points are earned when other students interact positively with your content (like upvoting your posts).", fontSize = 13.sp)
                                        Text("Contribution score is earned when you actively participate in the community (posting, replying, claiming items).", fontSize = 13.sp)
                                    }
                                },
                                confirmButton = {
                                    TextButton(onClick = { showGamificationInfo = false }) {
                                        Text("Got it")
                                    }
                                }
                            )
                        }
                    }

                    // Bio Card
                    if (user.bio.isNotBlank()) {
                        item {
                            ProfileCard(title = "About Me") {
                                Text(user.bio, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    // Skills
                    if (user.skills.isNotEmpty()) {
                        item {
                            ProfileCard(title = "Skills") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    user.skills.forEach { skill ->
                                        SuggestionChip(onClick = {}, label = { Text(skill) })
                                    }
                                }
                            }
                        }
                    }

                    // Tech Stack
                    if (user.techStack.isNotEmpty()) {
                        item {
                            ProfileCard(title = "Tech Stack") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    user.techStack.forEach { tech ->
                                        SuggestionChip(onClick = {}, label = { Text(tech) })
                                    }
                                }
                            }
                        }
                    }

                    // Interests
                    if (user.interests.isNotEmpty()) {
                        item {
                            ProfileCard(title = "Interests") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    user.interests.forEach { interest ->
                                        SuggestionChip(onClick = {}, label = { Text(interest) })
                                    }
                                }
                            }
                        }
                    }

                    // Projects list
                    if (user.projects.isNotEmpty()) {
                        item {
                            ProfileCard(title = "Projects") {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    user.projects.forEach { proj ->
                                        Text("• $proj", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    // Badges section
                    if (user.badges.isNotEmpty()) {
                        item {
                            ProfileCard(title = "Badges & Accomplishments") {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    user.badges.forEach { badge ->
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Default.WorkspacePremium,
                                                contentDescription = null,
                                                tint = Color(0xFFFFD700)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(badge, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // External Links
                    if (user.githubUrl.isNotBlank() || user.linkedinUrl.isNotBlank()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                if (user.githubUrl.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = {},
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("GitHub")
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.Default.Launch, contentDescription = null, modifier = Modifier.size(14.dp))
                                    }
                                }
                                if (user.linkedinUrl.isNotBlank()) {
                                    Button(
                                        onClick = {},
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("LinkedIn")
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.Default.Launch, contentDescription = null, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Profile Dialog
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
                Button(
                    onClick = {
                        val skills = skillsInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        val interests = interestsInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        val techStack = techStackInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        val projects = projectsInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        viewModel.updateMyProfile(bio, skills, interests, techStack, githubUrl, linkedinUrl, projects) {
                            showEditDialog = false
                        }
                    }
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ProfileHeaderCard(user: User) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user.name.take(1).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(user.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(
                text = "${user.branch} • Year ${user.year}",
                fontSize = 13.sp,
                color = Color.Gray
            )
            Text(
                text = user.email,
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun ReputationStatsRow(user: User) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ReputationStatBox(
            title = "Reputation",
            value = user.communityReputation.toString(),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        ReputationStatBox(
            title = "Contribution",
            value = user.contributionScore.toString(),
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ReputationStatBox(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = color)
            Text(title, fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
fun ProfileCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}
