package com.example.nexora.core.theme

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class ThemeState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)
