package com.example.nexora.core.widget

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.widgetDataStore: DataStore<Preferences> by preferencesDataStore(name = "widget_preferences")

@Singleton
class WidgetPreferenceManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val AUTO_REFRESH_KEY = booleanPreferencesKey("widget_auto_refresh")
    private val REFRESH_FREQUENCY_KEY = intPreferencesKey("widget_refresh_frequency") // in minutes
    private val APPEARANCE_KEY = stringPreferencesKey("widget_appearance") // SYSTEM, LIGHT, DARK
    private val DYNAMIC_COLORS_KEY = booleanPreferencesKey("widget_dynamic_colors")
    private val TRANSPARENT_BG_KEY = booleanPreferencesKey("widget_transparent_background")

    val autoRefresh: Flow<Boolean> = context.widgetDataStore.data.map { prefs ->
        prefs[AUTO_REFRESH_KEY] ?: true
    }

    val refreshFrequency: Flow<Int> = context.widgetDataStore.data.map { prefs ->
        prefs[REFRESH_FREQUENCY_KEY] ?: 30
    }

    val appearance: Flow<String> = context.widgetDataStore.data.map { prefs ->
        prefs[APPEARANCE_KEY] ?: "SYSTEM"
    }

    val dynamicColors: Flow<Boolean> = context.widgetDataStore.data.map { prefs ->
        prefs[DYNAMIC_COLORS_KEY] ?: true
    }

    val transparentBackground: Flow<Boolean> = context.widgetDataStore.data.map { prefs ->
        prefs[TRANSPARENT_BG_KEY] ?: false
    }

    suspend fun setAutoRefresh(enabled: Boolean) {
        context.widgetDataStore.edit { prefs ->
            prefs[AUTO_REFRESH_KEY] = enabled
        }
    }

    suspend fun setRefreshFrequency(minutes: Int) {
        context.widgetDataStore.edit { prefs ->
            prefs[REFRESH_FREQUENCY_KEY] = minutes
        }
    }

    suspend fun setAppearance(appearance: String) {
        context.widgetDataStore.edit { prefs ->
            prefs[APPEARANCE_KEY] = appearance
        }
    }

    suspend fun setDynamicColors(enabled: Boolean) {
        context.widgetDataStore.edit { prefs ->
            prefs[DYNAMIC_COLORS_KEY] = enabled
        }
    }

    suspend fun setTransparentBackground(enabled: Boolean) {
        context.widgetDataStore.edit { prefs ->
            prefs[TRANSPARENT_BG_KEY] = enabled
        }
    }
}
