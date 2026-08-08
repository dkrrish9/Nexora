package com.example.nexora.features.dashboard.presentation.profile.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun AccountSection(
    onExportClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Account",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            AccountActionRow(
                icon = Icons.Default.Download,
                label = "Export My Data (JSON)",
                tint = MaterialTheme.colorScheme.primary,
                onClick = onExportClick
            )
            
            HorizontalDivider(modifier = Modifier.padding(start = 56.dp).padding(vertical = 4.dp), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
            
            AccountActionRow(
                icon = Icons.Default.Logout,
                label = "Sign Out",
                tint = MaterialTheme.colorScheme.onSurface,
                onClick = onSignOutClick
            )
            
            HorizontalDivider(modifier = Modifier.padding(start = 56.dp).padding(vertical = 4.dp), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
            
            AccountActionRow(
                icon = Icons.Default.DeleteForever,
                label = "Delete Account",
                tint = MaterialTheme.colorScheme.error,
                onClick = onDeleteAccountClick
            )
        }
    }
}

@Composable
private fun AccountActionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = tint
        )
    }
}

@Composable
fun ConfirmationDialogs(
    showExportDialog: Boolean,
    onExportConfirm: () -> Unit,
    onExportCancel: () -> Unit,
    showSignOutDialog: Boolean,
    onSignOutConfirm: () -> Unit,
    onSignOutCancel: () -> Unit,
    showDeleteDialog: Boolean,
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit
) {
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = onExportCancel,
            icon = { Icon(Icons.Default.Download, contentDescription = null) },
            title = { Text("Export Your Data") },
            text = { Text("This will generate a JSON file containing your personal Nexora data. Make sure you keep this file secure, as it may contain personal information.") },
            confirmButton = {
                TextButton(onClick = onExportConfirm) { Text("Export") }
            },
            dismissButton = {
                TextButton(onClick = onExportCancel) { Text("Cancel") }
            }
        )
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = onSignOutCancel,
            icon = { Icon(Icons.Default.Logout, contentDescription = null) },
            title = { Text("Sign Out?") },
            text = { Text("You will be signed out of your Nexora account on this device. You can sign in again anytime.") },
            confirmButton = {
                TextButton(onClick = onSignOutConfirm) { Text("Sign Out") }
            },
            dismissButton = {
                TextButton(onClick = onSignOutCancel) { Text("Cancel") }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = onDeleteCancel,
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete Account Permanently?") },
            text = { Text("This action is permanent and cannot be undone. Your account, profile, achievements, activity and associated data will be permanently deleted.") },
            confirmButton = {
                Button(
                    onClick = onDeleteConfirm,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Forever")
                }
            },
            dismissButton = {
                TextButton(onClick = onDeleteCancel) { Text("Cancel") }
            }
        )
    }
}
