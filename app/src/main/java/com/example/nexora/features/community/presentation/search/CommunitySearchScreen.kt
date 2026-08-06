package com.example.nexora.features.community.presentation.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.ui.components.NexoraBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunitySearchScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDiscussion: (String) -> Unit,
    onNavigateToLostFound: (String) -> Unit,
    onNavigateToTeam: (String) -> Unit,
    onNavigateToMarketplace: (String) -> Unit,
    onNavigateToUser: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search Community", fontWeight = FontWeight.Bold) },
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Search Input
                OutlinedTextField(
                    value = uiState.query,
                    onValueChange = { viewModel.search(it) },
                    placeholder = { Text("Search across discussions, marketplace, teams...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.search("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (!uiState.hasSearched) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Search anything on Nexora Community", color = Color.Gray, fontSize = 13.sp)
                    }
                } else if (
                    uiState.discussions.isEmpty() &&
                    uiState.lostFound.isEmpty() &&
                    uiState.teams.isEmpty() &&
                    uiState.marketplace.isEmpty() &&
                    uiState.users.isEmpty()
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No results matching \"${uiState.query}\"", fontWeight = FontWeight.Bold, color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Discussions Results
                        if (uiState.discussions.isNotEmpty()) {
                            item {
                                Text("Discussions (${uiState.discussions.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            items(uiState.discussions) { post ->
                                SearchResultCard(title = post.title, category = post.category, snippet = post.content) {
                                    onNavigateToDiscussion(post.id)
                                }
                            }
                        }

                        // Lost Found Results
                        if (uiState.lostFound.isNotEmpty()) {
                            item {
                                Text("Lost & Found (${uiState.lostFound.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            items(uiState.lostFound) { item ->
                                SearchResultCard(
                                    title = item.title,
                                    category = if (item.status == "RESOLVED") "RESOLVED" else if (item.isLost) "LOST" else "FOUND",
                                    snippet = "Location: ${item.location} • ${item.description}"
                                ) {
                                    onNavigateToLostFound(item.id)
                                }
                            }
                        }

                        // Team Finder Results
                        if (uiState.teams.isNotEmpty()) {
                            item {
                                Text("Teams Finder (${uiState.teams.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            items(uiState.teams) { team ->
                                SearchResultCard(
                                    title = team.projectName,
                                    category = "Roles: " + team.requiredRoles.joinToString(", "),
                                    snippet = team.description
                                ) {
                                    onNavigateToTeam(team.id)
                                }
                            }
                        }

                        // Marketplace Results
                        if (uiState.marketplace.isNotEmpty()) {
                            item {
                                Text("Marketplace (${uiState.marketplace.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            items(uiState.marketplace) { listing ->
                                SearchResultCard(
                                    title = listing.title,
                                    category = "Price: ₹${listing.price.toInt()}",
                                    snippet = listing.description
                                ) {
                                    onNavigateToMarketplace(listing.id)
                                }
                            }
                        }

                        // Classmates Results
                        if (uiState.users.isNotEmpty()) {
                            item {
                                Text("Classmates (${uiState.users.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            items(uiState.users) { user ->
                                SearchResultCard(
                                    title = user.name,
                                    category = "${user.branch} • Year ${user.year}",
                                    snippet = "Skills: " + user.skills.joinToString(", ")
                                ) {
                                    onNavigateToUser(user.uid)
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
fun SearchResultCard(
    title: String,
    category: String,
    snippet: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                Text(category, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(snippet, fontSize = 12.sp, color = Color.Gray, maxLines = 2)
        }
    }
}
