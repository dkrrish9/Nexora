package com.example.nexora.features.weather.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.weather.domain.model.WeatherInfo
import com.example.nexora.features.weather.domain.repository.WeatherRepository
import com.example.nexora.features.weather.domain.repository.WeatherResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WeatherUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val weatherInfo: WeatherInfo? = null,
    val isCached: Boolean = false,
    val isPermissionRequired: Boolean = false,
    val isLocationDisabled: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    init {
        loadWeather(forceRefresh = false)
    }

    fun loadWeather(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            if (forceRefresh) {
                _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            } else if (_uiState.value.weatherInfo == null) {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }

            weatherRepository.observeWeather(forceRefresh).collect { result ->
                when (result) {
                    is WeatherResult.Loading -> {
                        _uiState.update { it.copy(isLoading = _uiState.value.weatherInfo == null) }
                    }
                    is WeatherResult.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                weatherInfo = result.data,
                                isCached = result.isCached,
                                isPermissionRequired = false,
                                isLocationDisabled = false,
                                errorMessage = null
                            )
                        }
                    }
                    is WeatherResult.PermissionRequired -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                isPermissionRequired = true,
                                isLocationDisabled = false
                            )
                        }
                    }
                    is WeatherResult.LocationDisabled -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                isPermissionRequired = false,
                                isLocationDisabled = true
                            )
                        }
                    }
                    is WeatherResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                weatherInfo = result.cachedData ?: it.weatherInfo,
                                isCached = result.cachedData != null,
                                errorMessage = result.message
                            )
                        }
                    }
                }
            }
        }
    }

    fun refreshWeather() {
        loadWeather(forceRefresh = true)
    }
}
