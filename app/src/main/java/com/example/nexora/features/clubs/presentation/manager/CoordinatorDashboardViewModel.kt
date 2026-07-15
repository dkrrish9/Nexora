package com.example.nexora.features.clubs.presentation.manager

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.features.clubs.domain.model.*
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import com.example.nexora.features.events.domain.model.Event
import com.example.nexora.features.events.domain.repository.EventsRepository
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
    val resources: List<OrgResource> = emptyList(),
    val events: List<Event> = emptyList(),
    val currentUserRole: OrgRole? = null,
    val permissions: RolePermissions = RolePermissions(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val orgName: String = "",
    val recruitmentStatus: RecruitmentStatus = RecruitmentStatus.CLOSED,
    val currentCycle: RecruitmentCycle? = null
)

@HiltViewModel
class CoordinatorDashboardViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val clubsRepository: ClubsRepository,
    private val authRepository: AuthRepository,
    private val eventsRepository: EventsRepository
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
            clubsRepository.syncOrgResources(effectiveOrgId)

            // Load org name and recruitment status
            if (childOrgId == null || childOrgId == "none") {
                clubsRepository.getOrganizationById(orgId).onSuccess { org ->
                    _uiState.value = _uiState.value.copy(
                        orgName = org.name,
                        recruitmentStatus = org.recruitmentStatus
                    )
                }
            } else {
                clubsRepository.getChildOrganizationById(effectiveOrgId).onSuccess { child ->
                    _uiState.value = _uiState.value.copy(
                        orgName = child.name,
                        recruitmentStatus = child.recruitmentStatus
                    )
                }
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
            launch {
                clubsRepository.observeOrgResources(effectiveOrgId).collectLatest { items ->
                    _uiState.value = _uiState.value.copy(resources = items)
                }
            }
            launch {
                eventsRepository.observeEvents().collectLatest { allEvents ->
                    val clubEvents = allEvents.filter { it.conductingClub == effectiveOrgId }
                    _uiState.value = _uiState.value.copy(events = clubEvents)
                }
            }
            // Load recruitment cycle
            val parentOrgId = if (childOrgId != null && childOrgId != "none") orgId else null
            clubsRepository.getRecruitmentCycle(effectiveOrgId, parentOrgId).onSuccess { cycle ->
                _uiState.value = _uiState.value.copy(currentCycle = cycle)
            }
        }
    }
    
    // Recruitment Settings
    fun saveRecruitmentCycle(cycle: RecruitmentCycle) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null, successMessage = null)
            val parentOrgId = if (childOrgId != null && childOrgId != "none") orgId else null
            clubsRepository.updateRecruitmentCycle(cycle, parentOrgId).onSuccess {
                _uiState.value = _uiState.value.copy(
                    currentCycle = cycle,
                    recruitmentStatus = cycle.status,
                    isLoading = false,
                    successMessage = "Recruitment cycle saved successfully"
                )
                // Also update the org's recruitment status for backwards compatibility
                clubsRepository.updateRecruitmentStatus(orgId, childOrgId, cycle.status)
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to save recruitment cycle"
                )
            }
        }
    }
    
    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, successMessage = null)
    }
    fun updateRecruitmentStatus(status: RecruitmentStatus) {
        viewModelScope.launch {
            clubsRepository.updateRecruitmentStatus(orgId, childOrgId, status).onSuccess {
                _uiState.value = _uiState.value.copy(recruitmentStatus = status)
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


}
