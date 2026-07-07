package com.example.nexora.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NexoraDarkColorScheme = darkColorScheme(
    primary = NexoraPrimary,
    onPrimary = NexoraOnPrimary,
    primaryContainer = NexoraPrimaryVariant,
    onPrimaryContainer = NexoraOnPrimary,
    secondary = NexoraSecondary,
    onSecondary = NexoraOnSecondary,
    secondaryContainer = Color(0xFF003F50),
    onSecondaryContainer = NexoraSecondary,
    tertiary = NexoraTertiary,
    onTertiary = NexoraOnTertiary,
    background = NexoraBackground,
    onBackground = NexoraOnBackground,
    surface = NexoraSurface,
    onSurface = NexoraOnSurface,
    surfaceVariant = NexoraSurfaceVariant,
    error = NexoraError,
    onError = NexoraOnError
)

@Composable
fun NexoraTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NexoraDarkColorScheme,
        typography = Typography,
        content = content
    )
}