package com.example.nexora.features.dashboard.presentation.home

import kotlinx.collections.immutable.toImmutableList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.dashboard.domain.repository.DashboardRepository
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
import kotlinx.coroutines.flow.catch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val dashboardRepository: DashboardRepository,
    private val userRepository: UserRepository,
    private val auth: FirebaseAuth,
    private val academicsRepository: AcademicsRepository,
    private val eventsRepository: EventsRepository,
    private val notificationsRepository: NotificationsRepository,
    private val profileRepository: com.example.nexora.features.dashboard.domain.repository.ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            viewModelScope.launch {
                val user = userRepository.getUser(uid)
                val hasCRRole = user?.roles?.any { r ->
                    r.equals("CR", ignoreCase = true) ||
                    r.equals("Class Representative", ignoreCase = true) ||
                    r.equals("Developer", ignoreCase = true) ||
                    r.equals("Admin", ignoreCase = true)
                } == true

                _uiState.update {
                    it.copy(
                        isDeveloper = user?.roles?.contains("Developer") == true,
                        isCR = hasCRRole,
                        currentUserName = user?.name ?: "Class Representative"
                    )
                }

                if (user != null) {
                    // Check for important items today (Exam, Assignment deadline, Important Event)
                    val startOfToday = java.util.Calendar.getInstance().apply {
                        timeInMillis = System.currentTimeMillis()
                        set(java.util.Calendar.HOUR_OF_DAY, 0)
                        set(java.util.Calendar.MINUTE, 0)
                        set(java.util.Calendar.SECOND, 0)
                        set(java.util.Calendar.MILLISECOND, 0)
                    }.timeInMillis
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
                                java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).parse(it.startDate)?.time ?: 0L
                            } catch(e: Exception) { 0L }
                            parsed in startOfToday..endOfToday
                        }
                        
                        hasBadge = hasAssignmentToday || hasExamToday || hasEventToday
                    } catch (e: Exception) {
                        // ignore
                    }
                    _uiState.update { it.copy(hasImportantBadge = hasBadge) }
                }

                launch {
                    notificationsRepository.observeUnreadCount(uid)
                        .catch { e -> android.util.Log.e("HomeViewModel", "Failed to fetch unread count", e) }
                        .collect { count ->
                        _uiState.update { it.copy(unreadNotificationsCount = count) }
                    }
                }

                launch {
                    dashboardRepository.getGreeting()
                        .catch { emit("Good Morning, Student!") }
                        .collect { greeting ->
                            _uiState.update { it.copy(greeting = greeting) }
                        }
                }

                launch {
                    _uiState.update { it.copy(weather = WidgetState.Loading) }
                    dashboardRepository.observeWeather()
                        .catch { _uiState.update { state -> state.copy(weather = WidgetState.Error("Failed to load weather")) } }
                        .collect { data ->
                            _uiState.update { it.copy(weather = WidgetState.Success(data)) }
                        }
                }

                launch {
                    _uiState.update { it.copy(announcements = WidgetState.Loading) }
                    dashboardRepository.observeAnnouncements()
                        .catch { _uiState.update { state -> state.copy(announcements = WidgetState.Error("Failed to load announcements")) } }
                        .collect { data ->
                            val state = if (data.isEmpty()) WidgetState.Empty else WidgetState.Success(data.toImmutableList())
                            _uiState.update { it.copy(announcements = state) }
                        }
                }

                launch {
                    _uiState.update { it.copy(classes = WidgetState.Loading) }
                    dashboardRepository.observeTodayClasses()
                        .catch { _uiState.update { state -> state.copy(classes = WidgetState.Error("Failed to load classes")) } }
                        .collect { data ->
                            val state = if (data.isEmpty()) WidgetState.Empty else WidgetState.Success(data.toImmutableList())
                            _uiState.update { it.copy(classes = state) }
                        }
                }

                launch {
                    _uiState.update { it.copy(assignments = WidgetState.Loading) }
                    dashboardRepository.observeTodayAssignments()
                        .catch { _uiState.update { state -> state.copy(assignments = WidgetState.Error("Failed to load assignments")) } }
                        .collect { data ->
                            val state = if (data.isEmpty()) WidgetState.Empty else WidgetState.Success(data.toImmutableList())
                            _uiState.update { it.copy(assignments = state) }
                        }
                }

                launch {
                    _uiState.update { it.copy(attendance = WidgetState.Loading) }
                    dashboardRepository.observeAttendance()
                        .catch { _uiState.update { state -> state.copy(attendance = WidgetState.Error("Failed to load attendance")) } }
                        .collect { data ->
                            _uiState.update { it.copy(attendance = WidgetState.Success(data)) }
                        }
                }

                launch {
                    _uiState.update { it.copy(messMenu = WidgetState.Loading) }
                    dashboardRepository.observeTodayMessMenu()
                        .catch { _uiState.update { state -> state.copy(messMenu = WidgetState.Error("Failed to load menu")) } }
                        .collect { data ->
                            val state = if (data.breakfast.isEmpty() && data.lunch.isEmpty() && data.dinner.isEmpty()) WidgetState.Empty else WidgetState.Success(data)
                            _uiState.update { it.copy(messMenu = state) }
                        }
                }

                launch {
                    _uiState.update { it.copy(events = WidgetState.Loading) }
                    dashboardRepository.observeUpcomingEvents()
                        .catch { _uiState.update { state -> state.copy(events = WidgetState.Error("Failed to load events")) } }
                        .collect { data ->
                            val state = if (data.isEmpty()) WidgetState.Empty else WidgetState.Success(data.toImmutableList())
                            _uiState.update { it.copy(events = state) }
                        }
                }
            }
        }
    }

    fun postCRAnnouncement(
        title: String,
        content: String,
        targetClass: String,
        isUrgent: Boolean,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val announcement = com.example.nexora.features.dashboard.domain.model.CRAnnouncement(
                title = title,
                content = content,
                targetClass = if (targetClass.isBlank()) "All Students" else targetClass,
                postedByName = _uiState.value.currentUserName,
                postedByUid = uid,
                isUrgent = isUrgent,
                createdAt = System.currentTimeMillis()
            )
            val res = profileRepository.createCRAnnouncement(announcement)
            if (res.isSuccess) {
                onSuccess()
            } else {
                onError(res.exceptionOrNull()?.message ?: "Failed to post announcement")
            }
        }
    }

    fun deleteCRAnnouncement(id: String) {
        viewModelScope.launch {
            profileRepository.deleteCRAnnouncement(id)
        }
    }
}
