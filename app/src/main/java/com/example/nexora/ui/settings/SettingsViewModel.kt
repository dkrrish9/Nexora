package com.example.nexora.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.core.theme.ThemeMode
import com.example.nexora.core.theme.ThemePreferenceManager
import com.example.nexora.core.widget.WidgetPreferenceManager
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.data.local.NexoraDatabase
import com.example.nexora.features.resources.data.local.ResourceDao
import com.example.nexora.features.resources.data.local.DownloadEntity
import com.example.nexora.features.dashboard.domain.model.AppFeedback
import com.example.nexora.features.dashboard.domain.model.FeedbackType
import com.example.nexora.features.dashboard.domain.model.PrivacySettings
import com.example.nexora.features.dashboard.domain.model.NotificationPreferences
import com.example.nexora.features.dashboard.domain.repository.ProfileRepository
import com.example.nexora.features.dashboard.domain.repository.FeedbackRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

data class DownloadedFileItem(
    val resourceId: String,
    val fileName: String,
    val fileSize: Long,
    val downloadDate: Long,
    val sourceModule: String,
    val localFilePath: String?,
    val existsOnDisk: Boolean,
    val downloadProgress: Int,
    val status: String
)

data class StorageStats(
    val downloadsSize: Long = 0L,
    val cacheSize: Long = 0L,
    val tempFilesSize: Long = 0L,
    val databaseSize: Long = 0L,
    val cloudSyncStatus: String = "Synced"
)

sealed class SettingsSubScreen {
    object Appearance : SettingsSubScreen()
    object Language : SettingsSubScreen()
    object Downloads : SettingsSubScreen()
    object Privacy : SettingsSubScreen()
    object Notifications : SettingsSubScreen()
    object Account : SettingsSubScreen()
    object Storage : SettingsSubScreen()
    object Accessibility : SettingsSubScreen()
    object About : SettingsSubScreen()
    object SyncDashboard : SettingsSubScreen()
    object Widgets : SettingsSubScreen()
    object DeveloperDashboard : SettingsSubScreen()
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val themePreferenceManager: ThemePreferenceManager,
    private val resourceDao: ResourceDao,
    private val profileRepository: ProfileRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val feedbackRepository: FeedbackRepository,
    private val database: NexoraDatabase,
    val widgetPreferenceManager: WidgetPreferenceManager,
    @ApplicationContext private val context: Context
) : ViewModel() {
    // --- Role Check ---
    private val _isDeveloper = MutableStateFlow(false)
    val isDeveloper: StateFlow<Boolean> = _isDeveloper.asStateFlow()

    // --- Widget Preferences ---
    val widgetAutoRefresh: StateFlow<Boolean> = widgetPreferenceManager.autoRefresh
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val widgetRefreshFrequency: StateFlow<Int> = widgetPreferenceManager.refreshFrequency
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 30)

    val widgetAppearance: StateFlow<String> = widgetPreferenceManager.appearance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "SYSTEM")

    val widgetDynamicColors: StateFlow<Boolean> = widgetPreferenceManager.dynamicColors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val widgetTransparentBg: StateFlow<Boolean> = widgetPreferenceManager.transparentBackground
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setWidgetAutoRefresh(enabled: Boolean) {
        viewModelScope.launch { widgetPreferenceManager.setAutoRefresh(enabled) }
    }

    fun setWidgetRefreshFrequency(minutes: Int) {
        viewModelScope.launch { widgetPreferenceManager.setRefreshFrequency(minutes) }
    }

    fun setWidgetAppearance(appearance: String) {
        viewModelScope.launch { widgetPreferenceManager.setAppearance(appearance) }
    }

    fun setWidgetDynamicColors(enabled: Boolean) {
        viewModelScope.launch { widgetPreferenceManager.setDynamicColors(enabled) }
    }

    fun setWidgetTransparentBg(enabled: Boolean) {
        viewModelScope.launch { widgetPreferenceManager.setTransparentBackground(enabled) }
    }

    // --- Search Queries & Search State ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    // --- Active Subscreen ---
    private val _currentSubScreen = MutableStateFlow<SettingsSubScreen?>(null)
    val currentSubScreen = _currentSubScreen.asStateFlow()

    // --- Privacy & Notification Flows ---
    val privacySettings: StateFlow<PrivacySettings> = flow {
        val currentUid = authRepository.getCurrentUser()?.uid ?: ""
        if (currentUid.isNotBlank()) {
            emitAll(profileRepository.observePrivacySettings(currentUid))
        } else {
            emit(PrivacySettings())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PrivacySettings())

    val notificationPreferences: StateFlow<NotificationPreferences> = flow {
        val currentUid = authRepository.getCurrentUser()?.uid ?: ""
        if (currentUid.isNotBlank()) {
            emitAll(profileRepository.observeNotificationPreferences(currentUid))
        } else {
            emit(NotificationPreferences())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NotificationPreferences())

    // --- User Info for Account Screen ---
    val currentUserEmail: String = authRepository.getCurrentUser()?.email ?: "N/A"
    val accountCreatedDate: Long = authRepository.getCurrentUser()?.metadata?.creationTimestamp ?: 0L
    val lastLoginDate: Long = authRepository.getCurrentUser()?.metadata?.lastSignInTimestamp ?: 0L
    val currentDeviceName: String = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}"

    // --- Downloads Sorting & Search ---
    private val _downloadSearchQuery = MutableStateFlow("")
    val downloadSearchQuery = _downloadSearchQuery.asStateFlow()

    private val _downloadSortOption = MutableStateFlow("Newest")
    val downloadSortOption = _downloadSortOption.asStateFlow()

    val downloads: StateFlow<List<DownloadedFileItem>> = combine(
        resourceDao.observeDownloads(),
        resourceDao.observeAllResources(),
        _downloadSearchQuery,
        _downloadSortOption
    ) { downloads, resources, query, sort ->
        val resourceMap = resources.associateBy { it.resourceId }
        val mappedList = downloads.map { download ->
            val resource = resourceMap[download.resourceId]
            val file = download.localFilePath?.let { File(it) }
            val fileExists = file?.exists() == true
            
            DownloadedFileItem(
                resourceId = download.resourceId,
                fileName = resource?.title ?: file?.name ?: "Unknown File",
                fileSize = if (fileExists) file?.length() ?: 0L else resource?.fileSize ?: 0L,
                downloadDate = download.downloadedAt,
                sourceModule = when (resource?.resourceType) {
                    "PREVIOUS_YEAR_PAPERS" -> "Exam Papers"
                    "NOTES", "BOOKS", "LAB_MANUALS", "PPT" -> "Academics"
                    else -> "Resources"
                },
                localFilePath = download.localFilePath,
                existsOnDisk = fileExists,
                downloadProgress = download.downloadProgress,
                status = download.status
            )
        }

        // Apply Search Filter
        val filtered = if (query.isNotBlank()) {
            mappedList.filter { it.fileName.contains(query, ignoreCase = true) || it.sourceModule.contains(query, ignoreCase = true) }
        } else {
            mappedList
        }

        // Apply Sorting
        when (sort) {
            "Newest" -> filtered.sortedByDescending { it.downloadDate }
            "Oldest" -> filtered.sortedBy { it.downloadDate }
            "Largest" -> filtered.sortedByDescending { it.fileSize }
            "Module" -> filtered.sortedBy { it.sourceModule }
            else -> filtered
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Storage Stats ---
    private val _storageStats = MutableStateFlow(StorageStats())
    val storageStats = _storageStats.asStateFlow()

    init {
        calculateStorageStats()
        // Force refresh user from Firestore and keep isDeveloper updated
        viewModelScope.launch {
            val uid = authRepository.getCurrentUser()?.uid
            if (uid != null) {
                // Observe local Room DB for real-time changes independently
                launch {
                    userRepository.observeUser(uid).collect { user ->
                        val hasRole = user?.roles?.any { 
                            it.trim().equals("Developer", ignoreCase = true) || 
                            it.trim().equals("super_admin", ignoreCase = true) 
                        } == true
                        if (hasRole) _isDeveloper.value = true
                    }
                }
                
                // Direct Firestore fallback (guaranteed to work)
                com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    .collection("users").document(uid).get()
                    .addOnSuccessListener { doc ->
                        val roles = doc.get("roles") as? List<*>
                        if (roles?.any { it.toString().trim().equals("Developer", ignoreCase = true) } == true) {
                            _isDeveloper.value = true
                        }
                    }
                
                // Sync with local DB in background
                userRepository.getUser(uid)
            }
        }
    }

    fun navigateToSubScreen(screen: SettingsSubScreen?) {
        _currentSubScreen.value = screen
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setDownloadSearchQuery(query: String) {
        _downloadSearchQuery.value = query
    }

    fun setDownloadSortOption(option: String) {
        _downloadSortOption.value = option
    }

    // --- Accessibility triggers ---
    fun updateHighContrast(enabled: Boolean) {
        viewModelScope.launch { themePreferenceManager.saveHighContrast(enabled) }
    }

    fun updateReduceAnimations(enabled: Boolean) {
        viewModelScope.launch { themePreferenceManager.saveReduceAnimations(enabled) }
    }

    fun updateLargerText(enabled: Boolean) {
        viewModelScope.launch { themePreferenceManager.saveLargerText(enabled) }
    }

    fun updateImproveTouchTargets(enabled: Boolean) {
        viewModelScope.launch { themePreferenceManager.saveImproveTouchTargets(enabled) }
    }

    // --- Privacy Preference Updates (Cloud Sync) ---
    fun updatePrivacySettings(settings: PrivacySettings) {
        viewModelScope.launch {
            profileRepository.updatePrivacySettings(settings)
        }
    }

    // --- Notification Preference Updates (Cloud Sync) ---
    fun updateNotificationPreferences(preferences: NotificationPreferences) {
        viewModelScope.launch {
            profileRepository.updateNotificationPreferences(preferences)
        }
    }

    // --- Storage Diagnostics & Calculations ---
    fun calculateStorageStats() {
        viewModelScope.launch(Dispatchers.IO) {
            // Downloads total size
            val dbDownloads = resourceDao.observeDownloads().firstOrNull() ?: emptyList()
            var downloadsSize = 0L
            dbDownloads.forEach { download ->
                download.localFilePath?.let { path ->
                    val file = File(path)
                    if (file.exists()) {
                        downloadsSize += file.length()
                    }
                }
            }

            // Cache size
            val cacheSize = getDirSize(context.cacheDir)

            // Temp files size
            val tempDir = context.externalCacheDir
            val tempSize = if (tempDir != null) getDirSize(tempDir) else 0L

            // Database file size
            val dbFile = context.getDatabasePath("nexora_db")
            val dbSize = if (dbFile.exists()) dbFile.length() else 0L

            _storageStats.value = StorageStats(
                downloadsSize = downloadsSize,
                cacheSize = cacheSize,
                tempFilesSize = tempSize,
                databaseSize = dbSize,
                cloudSyncStatus = "Synced"
            )
        }
    }

    private fun getDirSize(dir: File): Long {
        var size = 0L
        val files = dir.listFiles()
        if (files != null) {
            for (file in files) {
                size += if (file.isDirectory) {
                    getDirSize(file)
                } else {
                    file.length()
                }
            }
        }
        return size
    }

    // --- Actions ---
    fun clearAppCache() {
        viewModelScope.launch(Dispatchers.IO) {
            deleteFolderContents(context.cacheDir)
            calculateStorageStats()
        }
    }

    fun removeTemporaryFiles() {
        viewModelScope.launch(Dispatchers.IO) {
            context.externalCacheDir?.let { deleteFolderContents(it) }
            calculateStorageStats()
        }
    }

    fun optimizeAppStorage() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                database.openHelper.writableDatabase.execSQL("VACUUM")
            } catch (e: Exception) {
                // Ignore vacuum errors
            }
            calculateStorageStats()
        }
    }

    private fun deleteFolderContents(dir: File) {
        val files = dir.listFiles()
        if (files != null) {
            for (file in files) {
                if (file.isDirectory) {
                    deleteFolderContents(file)
                }
                file.delete()
            }
        }
    }

    // --- Downloads Actions ---
    fun deleteDownload(resourceId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val download = resourceDao.getDownload(resourceId)
            if (download != null) {
                download.localFilePath?.let { path ->
                    val file = File(path)
                    if (file.exists()) {
                        file.delete()
                    }
                }
                resourceDao.deleteDownload(resourceId)
            }
            calculateStorageStats()
        }
    }

    fun deleteAllDownloads() {
        viewModelScope.launch(Dispatchers.IO) {
            val dbDownloads = resourceDao.observeDownloads().firstOrNull() ?: emptyList()
            dbDownloads.forEach { download ->
                download.localFilePath?.let { path ->
                    val file = File(path)
                    if (file.exists()) {
                        file.delete()
                    }
                }
                resourceDao.deleteDownload(download.resourceId)
            }
            calculateStorageStats()
        }
    }

    // --- Feedback ---
    fun submitBugReport(message: String) {
        viewModelScope.launch {
            val uid = authRepository.getCurrentUser()?.uid ?: return@launch
            val user = userRepository.getUser(uid)
            val feedback = AppFeedback(
                userId = uid,
                type = FeedbackType.BUG_REPORT,
                message = message,
                userEmail = user?.email ?: "",
                userName = user?.name ?: ""
            )
            feedbackRepository.submitFeedback(feedback)
        }
    }

    fun submitAppReview(rating: Int, review: String) {
        viewModelScope.launch {
            val uid = authRepository.getCurrentUser()?.uid ?: return@launch
            val user = userRepository.getUser(uid)
            val feedback = AppFeedback(
                userId = uid,
                type = FeedbackType.APP_REVIEW,
                message = review,
                rating = rating,
                userEmail = user?.email ?: "",
                userName = user?.name ?: ""
            )
            feedbackRepository.submitFeedback(feedback)
        }
    }

    fun logout() {
        authRepository.logout()
    }
}
