package com.example.nexora.core.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.nexora.core.ui.theme.Dimens

@Composable
fun EmptyStateView(
    title: String,
    message: String,
    icon: ImageVector,
    primaryActionText: String? = null,
    onPrimaryActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    Box(
        modifier = modifier.fillMaxSize().padding(Dimens.spacingL),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor.copy(alpha = 0.8f),
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(Dimens.spacingM))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(Dimens.spacingS))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (primaryActionText != null && onPrimaryActionClick != null) {
                Spacer(modifier = Modifier.height(Dimens.spacingL))
                Button(
                    onClick = onPrimaryActionClick,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(text = primaryActionText, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
