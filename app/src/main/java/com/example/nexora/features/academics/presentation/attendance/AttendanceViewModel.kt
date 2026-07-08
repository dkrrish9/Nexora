package com.example.nexora.features.academics.presentation.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.core.security.PermissionManager
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.academics.domain.model.AttendanceRecord
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class AttendanceState(
    val records: List<AttendanceRecord> = emptyList(),
    val isLoading: Boolean = true,
    val canManage: Boolean = false,
    val error: String? = null,
    val batchId: String? = null
)

@HiltViewModel
class AttendanceViewModel @Inject constructor(
    private val academicsRepository: AcademicsRepository,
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
                if (user == null || user.batchId.isEmpty()) {
                    _state.value = _state.value.copy(error = "User batch not found", isLoading = false)
                    return@launch
                }

                val canManage = permissionManager.canManageAttendance(user)
                _state.value = _state.value.copy(
                    batchId = user.batchId,
                    canManage = canManage
                )

                academicsRepository.observeAttendance(user.rollNumber, isGlobal = canManage).collect { records ->
                    _state.value = _state.value.copy(
                        records = records,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message, isLoading = false)
            }
        }
    }

    fun markAttendance(
        subjectName: String,
        classesAttended: Int,
        totalClasses: Int,
        studentId: String,
        targetBatch: String
    ) {
        if (!_state.value.canManage) return

        viewModelScope.launch {
            val record = AttendanceRecord(
                id = UUID.randomUUID().toString(), // Or some composite key
                subjectName = subjectName,
                classesAttended = classesAttended,
                totalClasses = totalClasses,
                batchId = targetBatch.ifEmpty { _state.value.batchId ?: "" },
                studentId = studentId
            )
            academicsRepository.markAttendance(record)
        }
    }
}
