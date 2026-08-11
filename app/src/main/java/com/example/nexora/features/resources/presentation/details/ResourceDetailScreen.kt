package com.example.nexora.features.resources.presentation.details

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.nexora.features.resources.domain.model.DownloadStatus
import com.example.nexora.features.resources.domain.model.ResourceType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResourceDetailScreen(
    navController: NavController,
    viewModel: ResourceDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Resource") },
            text = { Text("Are you sure you want to completely delete this resource? This will permanently erase the file from the database and Cloudinary servers for everyone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteResource {
                            navController.popBackStack()
                        }
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resource Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (uiState.resource != null) {
                        IconButton(onClick = viewModel::toggleFavorite) {
                            Icon(
                                imageVector = if (uiState.resource!!.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (uiState.resource!!.isFavorite) MaterialTheme.colorScheme.primary else LocalContentColor.current
                            )
                        }
                        if (uiState.canDelete) {
                            IconButton(onClick = { showDeleteDialog = true }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (uiState.error != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(uiState.error!!, color = MaterialTheme.colorScheme.error)
            }
        } else if (uiState.resource != null) {
            val resource = uiState.resource!!
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Type
                    Surface(
                        color = Color(resource.resourceType.colorHex).copy(alpha = 0.1f),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = resource.resourceType.displayName,
                            color = Color(resource.resourceType.colorHex),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = resource.title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Subject: ${resource.subject} • Sem: ${resource.semester} • Branch: ${resource.branch}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    Text(
                        text = "Uploaded by ${resource.uploadedBy} on ${dateFormat.format(Date(resource.uploadDate))}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Description",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = resource.description.ifBlank { "No description provided." },
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Actions
                    val isLinkType = resource.resourceType == ResourceType.VIDEO_LINKS || resource.resourceType == ResourceType.IMPORTANT_LINKS

                    if (isLinkType) {
                        Button(
                            onClick = {
                                try {
                                    val intent = CustomTabsIntent.Builder().build()
                                    intent.launchUrl(context, resource.cloudinaryUrl.toUri())
                                } catch (e: Exception) {
                                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, resource.cloudinaryUrl.toUri())
                                    context.startActivity(intent)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.OpenInBrowser, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open Link")
                        }
                    } else if (resource.downloadStatus == DownloadStatus.DOWNLOADED) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    val localPath = resource.localFilePath
                                    val downloadId = localPath?.toLongOrNull()
                                    
                                    val uri = if (downloadId != null) {
                                        val dm = context.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
                                        dm.getUriForDownloadedFile(downloadId)
                                    } else {
                                        val file = if (localPath != null) java.io.File(localPath) else null
                                        if (file != null && file.exists()) {
                                            try {
                                                androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                            } catch (e: Exception) {
                                                android.net.Uri.fromFile(file)
                                            }
                                        } else null
                                    }
                                    
                                    val mimeType = if (downloadId != null) {
                                        val dm = context.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
                                        dm.getMimeTypeForDownloadedFile(downloadId) ?: "*/*"
                                    } else {
                                        val ext = if (localPath != null) java.io.File(localPath).extension.ifBlank {
                                            android.webkit.MimeTypeMap.getFileExtensionFromUrl(resource.cloudinaryUrl) ?: ""
                                        }.lowercase() else ""
                                        
                                        when (ext) {
                                            "pdf" -> "application/pdf"
                                            "jpg", "jpeg" -> "image/jpeg"
                                            "png" -> "image/png"
                                            "webp" -> "image/webp"
                                            "mp4" -> "video/mp4"
                                            "doc", "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                                            "ppt", "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
                                            "xls", "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                                            "txt" -> "text/plain"
                                            else -> android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
                                        }
                                    }

                                    if (uri != null) {
                                        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                                            setDataAndType(uri, mimeType)
                                            clipData = android.content.ClipData.newRawUri("Resource", uri)
                                            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        try {
                                            context.startActivity(android.content.Intent.createChooser(intent, "Open file with"))
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "No app found to open file", Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        val customTabsIntent = CustomTabsIntent.Builder().build()
                                        customTabsIntent.launchUrl(context, resource.cloudinaryUrl.toUri())
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.OpenInBrowser, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Open")
                            }
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            OutlinedButton(
                                onClick = viewModel::deleteDownloadedFile,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Delete Local")
                            }
                        }
                    } else {
                        Button(
                            onClick = viewModel::downloadResource,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = resource.downloadStatus != DownloadStatus.DOWNLOADING
                        ) {
                            if (resource.downloadStatus == DownloadStatus.DOWNLOADING) {
                                Text("Downloading... ${resource.downloadProgress}%")
                            } else {
                                Icon(Icons.Filled.Download, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Download Offline")
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    OutlinedButton(
                        onClick = {
                            val url = resource.cloudinaryUrl
                            val isMedia = url.endsWith(".png", true) || url.endsWith(".jpg", true) || url.endsWith(".jpeg", true) || url.endsWith(".mp4", true) || url.endsWith(".gif", true) || resource.resourceType.name == "IMAGE" || resource.resourceType.name == "VIDEO"
                            val isOfficeDoc = url.endsWith(".xls", true) || url.endsWith(".xlsx", true) || url.endsWith(".ppt", true) || url.endsWith(".pptx", true)
                            
                            val finalUrl = if (isMedia) {
                                url
                            } else if (isOfficeDoc) {
                                val encodedUrl = java.net.URLEncoder.encode(url, "UTF-8")
                                "https://view.officeapps.live.com/op/view.aspx?src=$encodedUrl"
                            } else {
                                val encodedUrl = java.net.URLEncoder.encode(url, "UTF-8")
                                "https://docs.google.com/gview?embedded=true&url=$encodedUrl"
                            }
                            
                            val intent = CustomTabsIntent.Builder().build()
                            intent.launchUrl(context, finalUrl.toUri())
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.OpenInBrowser, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("View Online")
                    }
                }
            }
        }
    }
}
