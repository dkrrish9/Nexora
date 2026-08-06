package com.example.nexora.features.dashboard.presentation.home

sealed class WidgetState<out T> {
    object Loading : WidgetState<Nothing>()
    data class Success<out T>(val data: T) : WidgetState<T>()
    data class Error(val message: String) : WidgetState<Nothing>()
    object Empty : WidgetState<Nothing>()
}
