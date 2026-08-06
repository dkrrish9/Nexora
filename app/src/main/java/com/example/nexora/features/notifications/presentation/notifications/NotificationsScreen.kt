package com.example.nexora.features.notifications.presentation.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.features.notifications.domain.model.Notification
import com.example.nexora.features.notifications.domain.model.NotificationCategory
import com.example.nexora.features.notifications.domain.model.NotificationType
import com.example.nexora.features.notifications.domain.model.TargetType
import com.example.nexora.ui.components.NexoraBackground
import android.text.format.DateUtils

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun NotificationsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToRoute: (String) -> Unit,
    viewModel: NotificationsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    // Delete Confirmation Dialog
    if (uiState.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.setShowDeleteDialog(false) },
            title = { Text("Delete Notifications?") },
            text = { Text("Are you sure you want to delete the selected notification(s)?\nThis action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.deleteSelectedNotifications() }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.setShowDeleteDialog(false) }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            if (uiState.isSelectionMode) {
                TopAppBar(
                    title = { Text("${uiState.selectedIds.size} Selected", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { viewModel.clearSelection() }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear Selection")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.markSelectedAsRead() }) {
                            Icon(Icons.Default.DoneAll, contentDescription = "Mark Selected As Read", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { viewModel.setShowDeleteDialog(true) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Selected", tint = MaterialTheme.colorScheme.error)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                )
            } else {
                TopAppBar(
                    title = { Text("Notifications", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.markAllAsRead() }) {
                            Icon(Icons.Default.DoneAll, contentDescription = "Mark All As Read", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )
            }
        }
    ) { innerPadding ->
        NexoraBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Category Filter Chips
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { viewModel.setCategory(null) },
                            label = { Text("All") }
                        )
                    }
                    items(NotificationCategory.entries.toTypedArray()) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { viewModel.setCategory(category) },
                            label = { Text(category.name.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (uiState.notifications.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.NotificationsNone,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(72.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("No notifications", fontWeight = FontWeight.Bold, color = Color.Gray)
                            Text("You are all caught up!", fontSize = 12.sp, color = Color.Gray.copy(alpha = 0.7f))
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.notifications, key = { it.id }) { notif ->
                            val isSelected = uiState.selectedIds.contains(notif.id)
                            NotificationCard(
                                notification = notif,
                                isSelectionMode = uiState.isSelectionMode,
                                isSelected = isSelected,
                                onLongClick = {
                                    if (!uiState.isSelectionMode) {
                                        viewModel.toggleSelectionMode(notif.id)
                                    }
                                },
                                onClick = {
                                    if (uiState.isSelectionMode) {
                                        viewModel.toggleSelectNotification(notif.id)
                                    } else {
                                        viewModel.markAsRead(notif.id)
                                        val route = notif.actionRoute ?: when (notif.targetType) {
                                            TargetType.DISCUSSION -> "discussion_details/${notif.targetId}"
                                            TargetType.LOST_FOUND -> "lost_found/${notif.targetId}"
                                            TargetType.TEAM -> "team_details/${notif.targetId}"
                                            TargetType.MARKETPLACE -> "marketplace/${notif.targetId}"
                                            TargetType.CLASS -> "timetable"
                                            else -> "dashboard"
                                        }
                                        onNavigateToRoute(route)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun NotificationCard(
    notification: Notification,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onLongClick: () -> Unit = {},
    onClick: () -> Unit
) {
    val unreadColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    val cardColor = if (notification.isRead) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f) else unreadColor

    val senderText = if (notification.sender != null) {
        if (notification.senderNames.size > 1) {
            "${notification.sender.name} and ${notification.senderNames.size - 1} others"
        } else {
            notification.sender.name
        }
    } else {
        when (notification.senderNames.size) {
            0 -> "System"
            1 -> notification.senderNames[0]
            2 -> "${notification.senderNames[0]} and 1 other"
            else -> "${notification.senderNames[0]} and ${notification.senderNames.size - 1} others"
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSelectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onClick() }
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            // Category icon indicator
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        when (notification.category) {
                            NotificationCategory.ACADEMIC -> Color(0xFFE8EAF6)
                            NotificationCategory.COMMUNITY -> Color(0xFFE3F2FD)
                            NotificationCategory.EVENT -> Color(0xFFF3E5F5)
                            NotificationCategory.CLUB -> Color(0xFFE8F5E9)
                            NotificationCategory.PLACEMENT -> Color(0xFFFFF3E0)
                            NotificationCategory.MESS -> Color(0xFFFBE9E7)
                            NotificationCategory.RESOURCE -> Color(0xFFE0F7FA)
                            NotificationCategory.SYSTEM -> Color(0xFFECEFF1)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (notification.category) {
                        NotificationCategory.ACADEMIC -> Icons.Default.School
                        NotificationCategory.COMMUNITY -> Icons.Default.Forum
                        NotificationCategory.EVENT -> Icons.Default.Event
                        NotificationCategory.CLUB -> Icons.Default.Groups
                        NotificationCategory.PLACEMENT -> Icons.Default.Work
                        NotificationCategory.MESS -> Icons.Default.Restaurant
                        NotificationCategory.RESOURCE -> Icons.Default.MenuBook
                        NotificationCategory.SYSTEM -> Icons.Default.Settings
                    },
                    contentDescription = null,
                    tint = when (notification.category) {
                        NotificationCategory.ACADEMIC -> Color(0xFF3F51B5)
                        NotificationCategory.COMMUNITY -> Color(0xFF2196F3)
                        NotificationCategory.EVENT -> Color(0xFF9C27B0)
                        NotificationCategory.CLUB -> Color(0xFF4CAF50)
                        NotificationCategory.PLACEMENT -> Color(0xFFFF9800)
                        NotificationCategory.MESS -> Color(0xFFFF5722)
                        NotificationCategory.RESOURCE -> Color(0xFF00BCD4)
                        NotificationCategory.SYSTEM -> Color(0xFF607D8B)
                    },
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (notification.title.isNotBlank()) notification.title else senderText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = notification.message,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                val timeMillis = if (notification.createdAt > 0) notification.createdAt else notification.timestamp
                val timeString = DateUtils.getRelativeTimeSpanString(
                    timeMillis,
                    System.currentTimeMillis(),
                    DateUtils.MINUTE_IN_MILLIS
                )
                Text(
                    text = timeString.toString(),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }

            if (!notification.isRead && !isSelectionMode) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
    }
}
