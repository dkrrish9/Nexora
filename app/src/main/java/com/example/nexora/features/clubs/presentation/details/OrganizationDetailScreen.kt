package com.example.nexora.features.clubs.presentation.details

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.nexora.features.clubs.domain.model.ChildOrganization
import com.example.nexora.features.clubs.domain.model.Organization
import com.example.nexora.features.clubs.presentation.components.*
import com.example.nexora.features.clubs.presentation.details.components.*
import androidx.compose.material.icons.filled.Add

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrganizationDetailScreen(
    initialTab: String? = null,
    onBackClick: () -> Unit,
    onChildClick: (String) -> Unit,
    onManageClick: (String, String) -> Unit,
    viewModel: OrganizationDetailViewModel = hiltViewModel()
) {
    val org by viewModel.organization.collectAsState()
    val children by viewModel.childOrganizations.collectAsState()
    val permissions by viewModel.permissions.collectAsState()
    val announcements by viewModel.announcements.collectAsState()
    val discussions by viewModel.discussions.collectAsState()
    val gallery by viewModel.gallery.collectAsState()
    val projects by viewModel.projects.collectAsState()
    val wallOfFame by viewModel.wallOfFame.collectAsState()
    val resources by viewModel.resources.collectAsState()
    val events by viewModel.events.collectAsState()
    val userRole by viewModel.userRole.collectAsState()

    val tabs = if (org?.hasChildren == false) {
        buildList {
            add("Overview")
            add("Announcements")
            add("Gallery")
            add("Events")
            add("Recruitment")
            add("Wall of Fame")
            add("Discussion")
            add("Resources")
            if (org?.organizationId == "axios") {
                add("Projects")
            }
        }
    } else {
        emptyList()
    }

    var selectedTab by remember(tabs, initialTab) { 
        mutableIntStateOf(
            if (initialTab != null && tabs.contains(initialTab)) tabs.indexOf(initialTab) else 0
        ) 
    }
    
    val currentTab = if (org?.hasChildren == true) "Wings" else tabs.getOrNull(selectedTab.coerceAtMost(maxOf(0, tabs.size - 1))) ?: ""

    var showCreateAnnouncement by remember { mutableStateOf(false) }
    var showCreateDiscussion by remember { mutableStateOf(false) }
    var showUploadResource by remember { mutableStateOf(false) }
    var showUploadMedia by remember { mutableStateOf(false) }
    var showCreateEvent by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(org?.name ?: "Loading...", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (permissions.canViewDashboard && org?.hasChildren == false) {
                        IconButton(onClick = { onManageClick(org!!.organizationId, "none") }) {
                            Icon(Icons.Default.Settings, contentDescription = "Manage")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (org?.hasChildren == false) {
                when (currentTab) {
                    "Announcements" -> {
                        if (permissions.canCreateAnnouncements) {
                            FloatingActionButton(onClick = { showCreateAnnouncement = true }) { Icon(Icons.Default.Add, "Add") }
                        }
                    }
                    "Discussion" -> {
                        if (permissions.canCreateDiscussion) {
                            FloatingActionButton(onClick = { showCreateDiscussion = true }) { Icon(Icons.Default.Add, "Add") }
                        }
                    }
                    "Resources" -> {
                        if (permissions.canUploadResources) {
                            FloatingActionButton(onClick = { showUploadResource = true }) { Icon(Icons.Default.Add, "Add") }
                        }
                    }
                    "Gallery" -> {
                        if (permissions.canUploadResources) {
                            FloatingActionButton(onClick = { showUploadMedia = true }) { Icon(Icons.Default.Add, "Add") }
                        }
                    }
                    "Events" -> {
                        if (permissions.canManageEvents) {
                            FloatingActionButton(onClick = { showCreateEvent = true }) { Icon(Icons.Default.Add, "Add") }
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (org == null) {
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
                Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                    AsyncImage(
                        model = org!!.bannerUrl,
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
                            text = org!!.name,
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = org!!.description,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp
                        )
                    }
                }

                if (org!!.hasChildren) {
                    // Render Children (Wings/Societies)
                    Text(
                        text = "Wings & Societies",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        gridItems(children) { child ->
                            ChildOrgCard(child = child, onClick = { onChildClick(child.childId) })
                        }
                    }
                } else {
                    ScrollableTabRow(
                        selectedTabIndex = selectedTab.coerceAtMost(maxOf(0, tabs.size - 1)),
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

                    Box(modifier = Modifier.fillMaxSize()) {
                        when (currentTab) {
                            "Overview" -> {
                                Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                                    Text("Overview content", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            "Announcements" -> {
                                if (announcements.isEmpty()) {
                                    EmptyTabContent("No announcements yet")
                                } else {
                                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                        items(announcements) { announcement ->
                                            AnnouncementCard(announcement)
                                        }
                                    }
                                }
                            }
                            "Discussion" -> {
                                if (discussions.isEmpty()) {
                                    EmptyTabContent("No discussions yet")
                                } else {
                                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                        items(discussions) { discussion ->
                                            DiscussionCard(discussion)
                                        }
                                    }
                                }
                            }
                            "Projects" -> {
                                if (projects.isEmpty()) {
                                    EmptyTabContent("No projects yet")
                                } else {
                                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                        items(projects) { project ->
                                            ProjectCard(project)
                                        }
                                    }
                                }
                            }
                            "Wall of Fame" -> {
                                if (wallOfFame.isEmpty()) {
                                    EmptyTabContent("No entries yet")
                                } else {
                                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                        items(wallOfFame) { entry ->
                                            WallOfFameCard(entry)
                                        }
                                    }
                                }
                            }
                            "Gallery" -> {
                                if (gallery.isEmpty()) {
                                    EmptyTabContent("No gallery items yet")
                                } else {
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
                            }
                            "Resources" -> {
                                if (resources.isEmpty()) {
                                    EmptyTabContent("No resources yet")
                                } else {
                                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                        items(resources) { resource ->
                                            Card(modifier = Modifier.fillMaxWidth()) {
                                                Text(resource.title, modifier = Modifier.padding(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                            "Events" -> {
                                if (events.isEmpty()) {
                                    EmptyTabContent("No events yet")
                                } else {
                                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                        items(events) { event ->
                                            Card(modifier = Modifier.fillMaxWidth()) {
                                                Text(event.title, modifier = Modifier.padding(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                            "Recruitment" -> {
                                Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                                    Text("Recruitment Status: Open/Closed")
                                }
                            }
                            else -> {
                                EmptyTabContent("Content for $currentTab goes here.")
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    if (showCreateAnnouncement) {
        CreateAnnouncementDialog(
            onDismiss = { showCreateAnnouncement = false },
            onSubmit = { title, content ->
                viewModel.createAnnouncement(title, content)
                showCreateAnnouncement = false
            }
        )
    }

    if (showCreateDiscussion) {
        CreateDiscussionDialog(
            onDismiss = { showCreateDiscussion = false },
            onSubmit = { title, content ->
                viewModel.createDiscussion(title, content)
                showCreateDiscussion = false
            }
        )
    }

    if (showUploadResource) {
        UploadResourceDialog(
            onDismiss = { showUploadResource = false },
            onSubmit = { title, url, type ->
                viewModel.uploadResource(title, url, type)
                showUploadResource = false
            }
        )
    }

    if (showUploadMedia) {
        UploadMediaDialog(
            onDismiss = { showUploadMedia = false },
            onSubmit = { albumName, url, isVideo ->
                viewModel.uploadGalleryMedia(albumName, url, isVideo)
                showUploadMedia = false
            }
        )
    }

    if (showCreateEvent) {
        CreateEventDialog(
            onDismiss = { showCreateEvent = false },
            onSubmit = { title, date, startTime ->
                viewModel.createEvent(title, date, startTime)
                showCreateEvent = false
            }
        )
    }
}

@Composable
fun ChildOrgCard(
    child: ChildOrganization,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = child.bannerUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = child.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = child.category,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun EmptyTabContent(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
