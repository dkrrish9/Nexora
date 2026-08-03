package com.example.nexora.core.theme

import android.app.Activity
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

// --- Spacing Options ---
data class Spacing(
    val extraSmall: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 16.dp,
    val large: Dp = 24.dp,
    val extraLarge: Dp = 32.dp
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }
val LocalReduceAnimations = staticCompositionLocalOf { false }

private val NexoraDarkColorScheme = darkColorScheme(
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
    inverseOnSurface = DarkInverseOnSurface,
    inverseSurface = DarkInverseSurface,
    inversePrimary = DarkInversePrimary
)

private val NexoraLightColorScheme = lightColorScheme(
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
    inverseOnSurface = LightInverseOnSurface,
    inverseSurface = LightInverseSurface,
    inversePrimary = LightInversePrimary
)

@Composable
fun animateColorScheme(colorScheme: ColorScheme): ColorScheme {
    val primary by animateColorAsState(colorScheme.primary, tween(500), label = "primary")
    val onPrimary by animateColorAsState(colorScheme.onPrimary, tween(500), label = "onPrimary")
    val primaryContainer by animateColorAsState(colorScheme.primaryContainer, tween(500), label = "primaryContainer")
    val onPrimaryContainer by animateColorAsState(colorScheme.onPrimaryContainer, tween(500), label = "onPrimaryContainer")
    val secondary by animateColorAsState(colorScheme.secondary, tween(500), label = "secondary")
    val onSecondary by animateColorAsState(colorScheme.onSecondary, tween(500), label = "onSecondary")
    val secondaryContainer by animateColorAsState(colorScheme.secondaryContainer, tween(500), label = "secondaryContainer")
    val onSecondaryContainer by animateColorAsState(colorScheme.onSecondaryContainer, tween(500), label = "onSecondaryContainer")
    val tertiary by animateColorAsState(colorScheme.tertiary, tween(500), label = "tertiary")
    val onTertiary by animateColorAsState(colorScheme.onTertiary, tween(500), label = "onTertiary")
    val tertiaryContainer by animateColorAsState(colorScheme.tertiaryContainer, tween(500), label = "tertiaryContainer")
    val onTertiaryContainer by animateColorAsState(colorScheme.onTertiaryContainer, tween(500), label = "onTertiaryContainer")
    val background by animateColorAsState(colorScheme.background, tween(500), label = "background")
    val onBackground by animateColorAsState(colorScheme.onBackground, tween(500), label = "onBackground")
    val surface by animateColorAsState(colorScheme.surface, tween(500), label = "surface")
    val onSurface by animateColorAsState(colorScheme.onSurface, tween(500), label = "onSurface")
    val surfaceVariant by animateColorAsState(colorScheme.surfaceVariant, tween(500), label = "surfaceVariant")
    val onSurfaceVariant by animateColorAsState(colorScheme.onSurfaceVariant, tween(500), label = "onSurfaceVariant")
    val error by animateColorAsState(colorScheme.error, tween(500), label = "error")
    val onError by animateColorAsState(colorScheme.onError, tween(500), label = "onError")
    val errorContainer by animateColorAsState(colorScheme.errorContainer, tween(500), label = "errorContainer")
    val onErrorContainer by animateColorAsState(colorScheme.onErrorContainer, tween(500), label = "onErrorContainer")
    val outline by animateColorAsState(colorScheme.outline, tween(500), label = "outline")

    return ColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        outline = outline,
        outlineVariant = colorScheme.outlineVariant,
        scrim = colorScheme.scrim,
        surfaceTint = colorScheme.surfaceTint,
        inverseOnSurface = colorScheme.inverseOnSurface,
        inverseSurface = colorScheme.inverseSurface,
        inversePrimary = colorScheme.inversePrimary,
        surfaceBright = colorScheme.surfaceBright,
        surfaceDim = colorScheme.surfaceDim,
        surfaceContainer = colorScheme.surfaceContainer,
        surfaceContainerHigh = colorScheme.surfaceContainerHigh,
        surfaceContainerHighest = colorScheme.surfaceContainerHighest,
        surfaceContainerLow = colorScheme.surfaceContainerLow,
        surfaceContainerLowest = colorScheme.surfaceContainerLowest
    )
}

private fun TextStyle.scale(factor: Float): TextStyle {
    return if (fontSize.isSp) {
        copy(
            fontSize = (fontSize.value * factor).sp,
            lineHeight = if (lineHeight.isSp) (lineHeight.value * factor).sp else lineHeight
        )
    } else {
        this
    }
}

private fun Typography.scale(factor: Float): Typography {
    return Typography(
        displayLarge = displayLarge.scale(factor),
        displayMedium = displayMedium.scale(factor),
        displaySmall = displaySmall.scale(factor),
        headlineLarge = headlineLarge.scale(factor),
        headlineMedium = headlineMedium.scale(factor),
        headlineSmall = headlineSmall.scale(factor),
        titleLarge = titleLarge.scale(factor),
        titleMedium = titleMedium.scale(factor),
        titleSmall = titleSmall.scale(factor),
        bodyLarge = bodyLarge.scale(factor),
        bodyMedium = bodyMedium.scale(factor),
        bodySmall = bodySmall.scale(factor),
        labelLarge = labelLarge.scale(factor),
        labelMedium = labelMedium.scale(factor),
        labelSmall = labelSmall.scale(factor)
    )
}

@Composable
fun NexoraTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = true,
    fontSizeSetting: String = "MEDIUM",
    displayDensitySetting: String = "COMFORTABLE",
    highContrastSetting: Boolean = false,
    reduceAnimationsSetting: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    var colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> NexoraDarkColorScheme
        else -> NexoraLightColorScheme
    }

    // High Contrast Adjustments
    if (highContrastSetting) {
        colorScheme = if (darkTheme) {
            colorScheme.copy(
                background = Color.Black,
                surface = Color.Black,
                surfaceContainer = Color.Black,
                surfaceContainerHigh = Color(0xFF121212),
                onBackground = Color.White,
                onSurface = Color.White,
                primary = Color(0xFFBB86FC),
                outline = Color.White
            )
        } else {
            colorScheme.copy(
                background = Color.White,
                surface = Color.White,
                surfaceContainer = Color.White,
                surfaceContainerHigh = Color(0xFFF5F5F5),
                onBackground = Color.Black,
                onSurface = Color.Black,
                primary = Color(0xFF6200EE),
                outline = Color.Black
            )
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    // Font Scaling mapping
    val fontScaleFactor = when (fontSizeSetting) {
        "SMALL" -> 0.85f
        "MEDIUM" -> 1.0f
        "LARGE" -> 1.15f
        "EXTRA_LARGE" -> 1.30f
        else -> 1.0f
    }
    val finalTypography = Typography.scale(fontScaleFactor)

    // Density Spacing mapping
    val spacing = when (displayDensitySetting) {
        "COMPACT" -> Spacing(
            extraSmall = 2.dp,
            small = 4.dp,
            medium = 8.dp,
            large = 16.dp,
            extraLarge = 24.dp
        )
        "COMFORTABLE" -> Spacing()
        "LARGE" -> Spacing(
            extraSmall = 6.dp,
            small = 12.dp,
            medium = 20.dp,
            large = 32.dp,
            extraLarge = 48.dp
        )
        else -> Spacing()
    }

    CompositionLocalProvider(
        LocalSpacing provides spacing,
        LocalReduceAnimations provides reduceAnimationsSetting
    ) {
        MaterialTheme(
            colorScheme = animateColorScheme(colorScheme),
            typography = finalTypography,
            content = content
        )
    }
}
