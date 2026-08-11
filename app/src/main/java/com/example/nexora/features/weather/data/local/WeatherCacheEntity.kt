package com.example.nexora.features.weather.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val id: Int = 1,
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val weatherJson: String,
    val lastUpdatedTimestamp: Long
)

@Dao
interface WeatherCacheDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeatherCache(cache: WeatherCacheEntity)

    @Query("SELECT * FROM weather_cache WHERE id = 1 LIMIT 1")
    suspend fun getWeatherCache(): WeatherCacheEntity?

    @Query("SELECT * FROM weather_cache WHERE id = 1 LIMIT 1")
    fun observeWeatherCache(): Flow<WeatherCacheEntity?>

    @Query("DELETE FROM weather_cache")
    suspend fun clearCache()
}
