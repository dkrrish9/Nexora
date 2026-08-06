package com.example.nexora.features.community.presentation.teamfinder

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.community.domain.model.Team
import com.example.nexora.features.community.domain.model.TeamApplication
import com.example.nexora.features.community.domain.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TeamFinderUiState(
    val teams: List<Team> = emptyList(),
    val filteredTeams: List<Team> = emptyList(),
    val searchQuery: String = "",
    val filterClosed: Boolean = false,
    val currentUserId: String = "",
    val currentUserDisplayName: String = "Student",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

data class TeamDetailUiState(
    val team: Team? = null,
    val currentUserId: String = "",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class TeamFinderViewModel @Inject constructor(
    private val repository: CommunityRepository,
    private val userRepository: UserRepository,
    private val auth: FirebaseAuth,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _listUiState = MutableStateFlow(TeamFinderUiState())
    val listUiState: StateFlow<TeamFinderUiState> = _listUiState.asStateFlow()

    private val _detailUiState = MutableStateFlow(TeamDetailUiState())
    val detailUiState: StateFlow<TeamDetailUiState> = _detailUiState.asStateFlow()

    init {
        val currentUid = auth.currentUser?.uid ?: ""
        _listUiState.update { it.copy(currentUserId = currentUid) }
        _detailUiState.update { it.copy(currentUserId = currentUid) }

        fetchUserInfo(currentUid)
        observeTeams()

        savedStateHandle.get<String>("id")?.let { id ->
            observeTeamDetails(id)
        }
    }

    private fun fetchUserInfo(uid: String) {
        viewModelScope.launch {
            val user = userRepository.getUser(uid)
            _listUiState.update { it.copy(currentUserDisplayName = user?.name ?: "Student") }
        }
    }

    private fun observeTeams() {
        repository.getTeams()
            .onStart { _listUiState.update { it.copy(isLoading = true) } }
            .onEach { list ->
                _listUiState.update { state ->
                    state.copy(
                        teams = list,
                        isLoading = false
                    )
                }
                applyFilters()
            }
            .catch { e ->
                _listUiState.update { it.copy(errorMessage = e.message, isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    fun observeTeamDetails(id: String) {
        viewModelScope.launch {
            _detailUiState.update { it.copy(isLoading = true) }
            val team = repository.getTeam(id)
            if (team != null) {
                repository.getTeams().collect { list ->
                    val updated = list.firstOrNull { it.id == id } ?: team
                    _detailUiState.update { state ->
                        state.copy(
                            team = updated,
                            isLoading = false
                        )
                    }
                }
            } else {
                _detailUiState.update { it.copy(errorMessage = "Team not found", isLoading = false) }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _listUiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    fun toggleFilterClosed(filter: Boolean) {
        _listUiState.update { it.copy(filterClosed = filter) }
        applyFilters()
    }

    private fun applyFilters() {
        val state = _listUiState.value
        var list = state.teams

        if (state.searchQuery.isNotBlank()) {
            list = list.filter {
                it.projectName.contains(state.searchQuery, ignoreCase = true) ||
                        it.description.contains(state.searchQuery, ignoreCase = true) ||
                        it.hackathonName?.contains(state.searchQuery, ignoreCase = true) == true ||
                        it.requiredRoles.any { r -> r.contains(state.searchQuery, ignoreCase = true) } ||
                        it.requiredSkills.any { s -> s.contains(state.searchQuery, ignoreCase = true) }
            }
        }

        if (state.filterClosed) {
            list = list.filter { !it.isClosed }
        }

        // Explicitly sort by timestamp descending (newest first)
        list = list.sortedByDescending { it.timestamp }

        _listUiState.update { it.copy(filteredTeams = list) }
    }

    // --- Actions ---
    fun createTeam(
        projectName: String,
        description: String,
        hackathonName: String?,
        requiredRoles: List<String>,
        requiredSkills: List<String>,
        maxMembers: Int,
        deadline: Long,
        contact: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val uid = auth.currentUser?.uid ?: ""
            val name = _listUiState.value.currentUserDisplayName
            
            val team = Team(
                projectName = projectName,
                description = description,
                hackathonName = hackathonName,
                requiredRoles = requiredRoles,
                requiredSkills = requiredSkills,
                maxMembers = maxMembers,
                deadline = deadline,
                contact = contact,
                leaderId = uid,
                leaderName = name
            )
            repository.createTeam(team)
            onSuccess()
        }
    }

    fun applyToTeam(teamId: String, role: String, message: String) {
        viewModelScope.launch {
            val app = TeamApplication(
                userId = auth.currentUser?.uid ?: "",
                userName = auth.currentUser?.displayName ?: "Student",
                role = role,
                message = message,
                timestamp = System.currentTimeMillis(),
                status = "PENDING"
            )
            repository.applyToTeam(teamId, app)
        }
    }

    fun withdrawApplication(teamId: String) {
        viewModelScope.launch {
            repository.withdrawApplication(teamId, auth.currentUser?.uid ?: "")
        }
    }

    fun respondToApplication(teamId: String, userId: String, approve: Boolean) {
        viewModelScope.launch {
            repository.handleApplication(teamId, userId, approve)
        }
    }

    fun removeMember(teamId: String, userId: String) {
        viewModelScope.launch {
            repository.removeTeamMember(teamId, userId)
        }
    }

    fun toggleCloseRecruitment(teamId: String, currentClosed: Boolean) {
        viewModelScope.launch {
            repository.closeRecruitment(teamId, !currentClosed)
        }
    }

    fun leaveTeam(teamId: String) {
        viewModelScope.launch {
            repository.leaveTeam(teamId, auth.currentUser?.uid ?: "")
        }
    }

    fun deleteTeam(teamId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteTeam(teamId)
            onDeleted()
        }
    }
}
