package com.example.nexora.features.clubs.presentation.details

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubDetailsScreen(
    onBackClick: () -> Unit,
    onManageClick: (String) -> Unit,
    viewModel: ClubDetailsViewModel = hiltViewModel()
) {
    val club by viewModel.club.collectAsState()
    val isJoined by viewModel.isJoined.collectAsState()
    val announcements by viewModel.announcements.collectAsState()
    val gallery by viewModel.gallery.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(club?.name ?: "Loading...") },
                actions = {
                    if (club != null && viewModel.permissionManager.isClubManager(null)) { 
                        // Real logic would pass User, simplified here
                        Button(onClick = { onManageClick(club!!.id) }) {
                            Text("Manage")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        if (club == null) {
            CircularProgressIndicator(modifier = Modifier.padding(paddingValues))
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(text = club!!.description, style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.toggleJoinStatus() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isJoined) "Leave Club" else "Join Club")
                }
            }

            if (announcements.isNotEmpty()) {
                item {
                    Text(
                        text = "Announcements",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(announcements) { announcement ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = announcement.title, fontWeight = FontWeight.Bold)
                            Text(text = announcement.content)
                        }
                    }
                }
            }

            if (gallery.isNotEmpty()) {
                item {
                    Text(
                        text = "Gallery",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                item {
                    // Simple text for now, could be an image grid
                    Text(text = "${gallery.size} media items available")
                }
            }
        }
    }
}
