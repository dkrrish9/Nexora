package com.example.nexora.features.resources.domain.model

import androidx.compose.ui.graphics.Color

enum class ResourceType(val displayName: String, val colorHex: Long) {
    NOTES("Notes", 0xFF4CAF50),
    PREVIOUS_YEAR_PAPERS("PYQs", 0xFFF44336),
    BOOKS("Books", 0xFF2196F3),
    LAB_MANUALS("Lab Manuals", 0xFFFF9800),
    PPT("Presentations", 0xFF9C27B0),
    VIDEO_LINKS("Video Links", 0xFFE91E63),
    IMPORTANT_LINKS("Important Links", 0xFF00BCD4)
}
