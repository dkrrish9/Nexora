package com.example.nexora.features.academics.presentation.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.core.security.PermissionManager
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.academics.domain.model.TimetableEntry
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.util.Calendar

data class MarkAttendanceState(
    val branch: String = "",
    val semester: Int = 1,
    val timetableEntries: List<TimetableEntry> = emptyList(),
    val selectedClassId: String = "",
    val date: Long = System.currentTimeMillis(),
    val students: List<String> = emptyList(),
    val attendanceMap: Map<String, Boolean> = emptyMap(),
    val isSaving: Boolean = false,
    val isLoadingClasses: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val userRole: String = "Student"
)

@HiltViewModel
class MarkAttendanceViewModel @Inject constructor(
    private val academicsRepository: AcademicsRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val permissionManager: PermissionManager,
    private val widgetUpdater: com.example.nexora.core.widget.glance.WidgetUpdater
) : ViewModel() {

    private val _state = MutableStateFlow(MarkAttendanceState())
    val state: StateFlow<MarkAttendanceState> = _state.asStateFlow()

    private var classesJob: kotlinx.coroutines.Job? = null

    init {
        loadUser()
    }

    private fun loadUser() {
        viewModelScope.launch {
            try {
                val firebaseUser = authRepository.getCurrentUser() ?: return@launch
                val user = userRepository.getUser(firebaseUser.uid) ?: return@launch

                val role = if (permissionManager.isDeveloper(user)) "developer" else if (permissionManager.isCR(user)) "cr" else "Student"
                
                _state.value = _state.value.copy(userRole = role)
                
                if (role == "cr") {
                    onTargetClassSelected(user.branch, user.semester)
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }

    fun onTargetClassSelected(branch: String, semester: Int) {
        _state.value = _state.value.copy(branch = branch, semester = semester)
        loadClassesForDate(_state.value.date)
    }

    fun onDateSelected(date: Long) {
        _state.value = _state.value.copy(date = date)
        loadClassesForDate(date)
    }
    
    private fun loadClassesForDate(dateInMillis: Long) {
        val branch = _state.value.branch
        val semester = _state.value.semester
        if (branch.isBlank() || semester <= 0) return
        
        classesJob?.cancel()
        _state.value = _state.value.copy(
            isLoadingClasses = true, 
            selectedClassId = "", 
            attendanceMap = emptyMap(),
            students = emptyList()
        )
        
        classesJob = viewModelScope.launch {
            academicsRepository.observeTimetable(branch, semester).collect { allEntries ->
                // Filter entries to only match the selected date
                val calendarSelected = Calendar.getInstance().apply { timeInMillis = dateInMillis }
                
                val filtered = allEntries.filter { entry ->
                    val calendarEntry = Calendar.getInstance().apply { timeInMillis = entry.date }
                    calendarSelected.get(Calendar.YEAR) == calendarEntry.get(Calendar.YEAR) &&
                    calendarSelected.get(Calendar.DAY_OF_YEAR) == calendarEntry.get(Calendar.DAY_OF_YEAR)
                }
                
                _state.value = _state.value.copy(
                    timetableEntries = filtered.sortedBy { it.startTime },
                    isLoadingClasses = false
                )
            }
        }
    }

    fun onClassSelected(classId: String) {
        _state.value = _state.value.copy(selectedClassId = classId)
        loadStudentsAndExistingAttendance(classId)
    }

    private fun loadStudentsAndExistingAttendance(classId: String) {
        val currentState = _state.value
        val branch = currentState.branch
        val semester = currentState.semester
        val selectedClass = currentState.timetableEntries.find { it.id == classId } ?: return
        
        if (branch.isNotBlank() && semester > 0) {
            val year = (semester + 1) / 2
            val calendar = java.util.Calendar.getInstance()
            val currentYear = calendar.get(java.util.Calendar.YEAR)
            val currentMonth = calendar.get(java.util.Calendar.MONTH)
            val academicYearStart = if (currentMonth >= java.util.Calendar.JULY) currentYear else currentYear - 1
            
            val startYear = academicYearStart - (year - 1)

            val branchCode = when (branch) {
                "CSAI" -> "CI"
                "IT" -> "IT"
                "CSB" -> "CB"
                "CS" -> "CS"
                else -> branch.take(2).uppercase()
            }
            
            val rollNumbers = (1..60).map {
                "L$branchCode$startYear${it.toString().padStart(3, '0')}"
            }
            
            viewModelScope.launch {
                val sessionsResult = academicsRepository.getAttendanceForClassAndSubject(
                    branch = branch,
                    semester = semester,
                    subjectName = selectedClass.subjectName
                )
                
                // Fetch sessions to see if one matches the exact date
                val dateCalendar = Calendar.getInstance().apply { timeInMillis = selectedClass.date }
                
                val sessions = academicsRepository.getSessionsForSubject(branch, semester, selectedClass.subjectName)
                
                val existingSession = sessions.find { session ->
                    val sessionCal = Calendar.getInstance().apply { timeInMillis = session.date }
                    sessionCal.get(Calendar.YEAR) == dateCalendar.get(Calendar.YEAR) &&
                    sessionCal.get(Calendar.DAY_OF_YEAR) == dateCalendar.get(Calendar.DAY_OF_YEAR)
                }
                
                val attendanceMap = if (existingSession != null) {
                    existingSession.attendance
                } else {
                    rollNumbers.associateWith { true }
                }
                
                _state.value = _state.value.copy(
                    students = rollNumbers,
                    attendanceMap = attendanceMap
                )
            }
        }
    }

    fun toggleAttendance(rollNumber: String) {
        val current = _state.value.attendanceMap
        _state.value = _state.value.copy(
            attendanceMap = current.toMutableMap().apply {
                this[rollNumber] = !(this[rollNumber] ?: true)
            }
        )
    }

    fun submitAttendance() {
        val currentState = _state.value
        if (currentState.branch.isBlank() || currentState.selectedClassId.isBlank()) return
        val selectedClass = currentState.timetableEntries.find { it.id == currentState.selectedClassId } ?: return

        _state.value = currentState.copy(isSaving = true, error = null)
        
        viewModelScope.launch {
            // Get all sessions to see if we're editing
            val sessions = academicsRepository.getSessionsForSubject(currentState.branch, currentState.semester, selectedClass.subjectName)
            val dateCalendar = Calendar.getInstance().apply { timeInMillis = selectedClass.date }
            val existingSession = sessions.find { session ->
                val sessionCal = Calendar.getInstance().apply { timeInMillis = session.date }
                sessionCal.get(Calendar.YEAR) == dateCalendar.get(Calendar.YEAR) &&
                sessionCal.get(Calendar.DAY_OF_YEAR) == dateCalendar.get(Calendar.DAY_OF_YEAR)
            }
            
            // Getting existing records
            val existingRecordsResult = academicsRepository.getAttendanceForClassAndSubject(
                branch = currentState.branch,
                semester = currentState.semester,
                subjectName = selectedClass.subjectName
            )
            val existingRecords = existingRecordsResult.getOrNull() ?: emptyList()
            val existingMap = existingRecords.associateBy { it.studentId }
            
            val isEditing = existingSession != null
            val oldAttendanceMap = existingSession?.attendance ?: emptyMap()
            
            val recordsToSubmit = currentState.attendanceMap.map { (studentId, isPresent) ->
                val existing = existingMap[studentId]
                var currentTotal = existing?.totalClasses ?: 0
                var currentAttended = existing?.classesAttended ?: 0
                
                if (isEditing) {
                    val wasPresent = oldAttendanceMap[studentId] ?: false
                    if (wasPresent && !isPresent) {
                        currentAttended = maxOf(0, currentAttended - 1)
                    } else if (!wasPresent && isPresent) {
                        currentAttended += 1
                    }
                    // totalClasses remains same when editing
                } else {
                    currentTotal += 1
                    if (isPresent) currentAttended += 1
                }
                
                com.example.nexora.features.academics.domain.model.AttendanceRecord(
                    id = existing?.id ?: java.util.UUID.randomUUID().toString(),
                    subjectName = selectedClass.subjectName,
                    classesAttended = currentAttended,
                    totalClasses = currentTotal,
                    branch = currentState.branch,
                    semester = currentState.semester,
                    studentId = studentId
                )
            }

            val sessionToSave = existingSession?.copy(attendance = currentState.attendanceMap) 
                ?: com.example.nexora.features.academics.domain.model.AttendanceSession(
                    id = java.util.UUID.randomUUID().toString(),
                    branch = currentState.branch,
                    semester = currentState.semester,
                    subjectName = selectedClass.subjectName,
                    date = selectedClass.date, // Use the class date
                    attendance = currentState.attendanceMap
                )

            val result = academicsRepository.submitBulkAttendance(sessionToSave, recordsToSubmit)
            
            if (result.isSuccess) {
                _state.value = _state.value.copy(isSaving = false, isSuccess = true)
                widgetUpdater.refreshAttendanceWidgets()
            } else {
                _state.value = _state.value.copy(
                    isSaving = false,
                    error = result.exceptionOrNull()?.message ?: "Unknown error"
                )
            }
        }
    }
    
    fun resetSuccess() {
        _state.value = _state.value.copy(isSuccess = false)
    }
}
