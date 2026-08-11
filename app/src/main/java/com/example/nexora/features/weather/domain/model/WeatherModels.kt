package com.example.nexora.features.weather.domain.model

data class WeatherInfo(
    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val stateOrCountry: String = "",
    val current: CurrentWeather,
    val hourlyForecast: List<HourlyForecastItem>,
    val dailyForecast: List<DailyForecastItem>,
    val advice: WeatherAdvice,
    val campusIndicators: CampusWeatherIndicators,
    val lastUpdatedTimestamp: Long = System.currentTimeMillis()
)

data class CurrentWeather(
    val temperatureCelsius: Double,
    val feelsLikeCelsius: Double,
    val weatherCode: Int,
    val conditionTitle: String,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val precipitationMm: Double,
    val rainProbabilityPercent: Int,
    val uvIndex: Double,
    val visibilityKm: Double,
    val pressureHpa: Double
)

data class HourlyForecastItem(
    val timeIso: String,
    val displayTime: String,
    val temperatureCelsius: Double,
    val weatherCode: Int,
    val rainProbabilityPercent: Int
)

data class DailyForecastItem(
    val dayName: String,
    val dateStr: String,
    val minTempCelsius: Double,
    val maxTempCelsius: Double,
    val weatherCode: Int,
    val rainProbabilityPercent: Int
)

data class WeatherAdvice(
    val summary: String,
    val recommendations: List<String>
)

enum class ActivityRating {
    GOOD, MODERATE, POOR
}

enum class AlertLevel {
    LOW, MODERATE, HIGH
}

data class CampusWeatherIndicators(
    val outdoorActivity: ActivityRating,
    val rainAlert: AlertLevel,
    val heatAlert: AlertLevel
)
