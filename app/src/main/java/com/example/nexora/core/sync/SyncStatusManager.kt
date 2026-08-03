package com.example.nexora.core.sync

import com.example.nexora.core.network.NetworkMonitor
import com.example.nexora.core.theme.ThemePreferenceManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

enum class SyncState {
    IDLE,
    SYNCING,
    SUCCESS,
    FAILED
}

@Singleton
class SyncStatusManager @Inject constructor(
    private val networkMonitor: NetworkMonitor,
    private val preferenceManager: ThemePreferenceManager
) {
    private val _syncState = MutableStateFlow(SyncState.IDLE)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    val isOnline: Flow<Boolean> = networkMonitor.isOnline

    val lastSyncTime: Flow<Long> = preferenceManager.lastSyncTime

    suspend fun setSyncState(state: SyncState) {
        _syncState.value = state
        if (state == SyncState.SUCCESS) {
            preferenceManager.saveLastSyncTime(System.currentTimeMillis())
        }
    }
}
