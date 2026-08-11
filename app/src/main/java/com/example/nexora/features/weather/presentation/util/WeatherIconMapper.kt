package com.example.nexora.features.weather.presentation.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

object WeatherIconMapper {

    fun getWeatherIcon(code: Int): ImageVector {
        return when (code) {
            0 -> Icons.Outlined.WbSunny
            1, 2 -> Icons.Outlined.WbCloudy
            3 -> Icons.Outlined.Cloud
            45, 48 -> Icons.Outlined.Grain
            51, 53, 55, 56, 57 -> Icons.Outlined.WaterDrop
            61, 63, 65, 66, 67, 80, 81, 82 -> Icons.Outlined.WaterDrop
            71, 73, 75, 77, 85, 86 -> Icons.Outlined.AcUnit
            95, 96, 99 -> Icons.Outlined.Thunderstorm
            else -> Icons.Outlined.WbSunny
        }
    }

    fun getWeatherConditionTitle(code: Int): String {
        return when (code) {
            0 -> "Clear Sky"
            1 -> "Mainly Clear"
            2 -> "Partly Cloudy"
            3 -> "Overcast"
            45 -> "Foggy"
            48 -> "Rime Fog"
            51, 53, 55 -> "Drizzle"
            56, 57 -> "Freezing Drizzle"
            61, 63 -> "Light Rain"
            65 -> "Heavy Rain"
            66, 67 -> "Freezing Rain"
            71, 73, 75 -> "Snowfall"
            77 -> "Snow Grains"
            80, 81, 82 -> "Rain Showers"
            85, 86 -> "Snow Showers"
            95 -> "Thunderstorm"
            96, 99 -> "Thunderstorm with Hail"
            else -> "Clear Sky"
        }
    }

    fun getWeatherAccentColor(code: Int): Color {
        return when (code) {
            0, 1 -> Color(0xFFFFB300) // Sunny Amber
            2, 3 -> Color(0xFF78909C) // Blue Grey
            45, 48 -> Color(0xFF90A4AE) // Cool Fog Grey
            51, 53, 55, 61, 63, 80 -> Color(0xFF29B6F6) // Light Rain Blue
            65, 66, 67, 81, 82 -> Color(0xFF0288D1) // Deep Rain Blue
            71, 73, 75, 77, 85, 86 -> Color(0xFF80DEEA) // Ice Cyan
            95, 96, 99 -> Color(0xFF7E57C2) // Storm Purple
            else -> Color(0xFFFFB300)
        }
    }
}
