package com.example.nexora.features.academics.presentation.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MarkAttendanceState(
    val branch: String = "",
    val semester: Int = 1,
    val availableSubjects: List<com.example.nexora.features.academics.domain.model.Subject> = emptyList(),
    val selectedSubject: String = "",
    val date: Long = System.currentTimeMillis(),
    val students: List<String> = emptyList(),
    val attendanceMap: Map<String, Boolean> = emptyMap(),
    val isSaving: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class MarkAttendanceViewModel @Inject constructor(
    private val academicsRepository: AcademicsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MarkAttendanceState())
    val state: StateFlow<MarkAttendanceState> = _state.asStateFlow()

    private var subjectsJob: kotlinx.coroutines.Job? = null

    fun onTargetClassSelected(branch: String, semester: Int) {
        _state.value = _state.value.copy(branch = branch, semester = semester, availableSubjects = emptyList(), selectedSubject = "")
        subjectsJob?.cancel()
        if (branch.isNotBlank()) {
            subjectsJob = viewModelScope.launch {
                academicsRepository.observeSubjects(branch, semester).collect { list ->
                    _state.value = _state.value.copy(availableSubjects = list)
                }
            }
        }
    }

    fun onSubjectSelected(subject: String) {
        _state.value = _state.value.copy(selectedSubject = subject)
    }
    
    fun onDateSelected(date: Long) {
        _state.value = _state.value.copy(date = date)
    }

    fun loadStudents() {
        val branch = _state.value.branch
        val semester = _state.value.semester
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
            val initialMap = rollNumbers.associateWith { true }
            _state.value = _state.value.copy(students = rollNumbers, attendanceMap = initialMap)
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
        if (currentState.branch.isBlank() || currentState.selectedSubject.isBlank()) return

        _state.value = currentState.copy(isSaving = true, error = null)
        
        viewModelScope.launch {
            val existingRecordsResult = academicsRepository.getAttendanceForClassAndSubject(
                branch = currentState.branch,
                semester = currentState.semester,
                subjectName = currentState.selectedSubject
            )
            val existingRecords = existingRecordsResult.getOrNull() ?: emptyList()
            val existingMap = existingRecords.associateBy { it.studentId }
            
            val recordsToSubmit = currentState.attendanceMap.map { (studentId, isPresent) ->
                val existing = existingMap[studentId]
                val currentTotal = existing?.totalClasses ?: 0
                val currentAttended = existing?.classesAttended ?: 0
                
                com.example.nexora.features.academics.domain.model.AttendanceRecord(
                    id = existing?.id ?: java.util.UUID.randomUUID().toString(),
                    subjectName = currentState.selectedSubject,
                    classesAttended = currentAttended + (if (isPresent) 1 else 0),
                    totalClasses = currentTotal + 1,
                    branch = currentState.branch,
                    semester = currentState.semester,
                    studentId = studentId
                )
            }

            val session = com.example.nexora.features.academics.domain.model.AttendanceSession(
                id = java.util.UUID.randomUUID().toString(),
                branch = currentState.branch,
                semester = currentState.semester,
                subjectName = currentState.selectedSubject,
                date = currentState.date,
                attendance = currentState.attendanceMap
            )

            val result = academicsRepository.submitBulkAttendance(session, recordsToSubmit)
            
            if (result.isSuccess) {
                _state.value = _state.value.copy(isSaving = false, isSuccess = true)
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
