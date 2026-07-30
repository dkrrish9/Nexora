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
    val errorMessage: String? = null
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
}
