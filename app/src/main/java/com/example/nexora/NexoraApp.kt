package com.example.nexora

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.nexora.features.notifications.data.worker.NotificationWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class NexoraApp : Application(), Configuration.Provider {
    
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var networkMonitor: com.example.nexora.core.network.NetworkMonitor

    private val applicationScope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Default
    )

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        setupNotificationWorker()
        setupTimetableSyncWorker()
        setupIntelligentSync()
    }

    private fun setupIntelligentSync() {
        val workManager = WorkManager.getInstance(this)

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        val periodicRequest = PeriodicWorkRequestBuilder<com.example.nexora.core.sync.SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        workManager.enqueueUniquePeriodicWork(
            "SyncWorkerPeriodic",
            ExistingPeriodicWorkPolicy.UPDATE,
            periodicRequest
        )

        // Trigger immediate sync on network reconnection
        applicationScope.launch {
            networkMonitor.isOnline.collect { isOnline ->
                if (isOnline) {
                    val oneTimeRequest = androidx.work.OneTimeWorkRequestBuilder<com.example.nexora.core.sync.SyncWorker>()
                        .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                        .build()
                    workManager.enqueue(oneTimeRequest)
                }
            }
        }
    }

    private fun setupNotificationWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val workRequest = PeriodicWorkRequestBuilder<NotificationWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "NotificationWorker",
            ExistingPeriodicWorkPolicy.UPDATE, // Uses UPDATE instead of KEEP so it recovers from FAILED state
            workRequest
        )
    }

    private fun setupTimetableSyncWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        // Sync timetable and schedule alarms every 15 minutes (Android's minimum limit)
        val workRequest = PeriodicWorkRequestBuilder<com.example.nexora.features.academics.data.worker.BackgroundSyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "BackgroundSyncWorker",
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
        
        // Also trigger an immediate sync since the app just started
        val immediateRequest = androidx.work.OneTimeWorkRequestBuilder<com.example.nexora.features.academics.data.worker.BackgroundSyncWorker>()
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(this).enqueueUniqueWork(
            "ImmediateBackgroundSyncWorker",
            androidx.work.ExistingWorkPolicy.KEEP,
            immediateRequest
        )
    }
}
