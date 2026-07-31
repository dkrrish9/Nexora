package com.example.nexora.features.dashboard.presentation.home

import kotlinx.collections.immutable.toImmutableList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.dashboard.domain.usecase.GetDashboardDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import com.example.nexora.features.events.domain.repository.EventsRepository
import com.google.firebase.auth.FirebaseAuth
import com.example.nexora.features.notifications.domain.repository.NotificationsRepository
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getDashboardDataUseCase: GetDashboardDataUseCase,
    private val userRepository: UserRepository,
    private val auth: FirebaseAuth,
    private val academicsRepository: AcademicsRepository,
    private val eventsRepository: EventsRepository,
    private val notificationsRepository: NotificationsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isError = false) }
            val result = getDashboardDataUseCase()
            result.onSuccess { data ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        greeting = data.greeting,
                        classes = data.classes.toImmutableList(),
                        assignments = data.assignments.toImmutableList(),
                        attendance = data.attendance,
                        messMenu = data.messMenu,
                        events = data.events.toImmutableList(),
                        weather = data.weather,
                        announcements = data.announcements.toImmutableList()
                    )
                }
                
                // Check if user is developer and compute badge
                val uid = auth.currentUser?.uid
                if (uid != null) {
                    val user = userRepository.getUser(uid)
                    if (user != null) {
                        if (user.roles.contains("Developer")) {
                            _uiState.update { it.copy(isDeveloper = true) }
                        }
                        
                        // Check for important items today (Exam, Assignment deadline, Important Event)
                        val startOfToday = getStartOfDay(System.currentTimeMillis())
                        val endOfToday = startOfToday + 24 * 60 * 60 * 1000L - 1L
                        
                        var hasBadge = false
                        try {
                            val assignments = academicsRepository.observeAssignments(user.branch, user.semester).first()
                            val exams = academicsRepository.observeExamSchedules(user.branch, user.semester).first()
                            val events = eventsRepository.observeEvents().first()
                            
                            val hasAssignmentToday = assignments.any { it.dueDate in startOfToday..endOfToday }
                            val hasExamToday = exams.any { it.date in startOfToday..endOfToday }
                            val hasEventToday = events.any {
                                val parsed = try {
                                    java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).parse(it.date)?.time ?: 0L
                                } catch(e: Exception) { 0L }
                                parsed in startOfToday..endOfToday
                            }
                            
                            hasBadge = hasAssignmentToday || hasExamToday || hasEventToday
                        } catch (e: Exception) {
                            // ignore
                        }
                        
                        
                        _uiState.update { it.copy(hasImportantBadge = hasBadge) }
                        
                        viewModelScope.launch {
                            notificationsRepository.observeUnreadCount(uid).collect { unreadCount ->
                                _uiState.update { it.copy(unreadNotificationsCount = unreadCount) }
                            }
                        }
                    }
                }
            }.onFailure {
                _uiState.update { it.copy(isLoading = false, isError = true) }
            }
        }
    }

    private fun getStartOfDay(timeMillis: Long): Long {
        val calendar = java.util.Calendar.getInstance().apply {
            timeInMillis = timeMillis
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }
}
