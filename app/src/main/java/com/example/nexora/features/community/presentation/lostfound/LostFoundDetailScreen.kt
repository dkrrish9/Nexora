package com.example.nexora.features.community.presentation.lostfound

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.nexora.features.community.domain.model.ClaimRequest
import com.example.nexora.features.community.domain.model.LostFoundItem
import com.example.nexora.ui.components.NexoraBackground
import com.example.nexora.ui.components.DeleteConfirmationDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LostFoundDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: LostFoundViewModel = hiltViewModel()
) {
    val uiState by viewModel.detailUiState.collectAsState()
    var showClaimDialog by remember { mutableStateOf(false) }
    var claimMessage by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog && uiState.item != null) {
        DeleteConfirmationDialog(
            title = "Delete Item",
            message = "Are you sure you want to delete this lost/found post?",
            onConfirm = {
                viewModel.deleteItem(uiState.item!!.id) {
                    onNavigateBack()
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Item Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    uiState.item?.let { item ->
                        if (item.reporterId == uiState.currentUserId) {
                            IconButton(onClick = { showDeleteDialog = true }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Post", tint = MaterialTheme.colorScheme.error)
                            }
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
            } else if (uiState.item == null) {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    Text("Item details unavailable")
                }
            } else {
                val item = uiState.item!!
                val isOwner = item.reporterId == uiState.currentUserId
                val userClaim = item.claimRequests.firstOrNull { it.userId == uiState.currentUserId }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Image banner
                        item {
                            if (item.imageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = item.imageUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                            }
                        }

                        // Info details
                        item {
                            Column {
                                val isResolved = item.status == "RESOLVED"
                                val typeStr = if (item.isLost) "Lost" else "Found"
                                val (tagText, bgColor, textColor) = when {
                                    isResolved -> Triple("Resolved ($typeStr)", Color(0xFF0288D1), Color.White)
                                    item.isLost -> Triple("Lost", Color(0xFFD32F2F), Color.White)
                                    else -> Triple("Found", Color(0xFF388E3C), Color.White)
                                }

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = bgColor,
                                    contentColor = textColor
                                ) {
                                    Text(
                                        text = tagText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = item.title,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Category: ${item.category} • Status: ${item.status}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        // Metadata cards
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                MetadataBox(
                                    icon = Icons.Default.LocationOn,
                                    title = "Location",
                                    value = item.location,
                                    modifier = Modifier.weight(1f)
                                )
                                MetadataBox(
                                    icon = Icons.Default.CalendarMonth,
                                    title = "Date",
                                    value = item.date,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Description
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Description", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(item.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        // Contact info
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Reporter details", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Name: ${item.reporterName}", fontSize = 13.sp)
                                    Text("Contact: ${item.contactDetails}", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        // Claim Requests management (Owner-only)
                        if (isOwner) {
                            item {
                                Divider()
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Claim Requests (${item.claimRequests.size})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }

                            if (item.claimRequests.isEmpty()) {
                                item {
                                    Text("No claim requests received yet.", fontSize = 13.sp, color = Color.Gray)
                                }
                            } else {
                                items(item.claimRequests) { request ->
                                    ClaimRequestCard(
                                        request = request,
                                        isItemActive = item.status == "ACTIVE",
                                        onRespond = { approve ->
                                            viewModel.respondToClaim(item.id, request.userId, approve)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Claim Actions (Other users)
                    if (!isOwner) {
                        Surface(
                            tonalElevation = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (userClaim == null) {
                                    if (item.status == "ACTIVE") {
                                        Button(
                                            onClick = { showClaimDialog = true },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Claim / Identify Item")
                                        }
                                    } else {
                                        Text("This item has already been resolved or claimed.", color = Color.Gray, fontSize = 14.sp)
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = when (userClaim.status) {
                                            "APPROVED" -> Color(0xFFC8E6C9)
                                            "REJECTED" -> Color(0xFFFFCDD2)
                                            else -> Color(0xFFFFF9C4)
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = "Claim Status: ${userClaim.status}",
                                                fontWeight = FontWeight.Bold,
                                                color = when (userClaim.status) {
                                                    "APPROVED" -> Color(0xFF1B5E20)
                                                    "REJECTED" -> Color(0xFFB71C1C)
                                                    else -> Color(0xFFF57F17)
                                                }
                                            )
                                            Text(
                                                "Your message: \"${userClaim.message}\"",
                                                fontSize = 12.sp,
                                                color = Color.DarkGray
                                            )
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

    // Claim Dialog
    if (showClaimDialog) {
        AlertDialog(
            onDismissRequest = { showClaimDialog = false },
            title = { Text("Submit Claim Request") },
            text = {
                Column {
                    Text(
                        "Provide detail description of the item to help the reporter verify you are the owner (e.g. wallpaper description, unique marks, purchase bills).",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = claimMessage,
                        onValueChange = { claimMessage = it },
                        placeholder = { Text("Enter verification details...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitClaim(uiState.item!!.id, claimMessage)
                        showClaimDialog = false
                    },
                    enabled = claimMessage.isNotBlank()
                ) {
                    Text("Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClaimDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun MetadataBox(
    icon: ImageVector,
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(title, fontSize = 11.sp, color = Color.Gray)
                Text(value, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun ClaimRequestCard(
    request: ClaimRequest,
    isItemActive: Boolean,
    onRespond: (Boolean) -> Unit
) {
    var showApproveDialog by remember { mutableStateOf(false) }
    var showRejectDialog by remember { mutableStateOf(false) }

    if (showApproveDialog) {
        AlertDialog(
            onDismissRequest = { showApproveDialog = false },
            title = { Text("Approve Claim") },
            text = { Text("Are you sure you want to approve this claim? This will mark the issue as resolved and reject all other pending claims.") },
            confirmButton = {
                TextButton(onClick = {
                    onRespond(true)
                    showApproveDialog = false
                }) { Text("Approve") }
            },
            dismissButton = {
                TextButton(onClick = { showApproveDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text("Reject Claim") },
            text = { Text("Are you sure you want to reject this claim?") },
            confirmButton = {
                TextButton(onClick = {
                    onRespond(false)
                    showRejectDialog = false
                }) { Text("Reject", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) { Text("Cancel") }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(request.userName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    text = request.status,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(request.message, fontSize = 13.sp)
            
            if (request.status == "PENDING" && isItemActive) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { showApproveDialog = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                    ) {
                        Text("Approve / Correct Owner")
                    }
                    OutlinedButton(
                        onClick = { showRejectDialog = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                    ) {
                        Text("Reject")
                    }
                }
            } else if (request.status != "PENDING") {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (request.status == "APPROVED") "You approved this claim. The item is resolved." else "You rejected this claim.",
                    color = if (request.status == "APPROVED") Color(0xFF1B5E20) else Color.Gray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}
