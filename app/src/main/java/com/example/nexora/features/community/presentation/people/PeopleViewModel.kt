package com.example.nexora.features.community.presentation.people

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.example.nexora.data.model.User
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.community.domain.repository.CommunityRepository
import com.example.nexora.features.dashboard.domain.model.PrivacySettings
import com.example.nexora.features.dashboard.domain.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PeopleUiState(
    val classmates: List<User> = emptyList(),
    val filteredClassmates: List<User> = emptyList(),
    val searchQuery: String = "",
    val filterBranch: String = "All",
    val filterYear: String = "All",
    val filterSkill: String = "",
    val filterInterest: String = "",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

data class PeopleProfileUiState(
    val user: User? = null,
    val privacySettings: PrivacySettings = PrivacySettings(),
    val skills: List<com.example.nexora.features.dashboard.domain.model.Skill> = emptyList(),
    val achievements: List<com.example.nexora.features.dashboard.domain.model.Achievement> = emptyList(),
    val linkedAccounts: com.example.nexora.features.dashboard.domain.model.LinkedAccounts = com.example.nexora.features.dashboard.domain.model.LinkedAccounts(),
    val communityStats: Map<String, Int> = emptyMap(),
    val isCurrentUser: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class PeopleViewModel @Inject constructor(
    private val repository: CommunityRepository,
    private val userRepository: UserRepository,
    private val profileRepository: ProfileRepository,
    private val auth: FirebaseAuth,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _listUiState = MutableStateFlow(PeopleUiState())
    val listUiState: StateFlow<PeopleUiState> = _listUiState.asStateFlow()

    private val _profileUiState = MutableStateFlow(PeopleProfileUiState())
    val profileUiState: StateFlow<PeopleProfileUiState> = _profileUiState.asStateFlow()

    init {
        loadClassmates()
        
        savedStateHandle.get<String>("uid")?.let { uid ->
            loadProfile(uid)
        }
    }

    fun loadClassmates() {
        viewModelScope.launch {
            _listUiState.update { it.copy(isLoading = true) }
            try {
                val people = repository.getPeople()
                _listUiState.update { state ->
                    state.copy(
                        classmates = people,
                        isLoading = false
                    )
                }
                applyFilters()
            } catch (e: Exception) {
                _listUiState.update { it.copy(errorMessage = e.localizedMessage, isLoading = false) }
            }
        }
    }

    fun loadProfile(uid: String) {
        viewModelScope.launch {
            _profileUiState.update { it.copy(isLoading = true) }
            launch {
                userRepository.observeUser(uid).collect { user ->
                    _profileUiState.update { state ->
                        state.copy(
                            user = user,
                            isCurrentUser = uid == auth.currentUser?.uid,
                            isLoading = false
                        )
                    }
                }
            }
            launch {
                val remotePrivacy = profileRepository.getPrivacySettingsRemote(uid)
                remotePrivacy.onSuccess { privacy ->
                    _profileUiState.update { state ->
                        state.copy(privacySettings = privacy)
                    }
                }
            }
            launch {
                val skills = profileRepository.getSkillsRemote(uid).getOrDefault(emptyList())
                _profileUiState.update { it.copy(skills = skills) }
            }
            launch {
                val achievements = profileRepository.getAchievementsRemote(uid).getOrDefault(emptyList())
                _profileUiState.update { it.copy(achievements = achievements) }
            }
            launch {
                val linkedAccounts = profileRepository.getLinkedAccountsRemote(uid).getOrDefault(com.example.nexora.features.dashboard.domain.model.LinkedAccounts())
                _profileUiState.update { it.copy(linkedAccounts = linkedAccounts) }
            }
            launch {
                kotlinx.coroutines.flow.combine(
                    repository.getDiscussions(),
                    repository.getLostFoundItems(),
                    repository.getMarketplaceListings(),
                    repository.getTeams(),
                    repository.getCommentsByUser(uid)
                ) { discussions, lostFounds, marketplace, teams, comments ->
                    val userPosts = discussions.count { it.authorId == uid }
                    val userMarketplace = marketplace.count { it.sellerId == uid }
                    val userTeams = teams.count { it.leaderId == uid }
                    val userLostFound = lostFounds.count { it.reporterId == uid }
                    val userReplies = comments.size
                    
                    mapOf(
                        "posts" to userPosts,
                        "replies" to userReplies,
                        "marketplace" to userMarketplace,
                        "teamFinder" to userTeams,
                        "lostFound" to userLostFound
                    )
                }.collect { stats ->
                    _profileUiState.update { it.copy(communityStats = stats) }
                }
            }
            try {
                userRepository.getUser(uid)
            } catch (e: Exception) {
                _profileUiState.update { it.copy(errorMessage = e.localizedMessage, isLoading = false) }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _listUiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    fun setBranchFilter(branch: String) {
        _listUiState.update { it.copy(filterBranch = branch) }
        applyFilters()
    }

    fun setYearFilter(year: String) {
        _listUiState.update { it.copy(filterYear = year) }
        applyFilters()
    }

    private fun applyFilters() {
        val state = _listUiState.value
        var list = state.classmates

        // Search name/skills/tech
        if (state.searchQuery.isNotBlank()) {
            list = list.filter {
                it.name.contains(state.searchQuery, ignoreCase = true) ||
                        it.skills.any { s -> s.contains(state.searchQuery, ignoreCase = true) } ||
                        it.techStack.any { t -> t.contains(state.searchQuery, ignoreCase = true) } ||
                        it.interests.any { i -> i.contains(state.searchQuery, ignoreCase = true) }
            }
        }

        // Branch filter
        if (state.filterBranch != "All") {
            list = list.filter { it.branch.equals(state.filterBranch, ignoreCase = true) }
        }

        // Year filter
        if (state.filterYear != "All") {
            list = list.filter { it.year.equals(state.filterYear, ignoreCase = true) }
        }

        _listUiState.update { it.copy(filteredClassmates = list) }
    }

    // --- Profile Editing ---
    fun updateMyProfile(
        bio: String,
        skills: List<String>,
        interests: List<String>,
        techStack: List<String>,
        githubUrl: String,
        linkedinUrl: String,
        projects: List<String>,
        onSuccess: () -> Unit = {}
    ) {
        val myUid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.updateProfile(
                uid = myUid,
                bio = bio,
                skills = skills,
                interests = interests,
                techStack = techStack,
                githubUrl = githubUrl,
                linkedinUrl = linkedinUrl,
                projects = projects
            )
            // Reload profile
            loadProfile(myUid)
            onSuccess()
        }
    }
}
