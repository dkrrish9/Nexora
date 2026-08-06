package com.example.nexora.core.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val themePreferenceManager: ThemePreferenceManager
) : ViewModel() {

    private val _isThemeLoaded = kotlinx.coroutines.flow.MutableStateFlow(false)
    val isThemeLoaded: StateFlow<Boolean> = _isThemeLoaded

    val themeMode: StateFlow<ThemeMode> = themePreferenceManager.themeMode
        .onEach { _isThemeLoaded.value = true }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ThemeMode.SYSTEM
        )

    val dynamicColorEnabled: StateFlow<Boolean> = themePreferenceManager.dynamicColorEnabled.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    val fontSize: StateFlow<String> = themePreferenceManager.fontSize.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "MEDIUM"
    )

    val displayDensity: StateFlow<String> = themePreferenceManager.displayDensity.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "COMFORTABLE"
    )

    val language: StateFlow<String> = themePreferenceManager.language.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "en"
    )

    val highContrast: StateFlow<Boolean> = themePreferenceManager.highContrast.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val reduceAnimations: StateFlow<Boolean> = themePreferenceManager.reduceAnimations.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val largerText: StateFlow<Boolean> = themePreferenceManager.largerText.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val improveTouchTargets: StateFlow<Boolean> = themePreferenceManager.improveTouchTargets.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            themePreferenceManager.saveThemeMode(mode)
        }
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        viewModelScope.launch {
            themePreferenceManager.saveDynamicColorEnabled(enabled)
        }
    }

    fun setFontSize(size: String) {
        viewModelScope.launch {
            themePreferenceManager.saveFontSize(size)
        }
    }

    fun setDisplayDensity(density: String) {
        viewModelScope.launch {
            themePreferenceManager.saveDisplayDensity(density)
        }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            themePreferenceManager.saveLanguage(lang)
        }
    }

    fun setHighContrast(enabled: Boolean) {
        viewModelScope.launch {
            themePreferenceManager.saveHighContrast(enabled)
        }
    }

    fun setReduceAnimations(enabled: Boolean) {
        viewModelScope.launch {
            themePreferenceManager.saveReduceAnimations(enabled)
        }
    }

    fun setLargerText(enabled: Boolean) {
        viewModelScope.launch {
            themePreferenceManager.saveLargerText(enabled)
        }
    }

    fun setImproveTouchTargets(enabled: Boolean) {
        viewModelScope.launch {
            themePreferenceManager.saveImproveTouchTargets(enabled)
        }
    }
}
