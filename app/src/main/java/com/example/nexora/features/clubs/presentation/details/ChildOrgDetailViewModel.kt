package com.example.nexora.features.clubs.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.clubs.domain.model.ChildOrganization
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.example.nexora.features.resources.domain.repository.ResourceRepository
import com.example.nexora.features.resources.domain.model.ResourceFilter
import com.example.nexora.features.resources.domain.model.ResourceSortOrder
import com.example.nexora.features.events.domain.repository.EventsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.map

@HiltViewModel
class ChildOrgDetailViewModel @Inject constructor(
    private val repository: ClubsRepository,
    private val resourceRepository: ResourceRepository,
    private val eventsRepository: EventsRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val childId: String = savedStateHandle.get<String>("childId") ?: ""

    private val _childOrg = MutableStateFlow<ChildOrganization?>(null)
    val childOrg: StateFlow<ChildOrganization?> = _childOrg

    private val _isCoordinator = MutableStateFlow(false)
    val isCoordinator: StateFlow<Boolean> = _isCoordinator

    val announcements = repository.observeOrgAnnouncements(childId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val discussions = repository.observeOrgDiscussions(childId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gallery = repository.observeOrgGallery(childId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val projects = repository.observeOrgProjects(childId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wallOfFame = repository.observeOrgWallOfFame(childId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val resources = resourceRepository.observeResources(
        filter = ResourceFilter(orgId = childId),
        sortOrder = ResourceSortOrder.NEWEST_FIRST
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val events = eventsRepository.observeEvents()
        .map { list -> list.filter { it.conductingClub == childId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getChildOrganizationById(childId).onSuccess { org ->
                _childOrg.value = org
                viewModelScope.launch {
                    val role = repository.getCurrentUserRole(org.parentId, childId)
                    _isCoordinator.value = role == com.example.nexora.features.clubs.domain.model.OrgRole.OVERALL_COORDINATOR || 
                            role == com.example.nexora.features.clubs.domain.model.OrgRole.WING_COORDINATOR
                }
            }
            // Trigger sync
            repository.syncOrgAnnouncements(childId)
            repository.syncOrgDiscussions(childId)
            repository.syncOrgGallery(childId)
            repository.syncOrgProjects(childId)
            repository.syncOrgWallOfFame(childId)
        }
    }
}
