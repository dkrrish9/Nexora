package com.example.nexora.features.calendar.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.core.security.PermissionManager
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.calendar.domain.model.*
import com.example.nexora.features.calendar.domain.repository.CalendarRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

data class CalendarUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val userId: String = "",
    val userName: String = "",
    val userBranch: String = "",
    val userSemester: Int = 1,
    val isAdmin: Boolean = false,
    val selectedDate: Long = 0L, // Epoch ms at midnight
    val currentMonth: Calendar = Calendar.getInstance(), // Currently viewed month
    val selectedFilters: Set<CalendarItemType> = emptySet(), // Empty means "All"
    val allItems: List<CalendarItem> = emptyList(),
    val filteredItems: List<CalendarItem> = emptyList(),
    val agendaItems: List<CalendarItem> = emptyList(),
    val upcomingItems: List<CalendarItem> = emptyList(),
    val dateIndicators: Map<Long, List<CalendarItemType>> = emptyMap()
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val calendarRepository: CalendarRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val permissionManager: PermissionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    private val _selectedDate = MutableStateFlow(getStartOfDay(System.currentTimeMillis()))
    private val _currentMonth = MutableStateFlow(Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    })
    private val _selectedFilters = MutableStateFlow<Set<CalendarItemType>>(emptySet())

    init {
        loadUserAndObserveData()
    }

    private fun loadUserAndObserveData() {
        viewModelScope.launch {
            try {
                val firebaseUser = authRepository.getCurrentUser()
                if (firebaseUser == null) {
                    _uiState.update { it.copy(error = "User not logged in", isLoading = false) }
                    return@launch
                }
                val user = userRepository.getUser(firebaseUser.uid)
                if (user == null || user.branch.isEmpty() || user.semester == 0) {
                    _uiState.update { it.copy(error = "User profile details not found", isLoading = false) }
                    return@launch
                }

                val isAdmin = permissionManager.isDeveloper(user) || user.roles.any { it.equals("admin", ignoreCase = true) }
                
                _uiState.update {
                    it.copy(
                        userId = firebaseUser.uid,
                        userName = user.name,
                        userBranch = user.branch,
                        userSemester = user.semester,
                        isAdmin = isAdmin,
                        selectedDate = _selectedDate.value
                    )
                }

                // Observe combined calendar items
                combine(
                    calendarRepository.observeCalendar(user.branch, user.semester, firebaseUser.uid),
                    _selectedDate,
                    _currentMonth,
                    _selectedFilters
                ) { items, selectedDate, month, filters ->
                    val filtered = if (filters.isEmpty()) {
                        items
                    } else {
                        items.filter { it.type in filters }
                    }

                    val agenda = filtered.filter { it.date == selectedDate }
                        .sortedWith(compareBy<CalendarItem> { it.isAllDay }.reversed().thenBy { it.startTime })

                    val indicators = filtered.groupBy { it.date }
                        .mapValues { entry -> entry.value.map { it.type }.distinct() }

                    // Compute upcoming items: next 7 days, excluding classes & tasks
                    val startOfToday = getStartOfDay(System.currentTimeMillis())
                    val endOfUpcoming = startOfToday + 8 * 24 * 60 * 60 * 1000L
                    val upcomingTypes = listOf(CalendarItemType.ASSIGNMENT, CalendarItemType.EXAM, CalendarItemType.EVENT, CalendarItemType.HOLIDAY)
                    val upcoming = items.filter {
                        it.type in upcomingTypes && it.date >= startOfToday && it.date <= endOfUpcoming
                    }.sortedBy { it.date }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            allItems = items,
                            filteredItems = filtered,
                            agendaItems = agenda,
                            upcomingItems = upcoming,
                            dateIndicators = indicators,
                            selectedDate = selectedDate,
                            currentMonth = month,
                            selectedFilters = filters
                        )
                    }
                }.catch { e ->
                    _uiState.update { it.copy(error = e.message, isLoading = false) }
                }.collect()

            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
        }
    }

    fun selectDate(dateMillis: Long) {
        val midnight = getStartOfDay(dateMillis)
        _selectedDate.value = midnight
    }

    fun toggleFilter(type: CalendarItemType) {
        val current = _selectedFilters.value
        if (current.contains(type)) {
            _selectedFilters.value = current - type
        } else {
            _selectedFilters.value = current + type
        }
    }

    fun clearFilters() {
        _selectedFilters.value = emptySet()
    }

    fun nextMonth() {
        val cal = _currentMonth.value.clone() as Calendar
        cal.add(Calendar.MONTH, 1)
        _currentMonth.value = cal
    }

    fun prevMonth() {
        val cal = _currentMonth.value.clone() as Calendar
        cal.add(Calendar.MONTH, -1)
        _currentMonth.value = cal
    }

    fun jumpToToday() {
        val today = getStartOfDay(System.currentTimeMillis())
        _selectedDate.value = today
        _currentMonth.value = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    // Personal Tasks Management
    fun addPersonalTask(
        title: String,
        description: String,
        dateMillis: Long,
        startTime: String?,
        endTime: String?,
        hasReminder: Boolean
    ) {
        val userId = _uiState.value.userId
        if (userId.isBlank()) return

        val task = PersonalTask(
            id = UUID.randomUUID().toString(),
            userId = userId,
            title = title,
            description = description,
            date = getStartOfDay(dateMillis),
            startTime = startTime,
            endTime = endTime,
            reminderTime = if (hasReminder) startTimeToReminderTime(dateMillis, startTime) else null,
            isCompleted = false
        )

        viewModelScope.launch {
            calendarRepository.savePersonalTask(task)
        }
    }

    fun updatePersonalTask(task: PersonalTask) {
        viewModelScope.launch {
            calendarRepository.savePersonalTask(task)
        }
    }

    fun togglePersonalTaskCompletion(taskId: String) {
        val item = _uiState.value.allItems.find { it.id == "task_$taskId" } ?: return
        val currentTask = PersonalTask(
            id = taskId,
            userId = _uiState.value.userId,
            title = item.title,
            description = item.description,
            date = item.date,
            startTime = item.startTime.ifEmpty { null },
            endTime = item.endTime.ifEmpty { null },
            isCompleted = item.status != "Completed"
        )
        viewModelScope.launch {
            calendarRepository.savePersonalTask(currentTask)
        }
    }

    fun deletePersonalTask(taskId: String) {
        viewModelScope.launch {
            calendarRepository.deletePersonalTask(taskId)
        }
    }

    // Holiday Management (Admins)
    fun addHoliday(name: String, description: String, dateMillis: Long) {
        val holiday = Holiday(
            id = UUID.randomUUID().toString(),
            name = name,
            description = description,
            date = getStartOfDay(dateMillis)
        )
        viewModelScope.launch {
            calendarRepository.saveHoliday(holiday)
        }
    }

    fun deleteHoliday(holidayId: String) {
        viewModelScope.launch {
            calendarRepository.deleteHoliday(holidayId)
        }
    }

    private fun getStartOfDay(timeMillis: Long): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = timeMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    private fun startTimeToReminderTime(dateMillis: Long, startTime: String?): Long? {
        if (startTime.isNullOrBlank()) return null
        return try {
            val calendar = Calendar.getInstance().apply {
                timeInMillis = dateMillis
                val parts = startTime.split(":")
                val hour = parts.first().toInt()
                val min = parts.last().split(" ").first().toInt()
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, min)
            }
            calendar.timeInMillis
        } catch (e: Exception) {
            null
        }
    }

    fun getRelativeDayString(timeMillis: Long): String {
        val startOfToday = getStartOfDay(System.currentTimeMillis())
        val diffDays = ((timeMillis - startOfToday) / (24 * 60 * 60 * 1000L)).toInt()
        return when {
            diffDays == 0 -> "Today"
            diffDays == 1 -> "Tomorrow"
            diffDays in 2..6 -> {
                val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
                val dayOfWeek = cal.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.getDefault())
                val todayWeek = Calendar.getInstance().get(Calendar.WEEK_OF_YEAR)
                val targetWeek = cal.get(Calendar.WEEK_OF_YEAR)
                if (todayWeek == targetWeek) {
                    "this $dayOfWeek"
                } else {
                    "next $dayOfWeek"
                }
            }
            else -> "in $diffDays days"
        }
    }
}
