package com.example.nexora.core.theme

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "theme_preferences")

@Singleton
class ThemePreferenceManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val THEME_KEY = stringPreferencesKey("theme_mode")
    private val DYNAMIC_COLOR_KEY = booleanPreferencesKey("dynamic_color_enabled")
    private val FONT_SIZE_KEY = stringPreferencesKey("font_size")
    private val DISPLAY_DENSITY_KEY = stringPreferencesKey("display_density")
    private val LANGUAGE_KEY = stringPreferencesKey("language")
    private val HIGH_CONTRAST_KEY = booleanPreferencesKey("accessibility_high_contrast")
    private val REDUCE_ANIMATIONS_KEY = booleanPreferencesKey("accessibility_reduce_animations")
    private val LARGER_TEXT_KEY = booleanPreferencesKey("accessibility_larger_text")
    private val IMPROVE_TOUCH_TARGETS_KEY = booleanPreferencesKey("accessibility_improve_touch_targets")
    private val LAST_SYNC_TIME_KEY = longPreferencesKey("last_sync_time")

    val lastSyncTime: Flow<Long> = context.dataStore.data.map { preferences ->
        preferences[LAST_SYNC_TIME_KEY] ?: 0L
    }

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { preferences ->
        val themeString = preferences[THEME_KEY] ?: ThemeMode.SYSTEM.name
        try {
            ThemeMode.valueOf(themeString)
        } catch (e: IllegalArgumentException) {
            ThemeMode.SYSTEM
        }
    }

    val dynamicColorEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[DYNAMIC_COLOR_KEY] ?: true
    }

    val fontSize: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[FONT_SIZE_KEY] ?: "MEDIUM"
    }

    val displayDensity: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[DISPLAY_DENSITY_KEY] ?: "COMFORTABLE"
    }

    val language: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[LANGUAGE_KEY] ?: "en"
    }

    val highContrast: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[HIGH_CONTRAST_KEY] ?: false
    }

    val reduceAnimations: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[REDUCE_ANIMATIONS_KEY] ?: false
    }

    val largerText: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[LARGER_TEXT_KEY] ?: false
    }

    val improveTouchTargets: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IMPROVE_TOUCH_TARGETS_KEY] ?: false
    }

    suspend fun saveThemeMode(mode: ThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[THEME_KEY] = mode.name
        }
    }

    suspend fun saveDynamicColorEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DYNAMIC_COLOR_KEY] = enabled
        }
    }

    suspend fun saveFontSize(size: String) {
        context.dataStore.edit { preferences ->
            preferences[FONT_SIZE_KEY] = size
        }
    }

    suspend fun saveDisplayDensity(density: String) {
        context.dataStore.edit { preferences ->
            preferences[DISPLAY_DENSITY_KEY] = density
        }
    }

    suspend fun saveLanguage(lang: String) {
        context.dataStore.edit { preferences ->
            preferences[LANGUAGE_KEY] = lang
        }
    }

    suspend fun saveHighContrast(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[HIGH_CONTRAST_KEY] = enabled
        }
    }

    suspend fun saveReduceAnimations(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[REDUCE_ANIMATIONS_KEY] = enabled
        }
    }

    suspend fun saveLargerText(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[LARGER_TEXT_KEY] = enabled
        }
    }

    suspend fun saveImproveTouchTargets(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IMPROVE_TOUCH_TARGETS_KEY] = enabled
        }
    }

    suspend fun saveLastSyncTime(time: Long) {
        context.dataStore.edit { preferences ->
            preferences[LAST_SYNC_TIME_KEY] = time
        }
    }
}
