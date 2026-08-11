package com.example.nexora.features.weather.data.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

sealed class LocationResult {
    data class Success(val latitude: Double, val longitude: Double, val cityName: String) : LocationResult()
    object PermissionDenied : LocationResult()
    object LocationDisabled : LocationResult()
    data class Error(val message: String) : LocationResult()
}

@Singleton
class WeatherLocationProvider @Inject constructor(
    private val context: Context,
    private val fusedLocationClient: FusedLocationProviderClient
) {

    fun hasLocationPermission(): Boolean {
        val finePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarsePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return finePermission || coarsePermission
    }

    suspend fun getCurrentLocation(): LocationResult {
        if (!hasLocationPermission()) {
            return LocationResult.PermissionDenied
        }

        try {
            // Attempt last known location first
            var location: Location? = fusedLocationClient.lastLocation.await()

            if (location == null) {
                // Fetch fresh high-accuracy location with timeout
                val tokenSource = CancellationTokenSource()
                location = withTimeoutOrNull(5000L) {
                    fusedLocationClient.getCurrentLocation(
                        Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                        tokenSource.token
                    ).await()
                }
            }

            if (location == null) {
                // Default fallback if GPS is turned off or mock environment: Lucknow coordinates as safe baseline
                return LocationResult.Success(
                    latitude = 26.8467,
                    longitude = 80.9462,
                    cityName = getCityName(26.8467, 80.9462)
                )
            }

            val lat = location.latitude
            val lon = location.longitude
            val city = getCityName(lat, lon)

            return LocationResult.Success(
                latitude = lat,
                longitude = lon,
                cityName = city
            )
        } catch (e: SecurityException) {
            return LocationResult.PermissionDenied
        } catch (e: Exception) {
            return LocationResult.Error(e.message ?: "Failed to acquire device location")
        }
    }

    fun getCityName(lat: Double, lon: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                var resultCity = ""
                geocoder.getFromLocation(lat, lon, 1) { addresses ->
                    if (addresses.isNotEmpty()) {
                        val address = addresses[0]
                        resultCity = address.locality
                            ?: address.subAdminArea
                            ?: address.adminArea
                            ?: address.featureName
                            ?: ""
                    }
                }
                if (resultCity.isNotBlank()) resultCity else formatCoordinateFallback(lat, lon)
            } else {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(lat, lon, 1)
                if (!addresses.isNullOrEmpty()) {
                    val address = addresses[0]
                    address.locality
                        ?: address.subAdminArea
                        ?: address.adminArea
                        ?: address.featureName
                        ?: formatCoordinateFallback(lat, lon)
                } else {
                    formatCoordinateFallback(lat, lon)
                }
            }
        } catch (e: Exception) {
            formatCoordinateFallback(lat, lon)
        }
    }

    private fun formatCoordinateFallback(lat: Double, lon: Double): String {
        val latDirection = if (lat >= 0) "N" else "S"
        val lonDirection = if (lon >= 0) "E" else "W"
        return String.format(Locale.getDefault(), "%.1f°%s, %.1f°%s", Math.abs(lat), latDirection, Math.abs(lon), lonDirection)
    }
}
