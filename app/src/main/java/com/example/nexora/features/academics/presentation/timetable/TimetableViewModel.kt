package com.example.nexora.features.academics.presentation.timetable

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
import java.util.UUID
import javax.inject.Inject

data class TimetableState(
    val entries: List<TimetableEntry> = emptyList(),
    val isLoading: Boolean = true,
    val canEdit: Boolean = false,
    val error: String? = null,
    val batchId: String? = null
)

@HiltViewModel
class TimetableViewModel @Inject constructor(
    private val academicsRepository: AcademicsRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val permissionManager: PermissionManager
) : ViewModel() {

    private val _state = MutableStateFlow(TimetableState())
    val state: StateFlow<TimetableState> = _state.asStateFlow()

    init {
        loadUserAndTimetable()
    }

    private fun loadUserAndTimetable() {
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

                val canEdit = permissionManager.canEditTimetable(user)
                _state.value = _state.value.copy(
                    batchId = user.batchId,
                    canEdit = canEdit
                )

                // Observe timetable for this batch or globally
                academicsRepository.observeTimetable(user.batchId, isGlobal = canEdit).collect { entries ->
                    _state.value = _state.value.copy(
                        entries = entries,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message, isLoading = false)
            }
        }
    }

    fun addTimetableEntry(
        subjectName: String,
        facultyName: String,
        roomNumber: String,
        dayOfWeek: Int,
        startTime: String,
        endTime: String,
        isLab: Boolean,
        targetBatch: String
    ) {
        if (!_state.value.canEdit) return

        viewModelScope.launch {
            val newEntry = TimetableEntry(
                id = UUID.randomUUID().toString(),
                subjectName = subjectName,
                facultyName = facultyName,
                roomNumber = roomNumber,
                dayOfWeek = dayOfWeek,
                startTime = startTime,
                endTime = endTime,
                isLab = isLab,
                batchId = targetBatch.ifEmpty { _state.value.batchId ?: "" }
            )
            academicsRepository.addTimetableEntry(newEntry)
        }
    }

    fun deleteTimetableEntry(entryId: String) {
        if (!_state.value.canEdit) return
        viewModelScope.launch {
            academicsRepository.deleteTimetableEntry(entryId)
        }
    }
}
