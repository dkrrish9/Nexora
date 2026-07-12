package com.example.nexora.features.clubs.presentation.manager

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.features.clubs.domain.model.*
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val members: List<OrgMember> = emptyList(),
    val applications: List<OrgApplication> = emptyList(),
    val announcements: List<OrgAnnouncement> = emptyList(),
    val discussions: List<OrgDiscussion> = emptyList(),
    val projects: List<OrgProject> = emptyList(),
    val gallery: List<OrgGalleryMedia> = emptyList(),
    val wallOfFame: List<OrgWallOfFame> = emptyList(),
    val tasks: List<OrgTask> = emptyList(),
    val attendanceSessions: List<OrgAttendanceSession> = emptyList(),
    val contributions: List<OrgContributionLog> = emptyList(),
    val currentUserRole: OrgRole? = null,
    val permissions: RolePermissions = RolePermissions(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val orgName: String = ""
)

@HiltViewModel
class CoordinatorDashboardViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val clubsRepository: ClubsRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    val orgId: String = savedStateHandle["orgId"] ?: ""
    val childOrgId: String? = savedStateHandle["childOrgId"]
    private val effectiveOrgId: String get() = if (childOrgId == null || childOrgId == "none") orgId else childOrgId

    private val _uiState = MutableStateFlow(DashboardUiState(isLoading = true))
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            // Load current user role
            val role = clubsRepository.getCurrentUserRole(orgId, childOrgId)
            val perms = role?.permissions() ?: RolePermissions()
            _uiState.value = _uiState.value.copy(
                currentUserRole = role,
                permissions = perms,
                isLoading = false
            )

            // Trigger syncs
            clubsRepository.syncOrgMembers(orgId)
            clubsRepository.syncOrgApplications(orgId)
            clubsRepository.syncOrgAnnouncements(effectiveOrgId)
            clubsRepository.syncOrgDiscussions(effectiveOrgId)
            clubsRepository.syncOrgProjects(effectiveOrgId)
            clubsRepository.syncOrgGallery(effectiveOrgId)
            clubsRepository.syncOrgWallOfFame(effectiveOrgId)
            clubsRepository.syncOrgTasks(effectiveOrgId)
            clubsRepository.syncAttendanceSessions(effectiveOrgId)
            clubsRepository.syncContributions(effectiveOrgId)

            // Load org name
            clubsRepository.getChildOrganizationById(effectiveOrgId).onSuccess { child ->
                _uiState.value = _uiState.value.copy(orgName = child.name)
            }

            // Observe flows
            launch {
                clubsRepository.observeOrgMembers(orgId, childOrgId).collectLatest { members ->
                    _uiState.value = _uiState.value.copy(members = members)
                }
            }
            launch {
                clubsRepository.observeOrgApplications(orgId, childOrgId).collectLatest { apps ->
                    _uiState.value = _uiState.value.copy(applications = apps)
                }
            }
            launch {
                clubsRepository.observeOrgAnnouncements(effectiveOrgId).collectLatest { items ->
                    _uiState.value = _uiState.value.copy(announcements = items)
                }
            }
            launch {
                clubsRepository.observeOrgDiscussions(effectiveOrgId).collectLatest { items ->
                    _uiState.value = _uiState.value.copy(discussions = items)
                }
            }
            launch {
                clubsRepository.observeOrgProjects(effectiveOrgId).collectLatest { items ->
                    _uiState.value = _uiState.value.copy(projects = items)
                }
            }
            launch {
                clubsRepository.observeOrgGallery(effectiveOrgId).collectLatest { items ->
                    _uiState.value = _uiState.value.copy(gallery = items)
                }
            }
            launch {
                clubsRepository.observeOrgWallOfFame(effectiveOrgId).collectLatest { items ->
                    _uiState.value = _uiState.value.copy(wallOfFame = items)
                }
            }
            launch {
                clubsRepository.observeOrgTasks(effectiveOrgId).collectLatest { items ->
                    _uiState.value = _uiState.value.copy(tasks = items)
                }
            }
            launch {
                clubsRepository.observeAttendanceSessions(effectiveOrgId).collectLatest { items ->
                    _uiState.value = _uiState.value.copy(attendanceSessions = items)
                }
            }
            launch {
                clubsRepository.observeContributions(effectiveOrgId).collectLatest { items ->
                    _uiState.value = _uiState.value.copy(contributions = items)
                }
            }
        }
    }

    // Application Management
    fun approveApplication(application: OrgApplication) {
        val uid = authRepository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            clubsRepository.updateApplicationStatus(application.applicationId, orgId, ApplicationStatus.APPROVED, uid)
        }
    }

    fun rejectApplication(application: OrgApplication, reason: String = "") {
        val uid = authRepository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            clubsRepository.updateApplicationStatus(application.applicationId, orgId, ApplicationStatus.REJECTED, uid, reason)
        }
    }

    // Member Management
    fun promoteMember(member: OrgMember, newRole: OrgRole) {
        viewModelScope.launch {
            clubsRepository.promoteMember(member.memberId, orgId, newRole)
        }
    }

    fun removeMember(member: OrgMember) {
        viewModelScope.launch {
            clubsRepository.removeMember(member.memberId, orgId)
        }
    }

    // Announcement Management
    fun createAnnouncement(title: String, content: String, isPinned: Boolean = false) {
        val userName = authRepository.getCurrentUser()?.displayName ?: "Coordinator"
        viewModelScope.launch {
            val announcement = OrgAnnouncement(
                id = java.util.UUID.randomUUID().toString(),
                orgId = effectiveOrgId,
                title = title,
                content = content,
                authorName = userName,
                timestamp = System.currentTimeMillis(),
                isPinned = isPinned
            )
            clubsRepository.createAnnouncement(announcement)
        }
    }

    fun deleteAnnouncement(announcement: OrgAnnouncement) {
        viewModelScope.launch {
            clubsRepository.deleteAnnouncement(announcement.id, effectiveOrgId)
        }
    }

    fun pinAnnouncement(announcement: OrgAnnouncement) {
        viewModelScope.launch {
            clubsRepository.updateAnnouncement(announcement.copy(isPinned = !announcement.isPinned))
        }
    }

    // Discussion Moderation
    fun deleteDiscussion(discussion: OrgDiscussion) {
        viewModelScope.launch {
            clubsRepository.deleteDiscussion(discussion.id, effectiveOrgId)
        }
    }

    fun pinDiscussion(discussion: OrgDiscussion) {
        viewModelScope.launch {
            clubsRepository.createDiscussion(discussion.copy(isPinned = !discussion.isPinned))
        }
    }

    // Project Management
    fun deleteProject(project: OrgProject) {
        viewModelScope.launch {
            clubsRepository.deleteProject(project.id, effectiveOrgId)
        }
    }

    // Gallery Management
    fun deleteGalleryMedia(media: OrgGalleryMedia) {
        viewModelScope.launch {
            clubsRepository.deleteGalleryMedia(media.id, effectiveOrgId)
        }
    }

    // Wall of Fame Management
    fun addWallOfFameEntry(title: String, studentName: String, achievement: String, year: String, imageUrl: String = "") {
        viewModelScope.launch {
            val entry = OrgWallOfFame(
                id = java.util.UUID.randomUUID().toString(),
                orgId = effectiveOrgId,
                title = title,
                studentName = studentName,
                achievement = achievement,
                year = year,
                imageUrl = imageUrl
            )
            clubsRepository.addWallOfFame(entry)
        }
    }

    fun deleteWallOfFameEntry(entry: OrgWallOfFame) {
        viewModelScope.launch {
            clubsRepository.deleteWallOfFameEntry(entry.id, effectiveOrgId)
        }
    }

    // Task Management
    fun createTask(title: String, description: String, assignedTo: String, assignedToName: String, deadline: Long) {
        val uid = authRepository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            val task = OrgTask(
                id = java.util.UUID.randomUUID().toString(),
                orgId = effectiveOrgId,
                title = title,
                description = description,
                assignedTo = assignedTo,
                assignedToName = assignedToName,
                assignedBy = uid,
                deadline = deadline
            )
            clubsRepository.createTask(task)
        }
    }

    fun updateTaskStatus(task: OrgTask, status: TaskStatus) {
        viewModelScope.launch {
            clubsRepository.updateTaskStatus(task.id, effectiveOrgId, status)
        }
    }

    fun deleteTask(task: OrgTask) {
        viewModelScope.launch {
            clubsRepository.deleteTask(task.id, effectiveOrgId)
        }
    }

    // Attendance
    fun createAttendanceSession(title: String, sessionType: AttendanceSessionType) {
        val uid = authRepository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            val session = OrgAttendanceSession(
                id = java.util.UUID.randomUUID().toString(),
                orgId = effectiveOrgId,
                title = title,
                sessionType = sessionType,
                date = System.currentTimeMillis(),
                createdBy = uid
            )
            clubsRepository.createAttendanceSession(session)
        }
    }

    fun markAttendance(sessionId: String, memberId: String, memberName: String, status: AttendanceStatus) {
        viewModelScope.launch {
            val record = OrgAttendanceRecord(
                id = java.util.UUID.randomUUID().toString(),
                sessionId = sessionId,
                orgId = effectiveOrgId,
                memberId = memberId,
                memberName = memberName,
                status = status
            )
            clubsRepository.markAttendance(record)
        }
    }
}
