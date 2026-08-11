package com.example.nexora.features.weather.domain.repository

import com.example.nexora.features.weather.domain.model.WeatherInfo
import kotlinx.coroutines.flow.Flow

sealed class WeatherResult {
    object Loading : WeatherResult()
    data class Success(val data: WeatherInfo, val isCached: Boolean = false) : WeatherResult()
    data class Error(val message: String, val cachedData: WeatherInfo? = null) : WeatherResult()
    object PermissionRequired : WeatherResult()
    object LocationDisabled : WeatherResult()
}

interface WeatherRepository {
    fun observeWeather(forceRefresh: Boolean = false): Flow<WeatherResult>
    suspend fun getWeather(forceRefresh: Boolean = false): WeatherResult
}
