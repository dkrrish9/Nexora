package com.example.nexora.features.weather.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoApiService {

    @GET("v1/forecast")
    suspend fun getWeatherForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,apparent_temperature,precipitation,weather_code,surface_pressure,wind_speed_10m",
        @Query("hourly") hourly: String = "temperature_2m,relative_humidity_2m,precipitation_probability,weather_code,visibility,uv_index",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max",
        @Query("timezone") timezone: String = "auto"
    ): OpenMeteoResponseDto
}

@JsonClass(generateAdapter = true)
data class OpenMeteoResponseDto(
    @Json(name = "latitude") val latitude: Double? = 0.0,
    @Json(name = "longitude") val longitude: Double? = 0.0,
    @Json(name = "timezone") val timezone: String? = "",
    @Json(name = "current") val current: CurrentWeatherDto? = null,
    @Json(name = "hourly") val hourly: HourlyWeatherDto? = null,
    @Json(name = "daily") val daily: DailyWeatherDto? = null
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
    @Json(name = "time") val time: String? = "",
    @Json(name = "temperature_2m") val temperature2m: Double? = 0.0,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: Int? = 0,
    @Json(name = "apparent_temperature") val apparentTemperature: Double? = 0.0,
    @Json(name = "precipitation") val precipitation: Double? = 0.0,
    @Json(name = "weather_code") val weatherCode: Int? = 0,
    @Json(name = "surface_pressure") val surfacePressure: Double? = 1013.25,
    @Json(name = "wind_speed_10m") val windSpeed10m: Double? = 0.0
)

@JsonClass(generateAdapter = true)
data class HourlyWeatherDto(
    @Json(name = "time") val time: List<String>? = emptyList(),
    @Json(name = "temperature_2m") val temperature2m: List<Double>? = emptyList(),
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: List<Int>? = emptyList(),
    @Json(name = "precipitation_probability") val precipitationProbability: List<Int>? = emptyList(),
    @Json(name = "weather_code") val weatherCode: List<Int>? = emptyList(),
    @Json(name = "visibility") val visibility: List<Double>? = emptyList(),
    @Json(name = "uv_index") val uvIndex: List<Double>? = emptyList()
)

@JsonClass(generateAdapter = true)
data class DailyWeatherDto(
    @Json(name = "time") val time: List<String>? = emptyList(),
    @Json(name = "weather_code") val weatherCode: List<Int>? = emptyList(),
    @Json(name = "temperature_2m_max") val temperature2mMax: List<Double>? = emptyList(),
    @Json(name = "temperature_2m_min") val temperature2mMin: List<Double>? = emptyList(),
    @Json(name = "precipitation_probability_max") val precipitationProbabilityMax: List<Int>? = emptyList()
)
