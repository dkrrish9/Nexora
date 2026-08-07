package com.example.nexora.features.notifications.presentation.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.example.nexora.features.notifications.domain.model.Notification
import com.example.nexora.features.notifications.domain.repository.NotificationsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotificationsUiState(
    val notifications: List<Notification> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isSelectionMode: Boolean = false,
    val selectedIds: Set<String> = emptySet(),
    val showDeleteDialog: Boolean = false
)

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val repository: NotificationsRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    private val _selectedCategory = MutableStateFlow<com.example.nexora.features.notifications.domain.model.NotificationCategory?>(null)
    val selectedCategory: StateFlow<com.example.nexora.features.notifications.domain.model.NotificationCategory?> = _selectedCategory.asStateFlow()

    init {
        observeNotifications()
    }

    fun setCategory(category: com.example.nexora.features.notifications.domain.model.NotificationCategory?) {
        _selectedCategory.value = category
    }

    private fun observeNotifications() {
        val currentUid = auth.currentUser?.uid ?: ""
        if (currentUid.isBlank()) {
            _uiState.update { it.copy(isLoading = false) }
            return
        }

        repository.observeNotifications(currentUid)
            .catch { e -> android.util.Log.e("NotificationsVM", "Failed", e) }
            .combine(_selectedCategory) { list, category ->
                val filteredList = if (category == null) list else list.filter { it.category == category }
                filteredList.sortedByDescending { if (it.createdAt > 0) it.createdAt else it.timestamp }
            }
            .onStart { _uiState.update { it.copy(isLoading = true) } }
            .onEach { list ->
                _uiState.update {
                    it.copy(
                        notifications = list,
                        isLoading = false
                    )
                }
            }
            .catch { e ->
                _uiState.update { it.copy(errorMessage = e.message, isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            val currentUid = auth.currentUser?.uid ?: return@launch
            repository.markAsRead(currentUid, notificationId)
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            val currentUid = auth.currentUser?.uid ?: return@launch
            repository.markAllAsRead(currentUid)
        }
    }

    // --- Multi-Selection & Delete Dialog ---
    fun toggleSelectionMode(initialSelectedId: String? = null) {
        _uiState.update { state ->
            val nextMode = !state.isSelectionMode
            val nextSelected = if (nextMode && initialSelectedId != null) setOf(initialSelectedId) else emptySet()
            state.copy(isSelectionMode = nextMode, selectedIds = nextSelected)
        }
    }

    fun toggleSelectNotification(id: String) {
        _uiState.update { state ->
            val newSet = state.selectedIds.toMutableSet()
            if (newSet.contains(id)) newSet.remove(id) else newSet.add(id)
            val isStillSelecting = newSet.isNotEmpty()
            state.copy(selectedIds = newSet, isSelectionMode = isStillSelecting)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(isSelectionMode = false, selectedIds = emptySet(), showDeleteDialog = false) }
    }

    fun setShowDeleteDialog(show: Boolean) {
        _uiState.update { it.copy(showDeleteDialog = show) }
    }

    fun markSelectedAsRead() {
        viewModelScope.launch {
            val currentUid = auth.currentUser?.uid ?: return@launch
            val ids = _uiState.value.selectedIds
            ids.forEach { id ->
                repository.markAsRead(currentUid, id)
            }
            clearSelection()
        }
    }

    fun deleteSelectedNotifications() {
        viewModelScope.launch {
            val currentUid = auth.currentUser?.uid ?: return@launch
            val ids = _uiState.value.selectedIds
            ids.forEach { id ->
                repository.deleteNotification(currentUid, id)
            }
            clearSelection()
        }
    }
}
