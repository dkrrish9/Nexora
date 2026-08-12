package com.example.nexora.features.dashboard.presentation.developer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.data.model.User
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.notifications.domain.model.Notification
import com.example.nexora.features.notifications.domain.model.NotificationType
import com.example.nexora.features.notifications.domain.model.TargetType
import com.example.nexora.features.notifications.domain.repository.NotificationsRepository
import com.example.nexora.features.dashboard.domain.model.AppFeedback
import com.example.nexora.features.dashboard.domain.repository.FeedbackRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class DeveloperDashboardUiState(
    val users: List<User> = emptyList(),
    val userMap: Map<String, User> = emptyMap(),
    val pendingRequestsUsers: List<User> = emptyList(),
    val allRoleRequests: List<com.example.nexora.features.dashboard.domain.model.RoleRequest> = emptyList(),
    val bugReports: List<AppFeedback> = emptyList(),
    val appReviews: List<AppFeedback> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class DeveloperDashboardViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val notificationsRepository: NotificationsRepository,
    private val feedbackRepository: FeedbackRepository,
    private val profileRepository: com.example.nexora.features.dashboard.domain.repository.ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeveloperDashboardUiState())
    val uiState: StateFlow<DeveloperDashboardUiState> = _uiState.asStateFlow()

    init {
        loadUsers()
        loadFeedback()
        observeRoleRequests()
    }

    private fun observeRoleRequests() {
        viewModelScope.launch {
            profileRepository.observeAllRoleRequests().collect { requests ->
                _uiState.update { it.copy(allRoleRequests = requests) }
            }
        }
    }

    private fun loadFeedback() {
        viewModelScope.launch {
            feedbackRepository.getBugReports().collect { bugs ->
                _uiState.update { it.copy(bugReports = bugs) }
            }
        }
        viewModelScope.launch {
            feedbackRepository.getAppReviews().collect { reviews ->
                _uiState.update { it.copy(appReviews = reviews) }
            }
        }
    }

    private fun loadUsers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val allUsers = userRepository.getAllUsers()
                val map = allUsers.associateBy { it.uid }
                val pending = allUsers.filter { it.pendingRoleRequests.isNotEmpty() }
                _uiState.update { 
                    it.copy(
                        users = allUsers,
                        userMap = map,
                        pendingRequestsUsers = pending,
                        isLoading = false
                    ) 
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun approveRoleRequest(request: com.example.nexora.features.dashboard.domain.model.RoleRequest) {
        if (request.status != com.example.nexora.features.dashboard.domain.model.RoleRequestStatus.PENDING) {
            _uiState.update { it.copy(error = "Request is no longer pending.") }
            return
        }
        viewModelScope.launch {
            val res = profileRepository.updateRoleRequestStatus(request.id, com.example.nexora.features.dashboard.domain.model.RoleRequestStatus.APPROVED, reviewerUid = "Developer")
            if (res.isSuccess) {
                // Send Notification
                notificationsRepository.sendNotification(
                    Notification(
                        id = UUID.randomUUID().toString(),
                        recipientId = request.userId,
                        title = "System",
                        message = "Your request for the role '${request.requestedRole}' has been approved by the Developer.",
                        category = com.example.nexora.features.notifications.domain.model.NotificationCategory.SYSTEM,
                        deliveryType = com.example.nexora.features.notifications.domain.model.DeliveryType.IN_APP,
                        targetId = request.userId,
                        targetType = TargetType.SYSTEM,
                        sender = com.example.nexora.features.notifications.domain.model.NotificationSender(id = "SYSTEM", name = "System"),
                        senderIds = listOf("SYSTEM"),
                        senderNames = listOf("System"),
                        type = NotificationType.SYSTEM
                    )
                )
                loadUsers()
            } else {
                _uiState.update { it.copy(error = res.exceptionOrNull()?.message ?: "Failed to approve request.") }
            }
        }
    }

    fun rejectRoleRequest(request: com.example.nexora.features.dashboard.domain.model.RoleRequest) {
        if (request.status != com.example.nexora.features.dashboard.domain.model.RoleRequestStatus.PENDING) {
            _uiState.update { it.copy(error = "Request is no longer pending.") }
            return
        }
        viewModelScope.launch {
            val res = profileRepository.updateRoleRequestStatus(request.id, com.example.nexora.features.dashboard.domain.model.RoleRequestStatus.REJECTED, reviewerUid = "Developer")
            if (res.isSuccess) {
                // Send Notification
                notificationsRepository.sendNotification(
                    Notification(
                        id = UUID.randomUUID().toString(),
                        recipientId = request.userId,
                        title = "System",
                        message = "Your request for the role '${request.requestedRole}' has been rejected.",
                        category = com.example.nexora.features.notifications.domain.model.NotificationCategory.SYSTEM,
                        deliveryType = com.example.nexora.features.notifications.domain.model.DeliveryType.IN_APP,
                        targetId = request.userId,
                        targetType = TargetType.SYSTEM,
                        sender = com.example.nexora.features.notifications.domain.model.NotificationSender(id = "SYSTEM", name = "System"),
                        senderIds = listOf("SYSTEM"),
                        senderNames = listOf("System"),
                        type = NotificationType.SYSTEM
                    )
                )
                loadUsers()
            } else {
                _uiState.update { it.copy(error = res.exceptionOrNull()?.message ?: "Failed to reject request.") }
            }
        }
    }



    fun assignManualRoles(user: User, roles: List<String>) {
        viewModelScope.launch {
            if (user.roles == roles) return@launch
            
            try {
                userRepository.updateUserRolesAndRequests(user.uid, roles, user.pendingRoleRequests)
                
                // Send Notification
                notificationsRepository.sendNotification(
                    Notification(
                        id = UUID.randomUUID().toString(),
                        recipientId = user.uid,
                        title = "System",
                        message = "Your roles have been updated by the Developer.",
                        category = com.example.nexora.features.notifications.domain.model.NotificationCategory.SYSTEM,
                        deliveryType = com.example.nexora.features.notifications.domain.model.DeliveryType.IN_APP,
                        targetId = user.uid,
                        targetType = TargetType.SYSTEM,
                        sender = com.example.nexora.features.notifications.domain.model.NotificationSender(id = "SYSTEM", name = "System"),
                        // Legacy fields
                        senderIds = listOf("SYSTEM"),
                        senderNames = listOf("System"),
                        type = NotificationType.SYSTEM
                    )
                )
                
                // Reload
                loadUsers()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun updateFeedbackStatus(feedbackId: String, status: String) {
        viewModelScope.launch {
            feedbackRepository.updateFeedbackStatus(feedbackId, status)
        }
    }

    fun deleteFeedback(feedbackId: String) {
        viewModelScope.launch {
            feedbackRepository.deleteFeedback(feedbackId)
        }
    }
}
