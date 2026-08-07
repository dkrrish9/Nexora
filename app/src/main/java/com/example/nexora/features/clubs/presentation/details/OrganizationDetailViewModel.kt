package com.example.nexora.features.clubs.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.clubs.domain.model.ChildOrganization
import com.example.nexora.features.clubs.domain.model.OrgRole
import com.example.nexora.features.clubs.domain.model.Organization
import com.example.nexora.features.clubs.domain.model.RolePermissions
import com.example.nexora.features.clubs.domain.model.permissions
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.example.nexora.features.events.domain.repository.EventsRepository
import kotlinx.coroutines.flow.map

@HiltViewModel
class OrganizationDetailViewModel @Inject constructor(
    private val repository: ClubsRepository,
    private val eventsRepository: EventsRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val orgId: String = savedStateHandle.get<String>("orgId") ?: ""

    private val _organization = MutableStateFlow<Organization?>(null)
    val organization: StateFlow<Organization?> = _organization

    private val _userRole = MutableStateFlow<OrgRole?>(null)
    val userRole: StateFlow<OrgRole?> = _userRole

    private val _permissions = MutableStateFlow(RolePermissions())
    val permissions: StateFlow<RolePermissions> = _permissions

    val childOrganizations = repository.observeChildOrganizations(orgId)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val announcements = repository.observeOrgAnnouncements(orgId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val discussions = repository.observeOrgDiscussions(orgId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gallery = repository.observeOrgGallery(orgId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val projects = repository.observeOrgProjects(orgId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wallOfFame = repository.observeOrgWallOfFame(orgId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val resources = repository.observeOrgResources(orgId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val events = eventsRepository.observeEvents()
        .map { list -> list.filter { it.organizer == orgId && it.conductingClub == "none" } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getOrganizationById(orgId).onSuccess { org ->
                _organization.value = org
                if (org.hasChildren) {
                    repository.syncChildOrganizations(orgId)
                } else {
                    repository.syncOrgAnnouncements(orgId)
                    repository.syncOrgDiscussions(orgId)
                    repository.syncOrgGallery(orgId)
                    repository.syncOrgProjects(orgId)
                    repository.syncOrgResources(orgId)
                    repository.syncOrgWallOfFame(orgId)
                }
            }.onFailure {
                // If it fails to load locally, we should probably sync it globally, 
                // but for now we set it to null or a dummy error state to avoid infinite loading.
                // However _organization is already null initially.
                // Wait, if it fails, maybe we should fetch from network.
                // For this quick fix, let's sync all organizations just in case.
                repository.syncOrganizations()
                
                // Then try getting it again
                repository.getOrganizationById(orgId).onSuccess { org ->
                    _organization.value = org
                }.onFailure {
                    // Still failed. Set a dummy org to stop infinite loading.
                    _organization.value = com.example.nexora.features.clubs.domain.model.Organization(
                        organizationId = orgId, 
                        name = "Organization Not Found", 
                        description = "This organization could not be found or is taking too long to load.",
                        bannerUrl = "",
                        logoUrl = "",
                        category = com.example.nexora.features.clubs.domain.model.OrganizationCategory.TECHNICAL,
                        hasChildren = false,
                        childrenIds = emptyList(),
                        recruitmentOpen = false,
                        memberCount = 0,
                        createdAt = 0L,
                        updatedAt = 0L
                    )
                }
            }
            val role = repository.getCurrentUserRole(orgId)
            _userRole.value = role
            _permissions.value = role?.permissions() ?: RolePermissions()
        }
    }

    fun createAnnouncement(title: String, content: String) {
        viewModelScope.launch {
            val announcement = com.example.nexora.features.clubs.domain.model.OrgAnnouncement(
                id = java.util.UUID.randomUUID().toString(),
                orgId = orgId,
                title = title,
                content = content,
                authorName = "Coordinator",
                timestamp = System.currentTimeMillis(),
                isPinned = false
            )
            repository.createAnnouncement(announcement)
        }
    }

    fun createDiscussion(title: String, content: String) {
        viewModelScope.launch {
            val discussion = com.example.nexora.features.clubs.domain.model.OrgDiscussion(
                id = java.util.UUID.randomUUID().toString(),
                orgId = orgId,
                authorId = "user_id",
                authorName = "Member",
                title = title,
                content = content,
                timestamp = System.currentTimeMillis(),
                upvotes = 0,
                isPinned = false
            )
            repository.createDiscussion(discussion)
        }
    }

    fun uploadResource(title: String, url: String, type: String) {
        viewModelScope.launch {
            val resource = com.example.nexora.features.clubs.domain.model.OrgResource(
                id = java.util.UUID.randomUUID().toString(),
                orgId = orgId,
                title = title,
                type = type,
                url = url,
                addedBy = "Coordinator",
                timestamp = System.currentTimeMillis()
            )
            repository.addResource(resource)
        }
    }

    fun uploadGalleryMedia(albumName: String, url: String, isVideo: Boolean) {
        viewModelScope.launch {
            val media = com.example.nexora.features.clubs.domain.model.OrgGalleryMedia(
                id = java.util.UUID.randomUUID().toString(),
                orgId = orgId,
                albumName = albumName,
                url = url,
                isVideo = isVideo,
                timestamp = System.currentTimeMillis()
            )
            repository.addGalleryMedia(media)
        }
    }

    fun createEvent(title: String, date: String, startTime: String) {
        viewModelScope.launch {
            val event = com.example.nexora.features.events.domain.model.Event(
                eventId = java.util.UUID.randomUUID().toString(),
                title = title,
                description = "New Event Description",
                category = com.example.nexora.features.events.domain.model.EventCategory.WORKSHOP,
                bannerUrl = "",
                organizer = orgId,
                conductingClub = "none",
                organizerRole = "Club",
                venue = "TBD",
                startDate = date,
                endDate = date,
                startTime = startTime,
                endTime = "",
                registrationDeadline = System.currentTimeMillis() + 86400000,
                maxParticipants = -1,
                registeredCount = 0,
                contactName = "",
                contactEmail = "",
                eligibility = "All",
                rules = "",
                createdBy = "Coordinator",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            eventsRepository.createEvent(event)
        }
    }
}

