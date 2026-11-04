package com.example.nexora.features.academics.presentation.assignments

import android.accounts.Account
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.features.academics.domain.model.AssignmentStatus
import com.example.nexora.features.academics.domain.model.GoogleClassroomAssignment
import com.example.nexora.features.academics.domain.model.GoogleClassroomCourse
import com.example.nexora.features.academics.domain.repository.GoogleClassroomRepository
import com.example.nexora.core.widget.glance.AssignmentEntry
import com.example.nexora.core.widget.glance.WidgetUpdater
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.auth.UserRecoverableAuthException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class AssignmentsState(
    val courses: List<GoogleClassroomCourse> = emptyList(),
    val assignments: List<GoogleClassroomAssignment> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedCourseId: String? = null,
    val selectedFilter: AssignmentStatus? = null,
    val authIntent: Intent? = null, // Intent to request scopes
    val isAuthenticated: Boolean = false
)

@HiltViewModel
class AssignmentsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val googleClassroomRepository: GoogleClassroomRepository,
    private val widgetUpdater: WidgetUpdater
) : ViewModel() {

    private val _state = MutableStateFlow(AssignmentsState())
    val state: StateFlow<AssignmentsState> = _state.asStateFlow()

    private val scopes = "oauth2:https://www.googleapis.com/auth/classroom.courses.readonly https://www.googleapis.com/auth/classroom.coursework.me"
    private var accessToken: String? = null

    fun initialize(context: Context) {
        val user = authRepository.getCurrentUser()
        if (user == null || user.email == null) {
            _state.value = _state.value.copy(error = "User not logged in or email unavailable.")
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, authIntent = null)
            val token = getAccessToken(context, user.email!!)
            if (token != null) {
                accessToken = token
                _state.value = _state.value.copy(isAuthenticated = true)
                fetchCourses()
            } else {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    private suspend fun getAccessToken(context: Context, email: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                val account = Account(email, "com.google")
                GoogleAuthUtil.getToken(context, account, scopes)
            } catch (e: UserRecoverableAuthException) {
                _state.value = _state.value.copy(authIntent = e.intent)
                null
            } catch (e: Exception) {
                Log.e("AssignmentsViewModel", "Error getting access token", e)
                _state.value = _state.value.copy(error = "Failed to get Google API token: ${e.message}")
                null
            }
        }
    }

    fun onAuthResult(context: Context, success: Boolean) {
        _state.value = _state.value.copy(authIntent = null)
        if (success) {
            initialize(context)
        } else {
            _state.value = _state.value.copy(error = "Google Classroom permission denied.")
        }
    }

    private fun fetchCourses() {
        val token = accessToken ?: return
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val result = googleClassroomRepository.getCourses(token)
            if (result.isSuccess) {
                _state.value = _state.value.copy(
                    courses = result.getOrNull() ?: emptyList(),
                    isLoading = false
                )
            } else {
                _state.value = _state.value.copy(
                    error = result.exceptionOrNull()?.message ?: "Failed to fetch courses",
                    isLoading = false
                )
            }
        }
    }


    fun setFilter(filter: AssignmentStatus?) {
        _state.value = _state.value.copy(selectedFilter = filter)
    }

    fun selectCourse(courseId: String) {
        _state.value = _state.value.copy(selectedCourseId = courseId, assignments = emptyList())
        val token = accessToken ?: return
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val result = googleClassroomRepository.getAssignments(token, courseId)
            if (result.isSuccess) {
                val list = result.getOrNull() ?: emptyList()
                _state.value = _state.value.copy(
                    assignments = list,
                    isLoading = false
                )
                val nearestPending = list.firstOrNull { it.status == AssignmentStatus.PENDING }
                if (nearestPending != null) {
                    val courseName = _state.value.courses.find { it.id == nearestPending.courseId }?.name ?: "Assignment"
                    val entry = AssignmentEntry(
                        subjectName = courseName,
                        title = nearestPending.title,
                        daysLeft = 1,
                        dueDate = if (!nearestPending.dueDate.isNullOrBlank()) "Due: ${nearestPending.dueDate}" else "Due Soon",
                        priorityColor = 0xFFF44336
                    )
                    widgetUpdater.updateAssignmentWidgetWith(entry)
                }
            } else {
                _state.value = _state.value.copy(
                    error = result.exceptionOrNull()?.message ?: "Failed to fetch assignments",
                    isLoading = false
                )
            }
        }
    }
}
