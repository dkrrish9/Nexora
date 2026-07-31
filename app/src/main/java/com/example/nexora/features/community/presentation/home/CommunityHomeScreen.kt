package com.example.nexora.features.community.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.nexora.features.community.presentation.navigation.CommunityRoutes
import com.example.nexora.ui.components.NexoraBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityHomeScreen(
    navController: NavController,
    viewModel: CommunityHomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Nexora Community",
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = {
                    IconButton(onClick = { navController.navigate(CommunityRoutes.COMMUNITY_SEARCH) }) {
                        Icon(Icons.Default.Search, contentDescription = "Search Community")
                    }
                    IconButton(onClick = { navController.navigate(com.example.nexora.ui.navigation.Routes.NOTIFICATIONS) }) {
                        BadgedBox(
                            badge = {
                                if (uiState.unreadNotificationsCount > 0) {
                                    Badge(containerColor = MaterialTheme.colorScheme.error) {
                                        Text(uiState.unreadNotificationsCount.toString(), color = Color.White)
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        NexoraBackground {
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        CommunityIntroSection()
                    }

                    item {
                        CommunityCategoryCard(
                            title = "Campus Discussions",
                            description = "Reddit-style channels covering coding, placements, scholarships, and general college banter.",
                            icon = Icons.Default.Forum,
                            startColor = Color(0xFF6C63FF),
                            endColor = Color(0xFF3F3D56),
                            activePosts = uiState.discussionsCount,
                            newToday = uiState.discussionsNewToday,
                            showActive = false,
                            onClick = { navController.navigate(CommunityRoutes.DISCUSSIONS) }
                        )
                    }

                    item {
                        CommunityCategoryCard(
                            title = "Lost & Found",
                            description = "Recover lost valuables or report found items on campus. Track items with verified claim requests.",
                            icon = Icons.Default.Search,
                            startColor = Color(0xFFFF6584),
                            endColor = Color(0xFFC70039),
                            activePosts = uiState.lostFoundCount,
                            newToday = uiState.lostFoundNewToday,
                            onClick = { navController.navigate(CommunityRoutes.LOST_FOUND) }
                        )
                    }

                    item {
                        CommunityCategoryCard(
                            title = "Team Finder",
                            description = "Find developer partners, research buddies, and hackathon teammates. Manage join requests.",
                            icon = Icons.Default.Handshake,
                            startColor = Color(0xFF00B0FF),
                            endColor = Color(0xFF0072B2),
                            activePosts = uiState.teamsCount,
                            newToday = uiState.teamsNewToday,
                            onClick = { navController.navigate(CommunityRoutes.TEAM_FINDER) }
                        )
                    }

                    item {
                        CommunityCategoryCard(
                            title = "Marketplace",
                            description = "Buy and sell bicycles, books, laptops, and hostel essentials inside the campus securely.",
                            icon = Icons.Default.Storefront,
                            startColor = Color(0xFF4CAF50),
                            endColor = Color(0xFF1B5E20),
                            activePosts = uiState.marketplaceCount,
                            newToday = uiState.marketplaceNewToday,
                            onClick = { navController.navigate(CommunityRoutes.MARKETPLACE) }
                        )
                    }

                    item {
                        CommunityCategoryCard(
                            title = "Campus Network (People)",
                            description = "Find, filter, and connect with fellow classmates based on skills, tech stack, and year.",
                            icon = Icons.Default.People,
                            startColor = Color(0xFFFF9800),
                            endColor = Color(0xFFE65100),
                            activePosts = uiState.peopleCount,
                            newToday = 0,
                            showActive = false,
                            exploreLabel = "Connect",
                            onClick = { navController.navigate(CommunityRoutes.PEOPLE_DIRECTORY) }
                        )
                    }

                    if (uiState.isModerator) {
                        item {
                            CommunityCategoryCard(
                                title = "Moderation Panel",
                                description = "Review and manage reported discussions, comments, and listings on campus community channels.",
                                icon = Icons.Default.Shield,
                                startColor = Color(0xFF607D8B),
                                endColor = Color(0xFF263238),
                                activePosts = 0,
                                newToday = 0,
                                exploreLabel = "Manage Reports",
                                onClick = { navController.navigate(CommunityRoutes.MODERATION_PANEL) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommunityIntroSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        Text(
            text = "Welcome to the Campus Hub",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Your direct connection to everyone and everything in the institute.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun CommunityCategoryCard(
    title: String,
    description: String,
    icon: ImageVector,
    startColor: Color,
    endColor: Color,
    activePosts: Int,
    newToday: Int,
    showActive: Boolean = true,
    exploreLabel: String = "Explore",
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(startColor.copy(alpha = 0.85f), endColor.copy(alpha = 0.95f))
                    )
                )
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.7f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = description,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        maxLines = 3,
                        lineHeight = 16.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (showActive) {
                        SuggestionChip(
                            onClick = {},
                            label = { Text("$activePosts Active", color = Color.White, fontSize = 10.sp) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = Color.White.copy(alpha = 0.15f))
                        )
                    }
                    if (newToday > 0) {
                        SuggestionChip(
                            onClick = {},
                            label = { Text("+$newToday Today", color = Color.White, fontSize = 10.sp) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = Color.White.copy(alpha = 0.25f))
                        )
                    }
                }
            }

            // Big background icon on the right
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(100.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.15f),
                    modifier = Modifier.size(90.dp)
                )
                
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = endColor
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.align(Alignment.BottomEnd)
                ) {
                    Text(
                        exploreLabel,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
