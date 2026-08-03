package com.example.nexora.core.sync

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.nexora.data.local.PendingSyncDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SyncViewModel @Inject constructor(
    private val syncStatusManager: SyncStatusManager,
    private val pendingSyncDao: PendingSyncDao
) : ViewModel() {

    val isOnline = syncStatusManager.isOnline.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    val syncState = syncStatusManager.syncState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SyncState.IDLE
    )

    val lastSyncTime = syncStatusManager.lastSyncTime.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0L
    )

    val pendingCount = pendingSyncDao.getPendingActionsCountFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val pendingActions = pendingSyncDao.observePendingActions().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun triggerSync(context: Context) {
        try {
            val workManager = WorkManager.getInstance(context)
            val oneTimeRequest = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            workManager.enqueue(oneTimeRequest)
            Log.d("SyncViewModel", "Manual sync enqueued successfully")
        } catch (e: Exception) {
            Log.e("SyncViewModel", "Failed to enqueue manual sync", e)
        }
    }
}
