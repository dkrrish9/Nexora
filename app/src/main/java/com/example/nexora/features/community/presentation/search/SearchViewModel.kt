package com.example.nexora.features.community.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.data.model.User
import com.example.nexora.features.community.domain.model.Discussion
import com.example.nexora.features.community.domain.model.LostFoundItem
import com.example.nexora.features.community.domain.model.MarketplaceListing
import com.example.nexora.features.community.domain.model.Team
import com.example.nexora.features.community.domain.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val discussions: List<Discussion> = emptyList(),
    val lostFound: List<LostFoundItem> = emptyList(),
    val teams: List<Team> = emptyList(),
    val marketplace: List<MarketplaceListing> = emptyList(),
    val users: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: CommunityRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun search(query: String) {
        if (query.isBlank()) {
            _uiState.update { SearchUiState() }
            return
        }

        _uiState.update { it.copy(query = query, isLoading = true, hasSearched = true) }

        viewModelScope.launch {
            // Fetch everything from caches & Firestore
            combine(
                repository.getDiscussions(),
                repository.getLostFoundItems(),
                repository.getTeams(),
                repository.getMarketplaceListings()
            ) { discussions, lostFound, teams, marketplace ->
                val filteredDiscussions = discussions.filter {
                    it.title.contains(query, ignoreCase = true) || it.content.contains(query, ignoreCase = true) || it.tags.any { t -> t.contains(query, ignoreCase = true) }
                }
                
                val filteredLostFound = lostFound.filter {
                    it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true) || it.location.contains(query, ignoreCase = true)
                }

                val filteredTeams = teams.filter {
                    it.projectName.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true) || it.requiredRoles.any { r -> r.contains(query, ignoreCase = true) }
                }

                val filteredMarketplace = marketplace.filter {
                    it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true)
                }

                SearchUiState(
                    query = query,
                    discussions = filteredDiscussions,
                    lostFound = filteredLostFound,
                    teams = filteredTeams,
                    marketplace = filteredMarketplace,
                    isLoading = false,
                    hasSearched = true
                )
            }.collect { state ->
                // Also overlay classmate profiles search
                try {
                    val people = repository.getPeople()
                    val filteredUsers = people.filter {
                        it.name.contains(query, ignoreCase = true) || it.skills.any { s -> s.contains(query, ignoreCase = true) } || it.techStack.any { t -> t.contains(query, ignoreCase = true) }
                    }
                    _uiState.value = state.copy(users = filteredUsers)
                } catch (e: Exception) {
                    _uiState.value = state
                }
            }
        }
    }
}
