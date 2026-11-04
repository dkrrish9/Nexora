package com.example.nexora.core.widget.glance

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceTheme
import androidx.glance.color.ColorProvider
import androidx.glance.material3.ColorProviders
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.TextStyle
import com.example.nexora.core.theme.DarkBackground
import com.example.nexora.core.theme.DarkError
import com.example.nexora.core.theme.DarkErrorContainer
import com.example.nexora.core.theme.DarkOnBackground
import com.example.nexora.core.theme.DarkOnError
import com.example.nexora.core.theme.DarkOnErrorContainer
import com.example.nexora.core.theme.DarkOnPrimary
import com.example.nexora.core.theme.DarkOnPrimaryContainer
import com.example.nexora.core.theme.DarkOnSecondary
import com.example.nexora.core.theme.DarkOnSecondaryContainer
import com.example.nexora.core.theme.DarkOnSurface
import com.example.nexora.core.theme.DarkOnSurfaceVariant
import com.example.nexora.core.theme.DarkOnTertiary
import com.example.nexora.core.theme.DarkOnTertiaryContainer
import com.example.nexora.core.theme.DarkOutline
import com.example.nexora.core.theme.DarkPrimary
import com.example.nexora.core.theme.DarkPrimaryContainer
import com.example.nexora.core.theme.DarkSecondary
import com.example.nexora.core.theme.DarkSecondaryContainer
import com.example.nexora.core.theme.DarkSurface
import com.example.nexora.core.theme.DarkSurfaceVariant
import com.example.nexora.core.theme.DarkTertiary
import com.example.nexora.core.theme.DarkTertiaryContainer
import com.example.nexora.core.theme.LightBackground
import com.example.nexora.core.theme.LightError
import com.example.nexora.core.theme.LightErrorContainer
import com.example.nexora.core.theme.LightOnBackground
import com.example.nexora.core.theme.LightOnError
import com.example.nexora.core.theme.LightOnErrorContainer
import com.example.nexora.core.theme.LightOnPrimary
import com.example.nexora.core.theme.LightOnPrimaryContainer
import com.example.nexora.core.theme.LightOnSecondary
import com.example.nexora.core.theme.LightOnSecondaryContainer
import com.example.nexora.core.theme.LightOnSurface
import com.example.nexora.core.theme.LightOnSurfaceVariant
import com.example.nexora.core.theme.LightOnTertiary
import com.example.nexora.core.theme.LightOnTertiaryContainer
import com.example.nexora.core.theme.LightOutline
import com.example.nexora.core.theme.LightPrimary
import com.example.nexora.core.theme.LightPrimaryContainer
import com.example.nexora.core.theme.LightSecondary
import com.example.nexora.core.theme.LightSecondaryContainer
import com.example.nexora.core.theme.LightSurface
import com.example.nexora.core.theme.LightSurfaceVariant
import com.example.nexora.core.theme.LightTertiary
import com.example.nexora.core.theme.LightTertiaryContainer

object NexoraWidgetTheme {
    val colors = ColorProviders(
        light = lightColorScheme(
            primary = LightPrimary,
            onPrimary = LightOnPrimary,
            primaryContainer = LightPrimaryContainer,
            onPrimaryContainer = LightOnPrimaryContainer,
            secondary = LightSecondary,
            onSecondary = LightOnSecondary,
            secondaryContainer = LightSecondaryContainer,
            onSecondaryContainer = LightOnSecondaryContainer,
            tertiary = LightTertiary,
            onTertiary = LightOnTertiary,
            tertiaryContainer = LightTertiaryContainer,
            onTertiaryContainer = LightOnTertiaryContainer,
            background = LightBackground,
            onBackground = LightOnBackground,
            surface = LightSurface,
            onSurface = LightOnSurface,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightOnSurfaceVariant,
            error = LightError,
            onError = LightOnError,
            errorContainer = LightErrorContainer,
            onErrorContainer = LightOnErrorContainer,
            outline = LightOutline,
        ),
        dark = darkColorScheme(
            primary = DarkPrimary,
            onPrimary = DarkOnPrimary,
            primaryContainer = DarkPrimaryContainer,
            onPrimaryContainer = DarkOnPrimaryContainer,
            secondary = DarkSecondary,
            onSecondary = DarkOnSecondary,
            secondaryContainer = DarkSecondaryContainer,
            onSecondaryContainer = DarkOnSecondaryContainer,
            tertiary = DarkTertiary,
            onTertiary = DarkOnTertiary,
            tertiaryContainer = DarkTertiaryContainer,
            onTertiaryContainer = DarkOnTertiaryContainer,
            background = DarkBackground,
            onBackground = DarkOnBackground,
            surface = DarkSurface,
            onSurface = DarkOnSurface,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkOnSurfaceVariant,
            error = DarkError,
            onError = DarkOnError,
            errorContainer = DarkErrorContainer,
            onErrorContainer = DarkOnErrorContainer,
            outline = DarkOutline,
        )
    )

    // Status colors
    val Success = ColorProvider(day = Color(0xFF2E7D32), night = Color(0xFF81C784))
    val Warning = ColorProvider(day = Color(0xFFEF6C00), night = Color(0xFFFFB74D))
    val Error = ColorProvider(day = Color(0xFFC62828), night = Color(0xFFE57373))
}

@Composable
fun NexoraGlanceTheme(content: @Composable () -> Unit) {
    GlanceTheme(colors = NexoraWidgetTheme.colors) {
        content()
    }
}

object GlanceTypography {
    val titleLarge = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.SansSerif
    )
    val titleMedium = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Medium,
        fontFamily = FontFamily.SansSerif
    )
    val bodyLarge = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        fontFamily = FontFamily.SansSerif
    )
    val bodyMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        fontFamily = FontFamily.SansSerif
    )
    val labelSmall = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        fontFamily = FontFamily.SansSerif
    )
    val numberLarge = TextStyle(
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.SansSerif
    )
}