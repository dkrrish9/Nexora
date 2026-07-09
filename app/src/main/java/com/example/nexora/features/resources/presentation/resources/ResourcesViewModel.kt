package com.example.nexora.features.resources.presentation.resources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.core.security.PermissionManager
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.resources.domain.model.ResourceFilter
import com.example.nexora.features.resources.domain.model.ResourceSortOrder
import com.example.nexora.features.resources.domain.usecase.DownloadResourceUseCase
import com.example.nexora.features.resources.domain.usecase.GetResourcesUseCase
import com.example.nexora.features.resources.domain.usecase.SearchResourcesUseCase
import com.example.nexora.features.resources.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class ResourcesViewModel @Inject constructor(
    private val getResourcesUseCase: GetResourcesUseCase,
    private val searchResourcesUseCase: SearchResourcesUseCase,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val downloadResourceUseCase: DownloadResourceUseCase,
    private val permissionManager: PermissionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResourcesUiState())
    val uiState: StateFlow<ResourcesUiState> = _uiState.asStateFlow()

    private val filterFlow = MutableStateFlow(ResourceFilter())
    private val sortOrderFlow = MutableStateFlow(ResourceSortOrder.NEWEST_FIRST)
    private val searchQueryFlow = MutableStateFlow("")

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val firebaseUser = authRepository.getCurrentUser()
            val user = firebaseUser?.uid?.let { userRepository.getUser(it) }
            
            if (user != null) {
                val branch = user.branch
                val semester = user.semester
                val canUpload = permissionManager.canUploadResources(user)

                _uiState.update { 
                    it.copy(
                        currentBranch = branch,
                        currentSemester = semester,
                        canUpload = canUpload
                    )
                }

                combine(
                    filterFlow,
                    sortOrderFlow,
                    searchQueryFlow.debounce(300L).distinctUntilChanged()
                ) { filter, sort, query ->
                    Triple(filter, sort, query)
                }.flatMapLatest { (filter, sort, query) ->
                    if (query.isNotBlank()) {
                        searchResourcesUseCase(branch, semester, query)
                    } else {
                        getResourcesUseCase(branch, semester, filter, sort)
                    }
                }
                .catch { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
                .collect { resources ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            resources = resources,
                            error = null
                        )
                    }
                }
            } else {
                _uiState.update { it.copy(isLoading = false, error = "User not found") }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, isSearching = query.isNotBlank()) }
        searchQueryFlow.value = query
    }

    fun onFilterChanged(filter: ResourceFilter) {
        _uiState.update { it.copy(filter = filter) }
        filterFlow.value = filter
    }

    fun onSortOrderChanged(sortOrder: ResourceSortOrder) {
        _uiState.update { it.copy(sortOrder = sortOrder) }
        sortOrderFlow.value = sortOrder
    }

    fun toggleFavorite(resourceId: String, currentFavorite: Boolean) {
        viewModelScope.launch {
            toggleFavoriteUseCase(resourceId, !currentFavorite)
        }
    }

    fun downloadResource(resource: com.example.nexora.features.resources.domain.model.Resource) {
        viewModelScope.launch {
            downloadResourceUseCase(resource)
        }
    }
}
