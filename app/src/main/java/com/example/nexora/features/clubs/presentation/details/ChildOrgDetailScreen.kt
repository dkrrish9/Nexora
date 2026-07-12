package com.example.nexora.features.clubs.presentation.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.nexora.features.clubs.presentation.components.*

import androidx.compose.material.icons.filled.Settings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildOrgDetailScreen(
    onBackClick: () -> Unit,
    onApplyClick: (String, String) -> Unit,
    onManageClick: (String, String) -> Unit,
    viewModel: ChildOrgDetailViewModel = hiltViewModel()
) {
    val child by viewModel.childOrg.collectAsState()
    val announcements by viewModel.announcements.collectAsState()
    val discussions by viewModel.discussions.collectAsState()
    val gallery by viewModel.gallery.collectAsState()
    val projects by viewModel.projects.collectAsState()
    val wallOfFame by viewModel.wallOfFame.collectAsState()
    val resources by viewModel.resources.collectAsState()
    val events by viewModel.events.collectAsState()
    val isCoordinator by viewModel.isCoordinator.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(child?.name ?: "Loading...", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (isCoordinator && child != null) {
                        IconButton(onClick = { onManageClick(child!!.parentId, child!!.childId) }) {
                            Icon(Icons.Default.Settings, contentDescription = "Manage")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (child == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Banner
                Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                    AsyncImage(
                        model = child!!.bannerUrl,
                        contentDescription = "Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = child!!.name,
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = child!!.description,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp
                        )
                    }
                }

                // Features Tabs
                var selectedTab by remember { mutableIntStateOf(0) }
                
                // Determine tabs based on parentId
                val tabs = if (child!!.parentId == "axios") {
                    listOf("Announcements", "Discussion", "Resources", "Gallery", "Events", "Projects", "Members", "Recruitment", "Wall of Fame")
                } else {
                    listOf("Announcements", "Discussion", "Gallery", "Events", "Members", "Recruitment", "Wall of Fame")
                }

                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 16.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title) }
                        )
                    }
                }

                // Content Placeholders & Renderers
                Box(modifier = Modifier.fillMaxSize()) {
                    when (tabs[selectedTab]) {
                        "Announcements" -> {
                            LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                items(announcements) { announcement ->
                                    AnnouncementCard(announcement)
                                }
                            }
                        }
                        "Discussion" -> {
                            LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                items(discussions) { discussion ->
                                    DiscussionCard(discussion)
                                }
                            }
                        }
                        "Projects" -> {
                            LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                items(projects) { project ->
                                    ProjectCard(project)
                                }
                            }
                        }
                        "Wall of Fame" -> {
                            LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                items(wallOfFame) { entry ->
                                    WallOfFameCard(entry)
                                }
                            }
                        }
                        "Gallery" -> {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                modifier = Modifier.fillMaxSize().padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                gridItems(gallery) { media ->
                                    AsyncImage(
                                        model = media.url,
                                        contentDescription = "Gallery Image",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.aspectRatio(1f)
                                    )
                                }
                            }
                        }
                        "Resources" -> {
                            LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                items(resources) { resource ->
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Text(resource.title, modifier = Modifier.padding(16.dp))
                                    }
                                }
                            }
                        }
                        "Events" -> {
                            LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                items(events) { event ->
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Text(event.title, modifier = Modifier.padding(16.dp))
                                    }
                                }
                            }
                        }
                        "Recruitment" -> {
                            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (child!!.recruitmentOpen) {
                                        Text("Recruitment is currently open!", style = MaterialTheme.typography.titleMedium)
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Button(onClick = { 
                                            onApplyClick(child!!.parentId, child!!.childId)
                                        }) {
                                            Text("Apply to this Wing")
                                        }
                                    } else {
                                        Text("Recruitment is currently closed.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                        else -> {
                            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Content for ${tabs[selectedTab]} goes here.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
