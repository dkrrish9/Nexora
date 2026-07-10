package com.example.nexora.features.mess.presentation.student.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.mess.domain.model.Announcement
import com.example.nexora.features.mess.domain.model.DayOfWeek
import com.example.nexora.features.mess.domain.model.Meal
import com.example.nexora.features.mess.domain.usecase.ObserveAnnouncementsUseCase
import com.example.nexora.features.mess.domain.usecase.ObserveTodayMenuUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class MessDashboardUiState(
    val isLoading: Boolean = true,
    val todayMeals: List<Meal> = emptyList(),
    val announcements: List<Announcement> = emptyList(),
    val timings: List<com.example.nexora.features.mess.domain.model.MessTiming> = emptyList(),
    val error: String? = null,
    val isCommitteeMember: Boolean = false
)

@HiltViewModel
class MessDashboardViewModel @Inject constructor(
    private val observeTodayMenuUseCase: ObserveTodayMenuUseCase,
    private val observeAnnouncementsUseCase: ObserveAnnouncementsUseCase,
    private val observeTimingsUseCase: com.example.nexora.features.mess.domain.usecase.ObserveTimingsUseCase,
    private val userRepository: com.example.nexora.data.repository.UserRepository,
    private val authRepository: com.example.nexora.data.repository.AuthRepository,
    private val permissionManager: com.example.nexora.core.security.PermissionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MessDashboardUiState())
    val uiState: StateFlow<MessDashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            val calendar = Calendar.getInstance()
            val dayOfWeek = when (calendar.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> DayOfWeek.MONDAY
                Calendar.TUESDAY -> DayOfWeek.TUESDAY
                Calendar.WEDNESDAY -> DayOfWeek.WEDNESDAY
                Calendar.THURSDAY -> DayOfWeek.THURSDAY
                Calendar.FRIDAY -> DayOfWeek.FRIDAY
                Calendar.SATURDAY -> DayOfWeek.SATURDAY
                Calendar.SUNDAY -> DayOfWeek.SUNDAY
                else -> DayOfWeek.MONDAY
            }
            
            // Observe Today's Menu
            launch {
                observeTodayMenuUseCase(dayOfWeek).collect { meals ->
                    _uiState.update { it.copy(todayMeals = meals, isLoading = false) }
                }
            }
            
            // Observe Announcements
            launch {
                observeAnnouncementsUseCase().collect { items ->
                    _uiState.update { it.copy(announcements = items) }
                }
            }
            
            // Observe Timings
            launch {
                observeTimingsUseCase().collect { items ->
                    _uiState.update { it.copy(timings = items) }
                }
            }
            
            // Check roles
            launch {
                val uid = authRepository.getCurrentUser()?.uid
                if (uid != null) {
                    val user = userRepository.getUser(uid)
                    _uiState.update { it.copy(isCommitteeMember = permissionManager.isMessCommittee(user)) }
                }
            }
        }
    }
}
