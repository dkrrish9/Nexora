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
import com.example.nexora.features.clubs.domain.model.*
import com.example.nexora.features.clubs.domain.model.RecruitmentStatus
import com.example.nexora.features.clubs.presentation.details.components.*

import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.shape.CircleShape
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.webkit.URLUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildOrgDetailScreen(
    initialTab: String? = null,
    onBackClick: () -> Unit,
    onManageClick: (String, String) -> Unit,
    viewModel: ChildOrgDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.refresh()
    }
    
    val child by viewModel.childOrg.collectAsState()
    val announcements by viewModel.announcements.collectAsState()
    val discussions by viewModel.discussions.collectAsState()
    val gallery by viewModel.gallery.collectAsState()
    val wallOfFame by viewModel.wallOfFame.collectAsState()
    val resources by viewModel.resources.collectAsState()
    val members by viewModel.members.collectAsState()
    val permissions by viewModel.permissions.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val uploadState by viewModel.uploadState.collectAsState()
    val currentUserId = viewModel.currentUserId
    val currentCycle by viewModel.currentCycle.collectAsState()

    val tabs = remember(child?.parentId) {
        val baseTabs = mutableListOf("Announcements", "Gallery", "Discussion", "Team", "Recruitment", "Wall of Fame")
        if (child?.parentId == "axios") {
            baseTabs.add(3, "Resources")
        }
        baseTabs
    }
    var selectedTab by remember(tabs, initialTab) { 
        mutableIntStateOf(
            if (initialTab != null && tabs.contains(initialTab)) tabs.indexOf(initialTab) else 0
        ) 
    }
    
    val currentTab = tabs.getOrNull(selectedTab.coerceAtMost(maxOf(0, tabs.size - 1))) ?: ""

    var showCreateAnnouncement by remember { mutableStateOf(false) }
    var showCreateDiscussion by remember { mutableStateOf(false) }
    var showUploadResource by remember { mutableStateOf(false) }
    
    var showDeleteAnnouncementConfirm by remember { mutableStateOf<OrgAnnouncement?>(null) }
    var showDeleteGalleryConfirm by remember { mutableStateOf<OrgGalleryMedia?>(null) }
    var showDeleteDiscussionConfirm by remember { mutableStateOf<OrgDiscussion?>(null) }
    var showDeleteResourceConfirm by remember { mutableStateOf<OrgResource?>(null) }
    var showUploadMedia by remember { mutableStateOf(false) }
    
    var selectedAlbum by remember { mutableStateOf<String?>(null) }
    var enlargedMedia by remember { mutableStateOf<OrgGalleryMedia?>(null) }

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
                    if (permissions.canViewDashboard && child != null) {
                        IconButton(onClick = { onManageClick(child!!.parentId, child!!.childId) }) {
                            Icon(Icons.Default.Settings, contentDescription = "Manage")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            when (currentTab) {
                "Announcements" -> {
                    if (permissions.canCreateAnnouncements) {
                        FloatingActionButton(onClick = { showCreateAnnouncement = true }) { Icon(Icons.Default.Add, "Add") }
                    }
                }

                "Resources" -> {
                    if (permissions.canUploadResources) {
                        FloatingActionButton(onClick = { showUploadResource = true }) { Icon(Icons.Default.Add, "Add") }
                    }
                }
                "Gallery" -> {
                    if (permissions.canManageGallery) {
                        FloatingActionButton(onClick = { showUploadMedia = true }) { Icon(Icons.Default.Add, "Add") }
                    }
                }
            }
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

                ScrollableTabRow(
                    selectedTabIndex = selectedTab.coerceAtMost(tabs.size - 1),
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

                if (uploadState is UploadState.Uploading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when (currentTab) {
                        "Announcements" -> {
                            if (announcements.isEmpty()) {
                                EmptyTabContent("No announcements yet")
                            } else {
                                LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    items(announcements.sortedByDescending { it.isPinned }) { announcement ->
                                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    if (announcement.isPinned) Icon(Icons.Default.PushPin, contentDescription = null, tint = Color(0xFFFF5252), modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(announcement.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                                    Text(SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(announcement.timestamp)), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Text(announcement.authorName, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                                Spacer(Modifier.height(8.dp))
                                                Text(announcement.content, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                    if (permissions.canPinAnnouncements) {
                                                        IconButton(onClick = { viewModel.pinAnnouncement(announcement) }, modifier = Modifier.size(32.dp)) {
                                                            Icon(Icons.Default.PushPin, contentDescription = "Pin")
                                                        }
                                                    }
                                                    if (permissions.canDeleteAnnouncements) {
                                                        IconButton(onClick = { showDeleteAnnouncementConfirm = announcement }, modifier = Modifier.size(32.dp)) {
                                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFF44336))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        "Gallery" -> {
                            if (gallery.isEmpty()) {
                                EmptyTabContent("No gallery items yet")
                            } else {
                                val albums = gallery.groupBy { it.albumName }
                                if (selectedAlbum == null) {
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(2),
                                        modifier = Modifier.fillMaxSize().padding(16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        gridItems(albums.keys.toList()) { albumName ->
                                            Card(shape = RoundedCornerShape(12.dp), onClick = { selectedAlbum = albumName }) {
                                                Box(
                                                    modifier = Modifier.aspectRatio(1f).fillMaxWidth().background(MaterialTheme.colorScheme.secondaryContainer),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Default.Image, contentDescription = "Album", modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                                    Text(albumName, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp))
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
                                            IconButton(onClick = { selectedAlbum = null }) {
                                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                            }
                                            Text(selectedAlbum ?: "", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                        }
                                        val albumMedia = albums[selectedAlbum] ?: emptyList()
                                        LazyVerticalGrid(
                                            columns = GridCells.Fixed(2),
                                            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            gridItems(albumMedia.sortedByDescending { it.timestamp }) { media ->
                                                Card(shape = RoundedCornerShape(12.dp), onClick = { enlargedMedia = media }) {
                                                    Box {
                                                        AsyncImage(
                                                            model = media.url,
                                                            contentDescription = "Gallery Image",
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.aspectRatio(1f).fillMaxWidth()
                                                        )
                                                        if (media.isVideo) {
                                                            Icon(Icons.Default.Videocam, contentDescription = "Video", tint = Color.White, modifier = Modifier.align(Alignment.Center).size(48.dp))
                                                        }
                                                        if (permissions.canManageGallery) {
                                                            IconButton(
                                                                onClick = { showDeleteGalleryConfirm = media },
                                                                modifier = Modifier.align(Alignment.TopEnd).background(Color.Black.copy(alpha = 0.5f), CircleShape).size(32.dp)
                                                            ) {
                                                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.White, modifier = Modifier.size(16.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        "Discussion" -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                if (discussions.isEmpty()) {
                                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                        Text("No messages yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                } else {
                                    LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(discussions.sortedBy { it.timestamp }) { discussion ->
                                            val isMe = discussion.authorId == currentUserId
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start) {
                                                if (!isMe) {
                                                    Box(modifier = Modifier.size(32.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape), contentAlignment = Alignment.Center) {
                                                        Text(discussion.authorName.take(1).uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                                    }
                                                    Spacer(Modifier.width(8.dp))
                                                }
                                                Column(horizontalAlignment = if (isMe) Alignment.End else Alignment.Start, modifier = Modifier.weight(1f, fill = false).padding(end = if (isMe) 0.dp else 48.dp, start = if (isMe) 48.dp else 0.dp)) {
                                                    if (!isMe) {
                                                        Text(discussion.authorName, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                    Card(
                                                        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = if (isMe) 12.dp else 0.dp, bottomEnd = if (isMe) 0.dp else 12.dp),
                                                        colors = CardDefaults.cardColors(containerColor = if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                                    ) {
                                                        Box(modifier = Modifier.padding(12.dp)) {
                                                            Text(discussion.content, color = if (isMe) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                                                        }
                                                    }
                                                    if (isMe || permissions.canDeleteDiscussions) {
                                                        TextButton(onClick = { showDeleteDiscussionConfirm = discussion }, contentPadding = PaddingValues(0.dp), modifier = Modifier.height(24.dp)) {
                                                            Text("Delete", fontSize = 10.sp, color = Color.Red)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                if (permissions.canCreateDiscussion) {
                                    var message by remember { mutableStateOf("") }
                                    Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                                        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            OutlinedTextField(
                                                value = message, 
                                                onValueChange = { message = it },
                                                modifier = Modifier.weight(1f),
                                                placeholder = { Text("Type a message...") },
                                                shape = RoundedCornerShape(24.dp),
                                                maxLines = 3
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            IconButton(
                                                onClick = { 
                                                    if (message.isNotBlank()) { 
                                                        viewModel.createDiscussion("", message, null)
                                                        message = "" 
                                                    } 
                                                },
                                                modifier = Modifier.background(MaterialTheme.colorScheme.primary, CircleShape)
                                            ) {
                                                Icon(Icons.Default.Send, contentDescription = "Send", tint = MaterialTheme.colorScheme.onPrimary)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        "Resources" -> {
                            if (resources.isEmpty()) {
                                EmptyTabContent("No resources yet")
                            } else {
                                val context = LocalContext.current
                                LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    items(resources.sortedByDescending { it.timestamp }) { resource ->
                                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                                val icon = when (resource.type) {
                                                    "PDF", "DOC", "PPT", "XLS" -> androidx.compose.material.icons.Icons.Default.PictureAsPdf
                                                    "LINK" -> androidx.compose.material.icons.Icons.Default.Link
                                                    "VIDEO" -> androidx.compose.material.icons.Icons.Default.PlayCircle
                                                    else -> androidx.compose.material.icons.Icons.Default.InsertDriveFile
                                                }
                                                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                                                Spacer(Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(resource.title, fontWeight = FontWeight.Bold)
                                                    Text(resource.type, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                                                    Text("Added by ${resource.addedBy}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                
                                                Button(onClick = {
                                                    if (URLUtil.isValidUrl(resource.url)) {
                                                        val intent = Intent(Intent.ACTION_VIEW)
                                                        val finalUrl = when {
                                                            resource.type == "PDF" || resource.type == "DOC" -> "https://docs.google.com/viewer?url=${Uri.encode(resource.url)}"
                                                            resource.type == "PPT" || resource.type == "XLS" -> "https://view.officeapps.live.com/op/view.aspx?src=${Uri.encode(resource.url)}"
                                                            else -> resource.url
                                                        }
                                                        intent.data = Uri.parse(finalUrl)
                                                        context.startActivity(intent)
                                                    }
                                                }) {
                                                    Text("Open")
                                                }
                                                
                                                if (permissions.canManageResources) {
                                                    IconButton(onClick = { showDeleteResourceConfirm = resource }) {
                                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFF44336))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        "Team" -> {
                            val teamMembersList by viewModel.teamMembers.collectAsState()
                            if (teamMembersList.isEmpty()) {
                                EmptyTabContent("No team members found")
                            } else {
                                val groupedMembers = teamMembersList.groupBy { member ->
                                    val roleInWing = member.roles.firstOrNull { it.endsWith(child?.childId ?: "") }
                                    val baseRole = roleInWing?.replace("_${child?.parentId}_${child?.childId}", "")
                                        ?.replace("_${child?.childId}", "")
                                        ?.lowercase() ?: "member"
                                    
                                    when {
                                        baseRole.contains("coordinator") -> "Coordinators"
                                        baseRole.contains("senior") -> "Senior Members"
                                        baseRole.contains("volunteer") -> "Volunteers"
                                        baseRole.contains("applicant") -> "Applicants"
                                        else -> "Members"
                                    }
                                }
                                val order = listOf("Coordinators", "Senior Members", "Members", "Volunteers", "Applicants")

                                LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    order.forEach { groupName ->
                                        groupedMembers[groupName]?.let { membersInGroup ->
                                            if (membersInGroup.isNotEmpty()) {
                                                item {
                                                    Text(
                                                        text = groupName,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 18.sp,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                                                    )
                                                }
                                                items(membersInGroup) { member ->
                                                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                                                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                                            Box(
                                                                modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.tertiaryContainer, CircleShape),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text(member.name.take(1).uppercase().ifEmpty { "?" }, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
                                                            }
                                                            Spacer(Modifier.width(12.dp))
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(member.name.ifEmpty { "User" }, fontWeight = FontWeight.SemiBold)
                                                                
                                                                val roleInWing = member.roles.firstOrNull { it.endsWith(child?.childId ?: "") }
                                                                val baseRole = roleInWing?.replace("_${child?.parentId}_${child?.childId}", "")
                                                                    ?.replace("_${child?.childId}", "")
                                                                    ?.replace("_", " ")?.uppercase() ?: "MEMBER"
                                                                
                                                                val displayRole = "$baseRole ${child?.parentId?.uppercase() ?: ""} - ${child?.name?.uppercase() ?: ""} WING"
                                                                
                                                                Text(displayRole, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                                                
                                                                if (member.rollNumber.isNotEmpty()) {
                                                                    Text("${member.rollNumber} • ${member.branch} • Year ${member.year}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        "Recruitment" -> {
                            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.TopCenter) {
                                val cycle = currentCycle
                                if (cycle != null && cycle.status == RecruitmentStatus.OPEN) {
                                    var isApplying by remember { mutableStateOf(false) }
                                    
                                    if (!isApplying) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    "Recruitment is Open!",
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Text(cycle.description.ifEmpty { "Applications are currently being accepted." }, style = MaterialTheme.typography.bodyMedium)
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Button(onClick = { isApplying = true }) {
                                                Text("Apply to this Wing")
                                            }
                                        }
                                    } else {
                                        // Form Fields State
                                        val answers = remember { mutableStateMapOf<String, String>() }
                                        var githubUrl by remember { mutableStateOf("") }
                                        var portfolioUrl by remember { mutableStateOf("") }
                                        var resumeUri by remember { mutableStateOf<Uri?>(null) }
                                        
                                        val resumeLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
                                            resumeUri = uri
                                        }

                                        // Application Form
                                        LazyColumn(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            item {
                                                Text("Application Form", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                                Text("Role: ${cycle.targetRole.name.replace("_", " ")}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                                                Spacer(modifier = Modifier.height(8.dp))
                                            }

                                            items(cycle.customQuestions) { question ->
                                                OutlinedTextField(
                                                    value = answers[question] ?: "",
                                                    onValueChange = { answers[question] = it },
                                                    label = { Text(question) },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    minLines = 2
                                                )
                                            }

                                            item {
                                                OutlinedTextField(
                                                    value = githubUrl,
                                                    onValueChange = { githubUrl = it },
                                                    label = { Text("GitHub URL (Optional)") },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    singleLine = true
                                                )
                                                
                                                OutlinedTextField(
                                                    value = portfolioUrl,
                                                    onValueChange = { portfolioUrl = it },
                                                    label = { Text("Portfolio URL (Optional)") },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    singleLine = true
                                                )

                                                Spacer(modifier = Modifier.height(8.dp))
                                                OutlinedButton(
                                                    onClick = { resumeLauncher.launch("application/pdf") },
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(if (resumeUri != null) "Resume Selected" else "Upload Resume (PDF)")
                                                }
                                            }

                                            item {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                                                    horizontalArrangement = Arrangement.End
                                                ) {
                                                    TextButton(onClick = { isApplying = false }) {
                                                        Text("Cancel")
                                                    }
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Button(
                                                        onClick = {
                                                            viewModel.submitApplication(
                                                                answers = answers.toMap(),
                                                                resumeUri = resumeUri,
                                                                githubUrl = githubUrl,
                                                                portfolioUrl = portfolioUrl
                                                            )
                                                            isApplying = false
                                                        },
                                                        enabled = uploadState != UploadState.Uploading
                                                    ) {
                                                        if (uploadState == UploadState.Uploading) {
                                                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                                        } else {
                                                            Text("Submit Application")
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        when (cycle?.status ?: child!!.recruitmentStatus) {
                                            RecruitmentStatus.OPEN -> { /* Handled above */ }
                                            RecruitmentStatus.COMING_SOON -> {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = MaterialTheme.colorScheme.tertiaryContainer
                                                ) {
                                                    Text(
                                                        "Coming Soon",
                                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(16.dp))
                                                Text("Recruitment will open soon. Stay tuned!", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            RecruitmentStatus.PAUSED -> {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = MaterialTheme.colorScheme.secondaryContainer
                                                ) {
                                                    Text(
                                                        "Paused",
                                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(16.dp))
                                                Text("Recruitment is temporarily paused.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            RecruitmentStatus.CLOSED -> {
                                                Text("Recruitment is currently closed.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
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
                        else -> {
                            EmptyTabContent("Content for $currentTab goes here.")
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    // Confirmation Dialogs
    if (showDeleteAnnouncementConfirm != null) {
        AlertDialog(
            onDismissRequest = { showDeleteAnnouncementConfirm = null },
            title = { Text("Delete Announcement") },
            text = { Text("Are you sure you want to delete this announcement?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteAnnouncement(showDeleteAnnouncementConfirm!!)
                    showDeleteAnnouncementConfirm = null
                }) { Text("Delete", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAnnouncementConfirm = null }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteGalleryConfirm != null) {
        AlertDialog(
            onDismissRequest = { showDeleteGalleryConfirm = null },
            title = { Text("Delete Album") },
            text = { Text("Are you sure you want to delete this album and its media?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteGalleryMedia(showDeleteGalleryConfirm!!)
                    showDeleteGalleryConfirm = null
                }) { Text("Delete", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteGalleryConfirm = null }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteDiscussionConfirm != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDiscussionConfirm = null },
            title = { Text("Delete Message") },
            text = { Text("Are you sure you want to delete this message?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteDiscussion(showDeleteDiscussionConfirm!!)
                    showDeleteDiscussionConfirm = null
                }) { Text("Delete", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDiscussionConfirm = null }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteResourceConfirm != null) {
        AlertDialog(
            onDismissRequest = { showDeleteResourceConfirm = null },
            title = { Text("Delete Resource") },
            text = { Text("Are you sure you want to delete this resource?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteResource(showDeleteResourceConfirm!!)
                    showDeleteResourceConfirm = null
                }) { Text("Delete", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteResourceConfirm = null }) { Text("Cancel") }
            }
        )
    }

    if (showCreateAnnouncement) {
        var title by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }
        var isPinned by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showCreateAnnouncement = false },
            title = { Text("New Announcement") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Content") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isPinned, onCheckedChange = { isPinned = it })
                        Text("Pin this announcement")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank() && content.isNotBlank()) {
                        viewModel.createAnnouncement(title, content, isPinned)
                        showCreateAnnouncement = false
                    }
                }) { Text("Post") }
            },
            dismissButton = { TextButton(onClick = { showCreateAnnouncement = false }) { Text("Cancel") } }
        )
    }


    if (enlargedMedia != null) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { enlargedMedia = null }) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.9f)).padding(16.dp), contentAlignment = Alignment.Center) {
                AsyncImage(
                    model = enlargedMedia!!.url,
                    contentDescription = "Enlarged Media",
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                    contentScale = ContentScale.Fit
                )
                TextButton(onClick = { enlargedMedia = null }, modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)) {
                    Text("Close", color = Color.White)
                }
            }
        }
    }

    if (showUploadMedia) {
        var albumName by remember { mutableStateOf("General") }
        var selectedMediaUri by remember { mutableStateOf<Uri?>(null) }
        
        val mediaPickerLauncher = rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
            selectedMediaUri = uri
        }

        AlertDialog(
            onDismissRequest = { showUploadMedia = false },
            title = { Text("Upload to Gallery") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = albumName, onValueChange = { albumName = it }, label = { Text("Album Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    
                    OutlinedButton(onClick = { mediaPickerLauncher.launch(androidx.activity.result.PickVisualMediaRequest(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageAndVideo)) }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (selectedMediaUri != null) "Media Selected" else "Select Photo or Video")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (selectedMediaUri != null && albumName.isNotBlank()) {
                        viewModel.uploadGalleryMedia(albumName, selectedMediaUri!!)
                        showUploadMedia = false
                    }
                }) { Text("Upload") }
            },
            dismissButton = { TextButton(onClick = { showUploadMedia = false }) { Text("Cancel") } }
        )
    }

    if (showUploadResource) {
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("PDF") }
        var linkUrl by remember { mutableStateOf("") }
        var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
        
        val filePickerLauncher = rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri: Uri? ->
            selectedFileUri = uri
        }

        AlertDialog(
            onDismissRequest = { showUploadResource = false },
            title = { Text("Add Resource") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title*") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject*") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    
                    val types = listOf("PDF", "DOC", "PPT", "XLS", "VIDEO", "LINK")
                    ScrollableTabRow(
                        selectedTabIndex = types.indexOf(type).coerceAtLeast(0),
                        edgePadding = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        types.forEach { t ->
                            Tab(selected = type == t, onClick = { type = t }, text = { Text(t, fontSize = 11.sp) })
                        }
                    }
                    
                    if (type == "LINK" || type == "VIDEO") {
                        OutlinedTextField(value = linkUrl, onValueChange = { linkUrl = it }, label = { Text("URL Link") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    } else {
                        OutlinedButton(onClick = { 
                            filePickerLauncher.launch("*/*")
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (selectedFileUri != null) "File Selected" else "Select File")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank() && subject.isNotBlank()) {
                        if (type == "LINK" || type == "VIDEO") {
                            if (linkUrl.isNotBlank()) {
                                viewModel.uploadResource(title, description, subject, type, null, linkUrl)
                                showUploadResource = false
                            }
                        } else if (selectedFileUri != null) {
                            viewModel.uploadResource(title, description, subject, type, selectedFileUri, null)
                            showUploadResource = false
                        }
                    }
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showUploadResource = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun EmptyTabContent(message: String) {
    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
