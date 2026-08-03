package com.example.nexora.core.widget

import android.content.Context
import android.graphics.Color
import android.widget.RemoteViews
import com.example.nexora.R
import kotlinx.coroutines.flow.first

suspend fun applyWidgetTheme(
    context: Context,
    views: RemoteViews,
    widgetPrefManager: WidgetPreferenceManager,
    containerId: Int,
    textViewsToColor: List<Int> = emptyList(),
    secondaryTextViewsToColor: List<Int> = emptyList()
) {
    val appearance = widgetPrefManager.appearance.first()
    val transparentBg = widgetPrefManager.transparentBackground.first()

    val isDark = when (appearance) {
        "DARK" -> true
        "LIGHT" -> false
        else -> {
            val nightModeFlags = context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
            nightModeFlags == android.content.res.Configuration.UI_MODE_NIGHT_YES
        }
    }

    val bgDrawable = if (transparentBg) {
        R.drawable.widget_bg_transparent
    } else if (isDark) {
        R.drawable.widget_bg_dark
    } else {
        R.drawable.widget_bg_light
    }

    views.setInt(containerId, "setBackgroundResource", bgDrawable)

    val primaryColorVal = if (isDark) Color.WHITE else Color.parseColor("#1E1E1E")
    val secondaryColorVal = if (isDark) Color.parseColor("#B3B3B3") else Color.parseColor("#757575")

    textViewsToColor.forEach { id ->
        views.setTextColor(id, primaryColorVal)
    }

    secondaryTextViewsToColor.forEach { id ->
        views.setTextColor(id, secondaryColorVal)
    }
}
