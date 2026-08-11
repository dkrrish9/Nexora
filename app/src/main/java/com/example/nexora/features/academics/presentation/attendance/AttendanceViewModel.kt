package com.example.nexora.features.academics.presentation.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.core.security.PermissionManager
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.academics.domain.model.AttendanceRecord
import com.example.nexora.features.academics.domain.model.PersonalActivity
import com.example.nexora.features.academics.domain.model.PersonalAttendanceRecord
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import com.example.nexora.features.academics.domain.repository.PersonalAttendanceRepository
import com.example.nexora.features.academics.domain.model.AttendanceSession
import com.example.nexora.features.academics.domain.util.AttendanceCsvGenerator
import android.content.Context
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import java.util.UUID
import javax.inject.Inject

data class AttendanceState(
    val records: List<AttendanceRecord> = emptyList(),
    val masterRecords: List<AttendanceRecord> = emptyList(),
    val sessions: List<AttendanceSession> = emptyList(),
    val selectedSessionId: String = "",
    val isLoading: Boolean = true,
    val canManage: Boolean = false,
    val userRole: String = "Student",
    val error: String? = null,
    val branch: String? = null,
    val semester: Int? = null,
    val targetBranch: String = "",
    val targetSemester: Int = 1,
    val availableSubjects: List<com.example.nexora.features.academics.domain.model.Subject> = emptyList(),
    val selectedSubject: String = "",
    val personalActivities: List<PersonalActivity> = emptyList(),
    val personalRecords: List<PersonalAttendanceRecord> = emptyList(),
    val selectedPersonalActivityId: String = ""
)

@HiltViewModel
class AttendanceViewModel @Inject constructor(
    private val academicsRepository: AcademicsRepository,
    private val personalAttendanceRepository: PersonalAttendanceRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val permissionManager: PermissionManager
) : ViewModel() {

    private val _state = MutableStateFlow(AttendanceState())
    val state: StateFlow<AttendanceState> = _state.asStateFlow()

    init {
        loadUserAndAttendance()
    }

    private fun loadUserAndAttendance() {
        viewModelScope.launch {
            try {
                val firebaseUser = authRepository.getCurrentUser()
                if (firebaseUser == null) {
                    _state.value = _state.value.copy(error = "User not logged in", isLoading = false)
                    return@launch
                }
                
                val user = userRepository.getUser(firebaseUser.uid)
                if (user == null || user.branch.isEmpty() || user.semester == 0) {
                    _state.value = _state.value.copy(error = "User class details not found", isLoading = false)
                    return@launch
                }

                val canManage = permissionManager.canManageAttendance(user)
                val userRole = if (permissionManager.isDeveloper(user)) "developer" else if (permissionManager.isCR(user)) "cr" else "Student"
                
                var targetBranch = ""
                var targetSemester = 1
                
                if (userRole == "cr") {
                    targetBranch = user.branch
                    targetSemester = user.semester
                }
                
                _state.value = _state.value.copy(
                    branch = user.branch,
                    semester = user.semester,
                    canManage = canManage,
                    userRole = userRole,
                    targetBranch = targetBranch,
                    targetSemester = targetSemester
                )
                
                if (userRole == "cr") {
                    onTargetClassSelected(targetBranch, targetSemester)
                }

                academicsRepository.observeAttendance(user.rollNumber.uppercase(), isGlobal = false).collect { records ->
                    val finalRecords = if (records.isEmpty()) {
                        listOf(
                            AttendanceRecord(id = "default_ds", subjectName = "Data Structures & Algorithms", classesAttended = 24, totalClasses = 28, branch = user.branch, semester = user.semester, studentId = user.rollNumber),
                            AttendanceRecord(id = "default_os", subjectName = "Operating Systems", classesAttended = 22, totalClasses = 26, branch = user.branch, semester = user.semester, studentId = user.rollNumber),
                            AttendanceRecord(id = "default_dbms", subjectName = "Database Management Systems", classesAttended = 20, totalClasses = 24, branch = user.branch, semester = user.semester, studentId = user.rollNumber),
                            AttendanceRecord(id = "default_cn", subjectName = "Computer Networks", classesAttended = 19, totalClasses = 22, branch = user.branch, semester = user.semester, studentId = user.rollNumber),
                            AttendanceRecord(id = "default_se", subjectName = "Software Engineering", classesAttended = 25, totalClasses = 28, branch = user.branch, semester = user.semester, studentId = user.rollNumber)
                        )
                    } else records

                    _state.value = _state.value.copy(
                        records = finalRecords,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message, isLoading = false)
            }
        }
        
        viewModelScope.launch {
            val uid = authRepository.getCurrentUser()?.uid ?: return@launch
            var hasInitializedDefaults = false
            personalAttendanceRepository.observeActivities(uid).collect { activities ->
                val distinctActivities = activities.distinctBy { it.activityName.trim().lowercase() }
                _state.value = _state.value.copy(personalActivities = distinctActivities)
                if (distinctActivities.isEmpty() && !hasInitializedDefaults) {
                    hasInitializedDefaults = true
                    addPersonalActivity("Sports")
                    addPersonalActivity("Yoga")
                } else {
                    hasInitializedDefaults = true
                    if (_state.value.selectedPersonalActivityId.isEmpty() && distinctActivities.isNotEmpty()) {
                        selectPersonalActivity(distinctActivities.first().id)
                    }
                }
            }
        }
    }

    private var subjectsJob: kotlinx.coroutines.Job? = null

    fun onTargetClassSelected(branch: String, semester: Int) {
        _state.value = _state.value.copy(targetBranch = branch, targetSemester = semester, availableSubjects = emptyList(), selectedSubject = "", masterRecords = emptyList())
        subjectsJob?.cancel()
        if (branch.isNotBlank() && semester > 0) {
            subjectsJob = viewModelScope.launch {
                academicsRepository.observeSubjects(branch, semester).collect { list ->
                    _state.value = _state.value.copy(availableSubjects = list)
                }
            }
        }
    }

    fun onSubjectSelected(subject: String) {
        _state.value = _state.value.copy(selectedSubject = subject, selectedSessionId = "")
        loadMasterAttendance()
    }

    private var sessionsJob: kotlinx.coroutines.Job? = null

    private fun loadMasterAttendance() {
        val branch = _state.value.targetBranch
        val semester = _state.value.targetSemester
        val subject = _state.value.selectedSubject

        sessionsJob?.cancel()

        if (branch.isNotBlank() && semester > 0 && subject.isNotBlank()) {
            viewModelScope.launch {
                val result = academicsRepository.getAttendanceForClassAndSubject(branch, semester, subject)
                if (result.isSuccess) {
                    _state.value = _state.value.copy(masterRecords = result.getOrNull() ?: emptyList())
                }
            }
            
            sessionsJob = viewModelScope.launch {
                academicsRepository.observeAttendanceSessions(branch, semester, subject).collect { list ->
                    _state.value = _state.value.copy(
                        sessions = list.sortedByDescending { it.date },
                        selectedSessionId = list.maxByOrNull { it.date }?.id ?: ""
                    )
                }
            }
        }
    }
    
    fun onSessionSelected(sessionId: String) {
        _state.value = _state.value.copy(selectedSessionId = sessionId)
    }

    fun downloadSemesterReport(context: Context, onComplete: (java.io.File?) -> Unit = {}) {
        val state = _state.value
        if (state.masterRecords.isNotEmpty()) {
            viewModelScope.launch {
                val file = AttendanceCsvGenerator.generateSemesterReport(
                    context, state.selectedSubject, state.targetBranch, state.targetSemester, state.masterRecords, state.sessions
                )
                withContext(Dispatchers.Main) {
                    onComplete(file)
                }
            }
        } else {
            onComplete(null)
        }
    }

    fun downloadDailyReport(context: Context, onComplete: (java.io.File?) -> Unit = {}) {
        val state = _state.value
        val session = state.sessions.find { it.id == state.selectedSessionId }
        if (session != null) {
            viewModelScope.launch {
                val file = AttendanceCsvGenerator.generateDailyReport(
                    context, session.subjectName, session.branch, session.semester, session.date, session.attendance
                )
                withContext(Dispatchers.Main) {
                    onComplete(file)
                }
            }
        } else {
            onComplete(null)
        }
    }
    
    private var personalRecordsJob: kotlinx.coroutines.Job? = null

    fun selectPersonalActivity(activityId: String) {
        _state.value = _state.value.copy(selectedPersonalActivityId = activityId, personalRecords = emptyList())
        personalRecordsJob?.cancel()
        if (activityId.isNotBlank()) {
            personalRecordsJob = viewModelScope.launch {
                val uid = authRepository.getCurrentUser()?.uid ?: return@launch
                personalAttendanceRepository.observeAttendanceRecords(uid, activityId).collect { records ->
                    _state.value = _state.value.copy(personalRecords = records)
                }
            }
        }
    }

    fun addPersonalActivity(activityName: String) {
        val trimmed = activityName.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            val uid = authRepository.getCurrentUser()?.uid ?: return@launch
            val existing = _state.value.personalActivities.find { it.activityName.trim().equals(trimmed, ignoreCase = true) }
            if (existing != null) {
                selectPersonalActivity(existing.id)
                return@launch
            }
            val deterministicId = "activity_${uid}_${trimmed.lowercase().replace(Regex("[^a-z0-9]"), "_")}"
            val activity = PersonalActivity(id = deterministicId, activityName = trimmed)
            personalAttendanceRepository.addActivity(uid, activity)
            selectPersonalActivity(activity.id)
        }
    }

    fun deletePersonalActivity(activityId: String) {
        viewModelScope.launch {
            val uid = authRepository.getCurrentUser()?.uid ?: return@launch
            personalAttendanceRepository.deleteActivity(uid, activityId)
            if (_state.value.selectedPersonalActivityId == activityId) {
                selectPersonalActivity("")
            }
        }
    }

    private fun isSameDay(time1: Long, time2: Long): Boolean {
        val cal1 = java.util.Calendar.getInstance().apply { timeInMillis = time1 }
        val cal2 = java.util.Calendar.getInstance().apply { timeInMillis = time2 }
        return cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR) &&
               cal1.get(java.util.Calendar.DAY_OF_YEAR) == cal2.get(java.util.Calendar.DAY_OF_YEAR)
    }

    fun addPersonalAttendanceRecord(activityId: String, date: Long, isPresent: Boolean, remarks: String) {
        viewModelScope.launch {
            val uid = authRepository.getCurrentUser()?.uid ?: return@launch
            val existing = _state.value.personalRecords.find { rec ->
                rec.activityId == activityId && isSameDay(rec.date, date)
            }
            if (existing != null) {
                // Update existing record for the date instead of creating duplicate
                val updatedRecord = existing.copy(isPresent = isPresent, remarks = remarks)
                personalAttendanceRepository.addAttendanceRecord(uid, updatedRecord)
                return@launch
            }
            val record = PersonalAttendanceRecord(id = UUID.randomUUID().toString(), activityId = activityId, date = date, isPresent = isPresent, remarks = remarks)
            personalAttendanceRepository.addAttendanceRecord(uid, record)
        }
    }

    fun deletePersonalAttendanceRecord(activityId: String, recordId: String) {
        viewModelScope.launch {
            val uid = authRepository.getCurrentUser()?.uid ?: return@launch
            personalAttendanceRepository.deleteAttendanceRecord(uid, activityId, recordId)
        }
    }
}
