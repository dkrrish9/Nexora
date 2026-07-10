package com.example.nexora.features.document.presentation.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.nexora.features.document.domain.model.Document
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri

@Composable
fun DocumentCard(
    document: Document,
    canEdit: Boolean,
    onDelete: (String) -> Unit
) {
    val context = LocalContext.current
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                try {
                    val url = document.externalUrl
                    val isMedia = url.endsWith(".png", true) || url.endsWith(".jpg", true) || url.endsWith(".jpeg", true) || url.endsWith(".mp4", true) || url.endsWith(".gif", true)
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
                } catch (e: Exception) {
                    // Fallback to standard browser intent
                    val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse(document.externalUrl))
                    context.startActivity(fallbackIntent)
                }
            },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.OpenInBrowser,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = document.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Uploaded by ${document.uploadedByName} on ${sdf.format(Date(document.uploadedAt))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
            if (canEdit) {
                IconButton(onClick = { onDelete(document.id) }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Document",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
