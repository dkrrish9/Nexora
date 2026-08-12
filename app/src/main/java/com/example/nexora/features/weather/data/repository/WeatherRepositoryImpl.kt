package com.example.nexora.features.weather.data.repository

import com.example.nexora.features.weather.data.local.WeatherCacheDao
import com.example.nexora.features.weather.data.local.WeatherCacheEntity
import com.example.nexora.features.weather.data.location.LocationResult
import com.example.nexora.features.weather.data.location.WeatherLocationProvider
import com.example.nexora.features.weather.data.remote.OpenMeteoApiService
import com.example.nexora.features.weather.data.remote.OpenMeteoResponseDto
import com.example.nexora.features.weather.domain.model.*
import com.example.nexora.features.weather.domain.repository.WeatherRepository
import com.example.nexora.features.weather.domain.repository.WeatherResult
import com.example.nexora.features.weather.presentation.util.WeatherIconMapper
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepositoryImpl @Inject constructor(
    private val locationProvider: WeatherLocationProvider,
    private val apiService: OpenMeteoApiService,
    private val weatherCacheDao: WeatherCacheDao
) : WeatherRepository {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val adapter = moshi.adapter(WeatherInfo::class.java)

    override fun observeWeather(forceRefresh: Boolean): Flow<WeatherResult> = flow {
        emit(WeatherResult.Loading)

        val cachedEntity = weatherCacheDao.getWeatherCache()
        var cachedInfo: WeatherInfo? = null

        if (cachedEntity != null) {
            try {
                cachedInfo = adapter.fromJson(cachedEntity.weatherJson)
            } catch (e: Exception) {
                // Ignore corrupt cache
            }
        }

        // If cache is fresh (< 30 mins) and not force refresh, emit cached state first
        val isCacheFresh = cachedEntity != null && (System.currentTimeMillis() - cachedEntity.lastUpdatedTimestamp < 30 * 60 * 1000L)
        if (cachedInfo != null && isCacheFresh && !forceRefresh) {
            emit(WeatherResult.Success(cachedInfo, isCached = true))
            return@flow
        }

        // Emit cached data temporarily while refreshing in background if available
        if (cachedInfo != null) {
            emit(WeatherResult.Success(cachedInfo, isCached = true))
        }

        // Fetch fresh location
        val locRes = locationProvider.getCurrentLocation()
        when (locRes) {
            is LocationResult.PermissionDenied -> {
                if (cachedInfo != null) {
                    emit(WeatherResult.Success(cachedInfo, isCached = true))
                } else {
                    emit(WeatherResult.PermissionRequired)
                }
                return@flow
            }
            is LocationResult.LocationDisabled -> {
                if (cachedInfo != null) {
                    emit(WeatherResult.Success(cachedInfo, isCached = true))
                } else {
                    emit(WeatherResult.LocationDisabled)
                }
                return@flow
            }
            is LocationResult.Error -> {
                if (cachedInfo != null) {
                    emit(WeatherResult.Error(locRes.message, cachedData = cachedInfo))
                } else {
                    emit(WeatherResult.Error(locRes.message))
                }
                return@flow
            }
            is LocationResult.Success -> {
                try {
                    val response = apiService.getWeatherForecast(
                        latitude = locRes.latitude,
                        longitude = locRes.longitude
                    )
                    val freshWeatherInfo = mapResponseToWeatherInfo(locRes.latitude, locRes.longitude, locRes.cityName, response)

                    // Cache to Room DB
                    val jsonStr = adapter.toJson(freshWeatherInfo)
                    weatherCacheDao.insertWeatherCache(
                        WeatherCacheEntity(
                            id = 1,
                            cityName = locRes.cityName,
                            latitude = locRes.latitude,
                            longitude = locRes.longitude,
                            weatherJson = jsonStr,
                            lastUpdatedTimestamp = System.currentTimeMillis()
                        )
                    )

                    emit(WeatherResult.Success(freshWeatherInfo, isCached = false))
                } catch (e: Exception) {
                    if (cachedInfo != null) {
                        emit(WeatherResult.Error("Unable to update weather: ${e.message}", cachedData = cachedInfo))
                    } else {
                        emit(WeatherResult.Error("Weather service temporarily unavailable: ${e.message}"))
                    }
                }
            }
        }
    }

    override suspend fun getWeather(forceRefresh: Boolean): WeatherResult {
        var finalRes: WeatherResult = WeatherResult.Loading
        observeWeather(forceRefresh).collect { finalRes = it }
        return finalRes
    }

    private fun mapResponseToWeatherInfo(
        lat: Double,
        lon: Double,
        cityName: String,
        dto: OpenMeteoResponseDto
    ): WeatherInfo {
        val currDto = dto.current
        val temp = currDto?.temperature2m ?: 25.0
        val feelsLike = currDto?.apparentTemperature ?: temp
        val code = currDto?.weatherCode ?: 0
        val humidity = currDto?.relativeHumidity2m ?: 50
        val wind = currDto?.windSpeed10m ?: 10.0
        val precip = currDto?.precipitation ?: 0.0
        val pressure = currDto?.surfacePressure ?: 1013.25

        // Extract Hourly (Next 24h)
        val hourlyList = mutableListOf<HourlyForecastItem>()
        val hourlyDto = dto.hourly
        val times = hourlyDto?.time ?: emptyList()
        val temps = hourlyDto?.temperature2m ?: emptyList()
        val codes = hourlyDto?.weatherCode ?: emptyList()
        val probs = hourlyDto?.precipitationProbability ?: emptyList()
        val visibilities = hourlyDto?.visibility ?: emptyList()
        val uvIndices = hourlyDto?.uvIndex ?: emptyList()

        val currentUv = uvIndices.firstOrNull { it > 0 } ?: 3.0
        val currentVisibilityKm = if (visibilities.isNotEmpty()) (visibilities[0] / 1000.0) else 10.0
        val currentRainProb = if (probs.isNotEmpty()) probs[0] else 0

        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.getDefault())
        val outputFormat = SimpleDateFormat("h a", Locale.getDefault())
        val now = System.currentTimeMillis()

        for (i in times.indices) {
            if (i < temps.size && i < codes.size) {
                try {
                    val date = inputFormat.parse(times[i])
                    if (date != null && date.time >= now - 3600 * 1000L && hourlyList.size < 24) {
                        val displayTime = outputFormat.format(date)
                        hourlyList.add(
                            HourlyForecastItem(
                                timeIso = times[i],
                                displayTime = displayTime,
                                temperatureCelsius = temps[i],
                                weatherCode = codes[i],
                                rainProbabilityPercent = if (i < probs.size) probs[i] else 0
                            )
                        )
                    }
                } catch (e: Exception) {
                    // Fallback time format
                }
            }
        }

        // Extract 7-Day Forecast
        val dailyList = mutableListOf<DailyForecastItem>()
        val dailyDto = dto.daily
        val dTimes = dailyDto?.time ?: emptyList()
        val dCodes = dailyDto?.weatherCode ?: emptyList()
        val dMaxs = dailyDto?.temperature2mMax ?: emptyList()
        val dMins = dailyDto?.temperature2mMin ?: emptyList()
        val dProbs = dailyDto?.precipitationProbabilityMax ?: emptyList()

        val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dayNameFormat = SimpleDateFormat("EEEE", Locale.getDefault())
        val dateDisplayFormat = SimpleDateFormat("dd MMM", Locale.getDefault())

        val calendar = Calendar.getInstance()
        val todayDayOfYear = calendar.get(Calendar.DAY_OF_YEAR)

        for (i in dTimes.indices) {
            if (i < dMaxs.size && i < dMins.size && i < dCodes.size) {
                try {
                    val date = dayFormat.parse(dTimes[i])
                    if (date != null) {
                        calendar.time = date
                        
                        val today = Calendar.getInstance()
                        val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
                        
                        val isToday = calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR) && calendar.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
                        val isTomorrow = calendar.get(Calendar.YEAR) == tomorrow.get(Calendar.YEAR) && calendar.get(Calendar.DAY_OF_YEAR) == tomorrow.get(Calendar.DAY_OF_YEAR)

                        val dayLabel = when {
                            isToday -> "Today"
                            isTomorrow -> "Tomorrow"
                            else -> dayNameFormat.format(date)
                        }

                        dailyList.add(
                            DailyForecastItem(
                                dayName = dayLabel,
                                dateStr = dateDisplayFormat.format(date),
                                minTempCelsius = dMins[i],
                                maxTempCelsius = dMaxs[i],
                                weatherCode = dCodes[i],
                                rainProbabilityPercent = if (i < dProbs.size) dProbs[i] else 0
                            )
                        )
                    }
                } catch (e: Exception) {
                    // Ignore date parse errors
                }
            }
        }

        // Generate Weather Advice based on API data
        val adviceRecommendations = mutableListOf<String>()
        var summaryText = "Good weather expected today."

        if (currentRainProb > 50 || precip > 1.0) {
            summaryText = "Rain is likely today. Consider carrying an umbrella."
            adviceRecommendations.add("Keep waterproof gear handy when heading to classes.")
        } else if (temp >= 32.0) {
            summaryText = "It's warm today. Stay hydrated."
            adviceRecommendations.add("Drink plenty of water and wear light cotton clothing.")
        } else if (temp in 18.0..28.0 && currentRainProb < 20) {
            summaryText = "Good weather for outdoor activities."
            adviceRecommendations.add("Great conditions for outdoor campus sports or walking.")
        } else if (wind > 25.0) {
            summaryText = "Strong winds are expected today."
            adviceRecommendations.add("Take care when riding bikes across campus.")
        }

        // Generate Campus Indicators
        val outdoorRating = when {
            currentRainProb > 60 || temp > 38.0 || precip > 3.0 -> ActivityRating.POOR
            currentRainProb > 30 || temp > 33.0 || temp < 10.0 -> ActivityRating.MODERATE
            else -> ActivityRating.GOOD
        }

        val rainAlertLevel = when {
            currentRainProb > 60 || precip > 2.0 -> AlertLevel.HIGH
            currentRainProb > 30 || precip > 0.5 -> AlertLevel.MODERATE
            else -> AlertLevel.LOW
        }

        val heatAlertLevel = when {
            temp >= 36.0 || feelsLike >= 38.0 -> AlertLevel.HIGH
            temp >= 32.0 || feelsLike >= 34.0 -> AlertLevel.MODERATE
            else -> AlertLevel.LOW
        }

        return WeatherInfo(
            latitude = lat,
            longitude = lon,
            cityName = cityName,
            current = CurrentWeather(
                temperatureCelsius = temp,
                feelsLikeCelsius = feelsLike,
                weatherCode = code,
                conditionTitle = WeatherIconMapper.getWeatherConditionTitle(code),
                humidityPercent = humidity,
                windSpeedKmh = wind,
                precipitationMm = precip,
                rainProbabilityPercent = currentRainProb,
                uvIndex = currentUv,
                visibilityKm = currentVisibilityKm,
                pressureHpa = pressure
            ),
            hourlyForecast = hourlyList,
            dailyForecast = dailyList,
            advice = WeatherAdvice(summary = summaryText, recommendations = adviceRecommendations),
            campusIndicators = CampusWeatherIndicators(
                outdoorActivity = outdoorRating,
                rainAlert = rainAlertLevel,
                heatAlert = heatAlertLevel
            ),
            lastUpdatedTimestamp = System.currentTimeMillis()
        )
    }
}
