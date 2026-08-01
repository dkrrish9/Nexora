package com.example.nexora.features.mess.presentation.committee

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.dashboard.domain.model.RoleRequest
import com.example.nexora.features.dashboard.domain.model.RoleRequestStatus
import com.example.nexora.features.dashboard.domain.repository.ProfileRepository
import com.example.nexora.features.notifications.domain.model.Notification
import com.example.nexora.features.notifications.domain.model.NotificationType
import com.example.nexora.features.notifications.domain.model.TargetType
import com.example.nexora.features.notifications.domain.repository.NotificationsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class MessRoleRequestsUiState(
    val requests: List<RoleRequest> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class MessRoleRequestsViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val notificationsRepository: NotificationsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MessRoleRequestsUiState())
    val uiState: StateFlow<MessRoleRequestsUiState> = _uiState.asStateFlow()

    init {
        loadRequests()
    }

    fun loadRequests() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            profileRepository.getAllRoleRequests().onSuccess { allRequests ->
                val filtered = allRequests.filter { 
                    (it.requestedRole.equals("Mess Committee", ignoreCase = true) || 
                     it.requestedRole.equals("MessCommittee", ignoreCase = true)) &&
                    it.status == RoleRequestStatus.PENDING
                }
                _uiState.update { it.copy(requests = filtered, isLoading = false) }
            }.onFailure { e ->
                _uiState.update { it.copy(error = e.localizedMessage, isLoading = false) }
            }
        }
    }

    fun approveRequest(request: RoleRequest) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            profileRepository.updateRoleRequestStatus(request.id, RoleRequestStatus.APPROVED).onSuccess {
                // Send Notification
                notificationsRepository.sendNotification(
                    Notification(
                        id = UUID.randomUUID().toString(),
                        recipientId = request.userId,
                        title = "Mess Committee Approval",
                        message = "Your request for the role '${request.requestedRole}' has been approved by the Mess Committee.",
                        category = com.example.nexora.features.notifications.domain.model.NotificationCategory.SYSTEM,
                        deliveryType = com.example.nexora.features.notifications.domain.model.DeliveryType.IN_APP,
                        targetId = request.userId,
                        targetType = TargetType.SYSTEM,
                        sender = com.example.nexora.features.notifications.domain.model.NotificationSender(id = "MESS_COMMITTEE", name = "Mess Committee"),
                        senderIds = listOf("MESS_COMMITTEE"),
                        senderNames = listOf("Mess Committee"),
                        type = NotificationType.SYSTEM
                    )
                )
                _uiState.update { it.copy(successMessage = "Request approved successfully!") }
                loadRequests()
            }.onFailure { e ->
                _uiState.update { it.copy(error = e.localizedMessage, isLoading = false) }
            }
        }
    }

    fun rejectRequest(request: RoleRequest) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            profileRepository.updateRoleRequestStatus(request.id, RoleRequestStatus.REJECTED).onSuccess {
                // Send Notification
                notificationsRepository.sendNotification(
                    Notification(
                        id = UUID.randomUUID().toString(),
                        recipientId = request.userId,
                        title = "Mess Committee Rejection",
                        message = "Your request for the role '${request.requestedRole}' has been rejected.",
                        category = com.example.nexora.features.notifications.domain.model.NotificationCategory.SYSTEM,
                        deliveryType = com.example.nexora.features.notifications.domain.model.DeliveryType.IN_APP,
                        targetId = request.userId,
                        targetType = TargetType.SYSTEM,
                        sender = com.example.nexora.features.notifications.domain.model.NotificationSender(id = "MESS_COMMITTEE", name = "Mess Committee"),
                        senderIds = listOf("MESS_COMMITTEE"),
                        senderNames = listOf("Mess Committee"),
                        type = NotificationType.SYSTEM
                    )
                )
                _uiState.update { it.copy(successMessage = "Request rejected.") }
                loadRequests()
            }.onFailure { e ->
                _uiState.update { it.copy(error = e.localizedMessage, isLoading = false) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }
}
