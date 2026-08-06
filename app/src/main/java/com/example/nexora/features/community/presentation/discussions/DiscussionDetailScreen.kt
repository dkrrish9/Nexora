package com.example.nexora.features.community.presentation.discussions

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import coil.compose.AsyncImage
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
import com.example.nexora.features.community.domain.model.Comment
import com.example.nexora.features.community.domain.model.Discussion
import com.example.nexora.ui.components.NexoraBackground
import com.example.nexora.ui.components.DeleteConfirmationDialog
import android.content.Intent
import android.net.Uri
import android.app.DownloadManager
import android.content.Context
import android.os.Environment
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscussionDetailScreen(
    onNavigateBack: () -> Unit,
    highlightedCommentId: String? = null,
    viewModel: DiscussionViewModel = hiltViewModel()
) {
    val uiState by viewModel.detailUiState.collectAsState()
    var commentInput by remember { mutableStateOf("") }
    var replyingToCommentId by remember { mutableStateOf<String?>(null) }
    var replyingToAuthorName by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.comments, highlightedCommentId) {
        if (highlightedCommentId != null && uiState.comments.isNotEmpty()) {
            fun containsComment(comment: Comment): Boolean {
                if (comment.id == highlightedCommentId) return true
                return comment.replies.any { containsComment(it) }
            }
            val rootIndex = uiState.comments.indexOfFirst { containsComment(it) }
            if (rootIndex != -1) {
                var offset = 1 // header
                if (uiState.discussion?.pollOptions?.isNotEmpty() == true) {
                    offset += 1
                }
                offset += 1 // divider
                listState.animateScrollToItem(rootIndex + offset)
            }
        }
    }

    LaunchedEffect(uiState.reportStatusMessage, uiState.errorMessage) {
        uiState.reportStatusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearReportStatusMessage()
        }
        uiState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearErrorMessage()
        }
    }
    
    var showDeleteDialog by remember { mutableStateOf(false) }
    if (showDeleteDialog && uiState.discussion != null) {
        DeleteConfirmationDialog(
            title = "Delete Discussion",
            message = "Are you sure you want to delete this discussion thread? This action cannot be undone.",
            onConfirm = {
                viewModel.deleteDiscussion(uiState.discussion!!.id) {
                    onNavigateBack()
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Discussion Thread", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    uiState.discussion?.let { post ->
                        if (uiState.isModerator) {
                            IconButton(onClick = { viewModel.togglePin(post.id, post.isPinned) }) {
                                Icon(
                                    Icons.Default.PushPin,
                                    contentDescription = "Pin Thread",
                                    tint = if (post.isPinned) MaterialTheme.colorScheme.primary else Color.Gray
                                )
                            }
                            IconButton(onClick = { viewModel.toggleLock(post.id, post.isLocked) }) {
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = "Lock Thread",
                                    tint = if (post.isLocked) MaterialTheme.colorScheme.error else Color.Gray
                                )
                            }
                        }
                        if (post.authorId == uiState.currentUserId || uiState.isModerator) {
                            IconButton(onClick = { showDeleteDialog = true }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Thread", tint = MaterialTheme.colorScheme.error)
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
            } else if (uiState.discussion == null) {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    Text(uiState.errorMessage ?: "Post not found")
                }
            } else {
                val post = uiState.discussion!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            DiscussionHeader(post = post, currentUserId = uiState.currentUserId, viewModel = viewModel)
                        }

                        // Poll UI (if present)
                        if (post.pollOptions.isNotEmpty()) {
                            item {
                                DiscussionPoll(post = post, currentUserId = uiState.currentUserId, onVote = { index ->
                                    viewModel.voteInPoll(post.id, index)
                                })
                            }
                        }

                        item {
                            Divider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Replies (${uiState.comments.size})",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        if (uiState.comments.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "No replies yet. Start the conversation!",
                                        fontSize = 13.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        } else {
                            // Recursively render comment threads
                            items(uiState.comments) { rootComment ->
                                CommentThreadItem(
                                    comment = rootComment,
                                    currentUserId = uiState.currentUserId,
                                    isMod = uiState.isModerator,
                                    depth = 0,
                                    highlightedCommentId = highlightedCommentId,
                                    onReply = { commentId, author ->
                                        replyingToCommentId = commentId
                                        replyingToAuthorName = author
                                    },
                                    onLike = { viewModel.toggleCommentLike(rootComment.id) },
                                    onDelete = { viewModel.deleteComment(rootComment.id, post.id) },
                                    onReport = { reason -> viewModel.reportComment(rootComment.id, reason) }
                                )
                            }
                        }
                    }

                    // Comment / Reply input field
                    if (!post.isLocked) {
                        CommentInputBar(
                            value = commentInput,
                            onValueChange = { commentInput = it },
                            replyingToAuthor = if (replyingToCommentId != null) replyingToAuthorName else null,
                            onCancelReply = {
                                replyingToCommentId = null
                                replyingToAuthorName = ""
                            },
                            onSubmit = {
                                viewModel.submitComment(commentInput, replyingToCommentId)
                                commentInput = ""
                                replyingToCommentId = null
                                replyingToAuthorName = ""
                            }
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Gray.copy(alpha = 0.1f))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("This discussion is locked. No more replies.", color = Color.Gray, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiscussionHeader(
    post: Discussion,
    currentUserId: String,
    viewModel: DiscussionViewModel
) {
    val context = LocalContext.current
    val isLiked = post.likedBy.contains(currentUserId)
    var showRepDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = post.authorName.take(1).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(post.authorName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                var showRepDialog by remember { mutableStateOf(false) }
                if (showRepDialog) {
                    AlertDialog(
                        onDismissRequest = { showRepDialog = false },
                        title = { Text("Reputation Points") },
                        text = { Text("Reputation points are earned by actively participating in the community. You earn points by creating posts, replying to discussions, and receiving upvotes. A higher reputation indicates a trusted and helpful community member.") },
                        confirmButton = {
                            TextButton(onClick = { showRepDialog = false }) { Text("Got it") }
                        }
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { showRepDialog = true }
                ) {
                    Text(
                        text = post.category,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = " • Reputation: ${post.authorReputation}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "Reputation Info",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = post.title,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = post.content,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (post.imageUrl.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            AsyncImage(
                model = post.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 240.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }

        if (post.pdfUrl.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(post.pdfUrl))
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "No app found to open PDF", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("View Online", fontSize = 12.sp)
                }
                
                Button(
                    onClick = {
                        try {
                            val request = DownloadManager.Request(Uri.parse(post.pdfUrl))
                            request.setTitle("${post.title} Attachment")
                            request.setDescription("Downloading PDF")
                            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "Nexora_${System.currentTimeMillis()}.pdf")
                            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                            manager.enqueue(request)
                            Toast.makeText(context, "Downloading PDF...", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Download failed", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download", fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Interaction footer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.toggleLike(post.id) }) {
                    Icon(
                        imageVector = if (isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLiked) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(post.upvotes.toString(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            
            val hasReported = post.reportedBy.contains(currentUserId)
            var showReportDialog by remember { mutableStateOf(false) }
            var showUndoReportDialog by remember { mutableStateOf(false) }

            if (showUndoReportDialog) {
                AlertDialog(
                    onDismissRequest = { showUndoReportDialog = false },
                    title = { Text("Take Report Back") },
                    text = { Text("Are you sure you want to take your report back for this discussion?") },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.reportDiscussion(post.id, "Undo")
                            showUndoReportDialog = false
                        }) { Text("Confirm") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showUndoReportDialog = false }) { Text("Cancel") }
                    }
                )
            }

            if (showReportDialog) {
                var reasonText by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { showReportDialog = false },
                    title = { Text("Report Post") },
                    text = {
                        Column {
                            OutlinedTextField(
                                value = reasonText,
                                onValueChange = { reasonText = it },
                                label = { Text("Reason") },
                                placeholder = { Text("Why are you reporting this?") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Note: This report will only be visible to moderators.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.reportDiscussion(post.id, reasonText.ifBlank { "Inappropriate Content" })
                                showReportDialog = false
                            }
                        ) { Text("Submit") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showReportDialog = false }) { Text("Cancel") }
                    }
                )
            }
            
            IconButton(onClick = { 
                if (hasReported) {
                    showUndoReportDialog = true
                } else {
                    showReportDialog = true 
                }
            }) {
                Icon(
                    Icons.Default.Flag, 
                    contentDescription = if (hasReported) "Undo Report" else "Report Post", 
                    tint = if (hasReported) MaterialTheme.colorScheme.error else Color.Gray
                )
            }
        }
    }
}

@Composable
fun DiscussionPoll(
    post: Discussion,
    currentUserId: String,
    onVote: (Int) -> Unit
) {
    val totalVotes = post.pollVotes.values.sumOf { it.size }
    val userVotedIndex = post.pollVotes.entries.firstOrNull { it.value.contains(currentUserId) }?.key

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Community Poll", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(12.dp))

            post.pollOptions.forEachIndexed { index, option ->
                val votes = post.pollVotes[index.toString()]?.size ?: 0
                val percent = if (totalVotes > 0) (votes.toFloat() / totalVotes.toFloat()) else 0f
                val isSelected = userVotedIndex == index.toString()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onVote(index) }
                ) {
                    // Progress Bar Background
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(percent)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                else Color.LightGray.copy(alpha = 0.2f)
                            )
                            .align(Alignment.CenterStart)
                    )
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { onVote(index) }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(option, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                        }
                        Text("${(percent * 100).toInt()}% ($votes)")
                    }
                }
            }
        }
    }
}

@Composable
fun CommentThreadItem(
    comment: Comment,
    currentUserId: String,
    isMod: Boolean,
    depth: Int,
    highlightedCommentId: String?,
    onReply: (String, String) -> Unit,
    onLike: () -> Unit,
    onDelete: () -> Unit,
    onReport: (String) -> Unit
) {
    val isLiked = comment.likedBy.contains(currentUserId)
    val hasReported = comment.reportedBy.contains(currentUserId)
    var showReportDialog by remember { mutableStateOf(false) }
    var showUndoReportDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    val isHighlighted = comment.id == highlightedCommentId
    val bgColor = if (isHighlighted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else Color.Transparent

    if (showUndoReportDialog) {
        AlertDialog(
            onDismissRequest = { showUndoReportDialog = false },
            title = { Text("Take Report Back") },
            text = { Text("Are you sure you want to take your report back for this reply?") },
            confirmButton = {
                TextButton(onClick = {
                    onReport("Undo")
                    showUndoReportDialog = false
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { showUndoReportDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteConfirmDialog) {
        DeleteConfirmationDialog(
            title = "Delete Reply",
            message = "Are you sure you want to delete this reply? This action cannot be undone.",
            onConfirm = {
                onDelete()
                showDeleteConfirmDialog = false
            },
            onDismiss = { showDeleteConfirmDialog = false }
        )
    }


    if (showReportDialog) {
        var reasonText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report Comment") },
            text = {
                Column {
                    OutlinedTextField(
                        value = reasonText,
                        onValueChange = { reasonText = it },
                        label = { Text("Reason") },
                        placeholder = { Text("Why are you reporting this?") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Note: This report will only be visible to moderators.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onReport(reasonText.ifBlank { "Inappropriate Content" })
                        showReportDialog = false
                    }
                ) { Text("Submit") }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) { Text("Cancel") }
            }
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .padding(start = (depth * 14).dp, top = 8.dp, bottom = 4.dp)
    ) {
        // Thread vertical lines
        if (depth > 0) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            Spacer(modifier = Modifier.width(10.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            // Comment header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color.Gray.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            comment.authorName.take(1).uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(comment.authorName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (comment.authorId == currentUserId || isMod) {
                        IconButton(onClick = { showDeleteConfirmDialog = true }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.6f), modifier = Modifier.size(16.dp))
                        }
                    }
                    IconButton(onClick = { 
                        if (hasReported) {
                            showUndoReportDialog = true
                        } else {
                            showReportDialog = true
                        }
                    }, modifier = Modifier.size(24.dp)) {
                        Icon(
                            Icons.Default.Flag, 
                            contentDescription = if (hasReported) "Undo Report" else "Report", 
                            tint = if (hasReported) MaterialTheme.colorScheme.error else Color.Gray, 
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(comment.content, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            // Comment footer actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onLike() }
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLiked) Color.Red else Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(comment.upvotes.toString(), fontSize = 12.sp, color = Color.Gray)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onReply(comment.id, comment.authorName) }
                ) {
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Reply", tint = Color.Gray, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reply", fontSize = 12.sp, color = Color.Gray)
                }
            }

            // Render sub-replies recursively
            comment.replies.forEach { reply ->
                CommentThreadItem(
                    comment = reply,
                    currentUserId = currentUserId,
                    isMod = isMod,
                    depth = depth + 1,
                    highlightedCommentId = highlightedCommentId,
                    onReply = onReply,
                    onLike = onLike,
                    onDelete = onDelete,
                    onReport = onReport
                )
            }
        }
    }
}

@Composable
fun CommentInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    replyingToAuthor: String?,
    onCancelReply: () -> Unit,
    onSubmit: () -> Unit
) {
    Surface(
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            if (replyingToAuthor != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Replying to @$replyingToAuthor", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    IconButton(onClick = onCancelReply, modifier = Modifier.size(18.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel reply", modifier = Modifier.size(14.dp))
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    placeholder = { Text("Write a reply...") },
                    modifier = Modifier.weight(1f),
                    maxLines = 4,
                    shape = RoundedCornerShape(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onSubmit,
                    enabled = value.isNotBlank(),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        disabledContainerColor = Color.LightGray
                    )
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send")
                }
            }
        }
    }
}
