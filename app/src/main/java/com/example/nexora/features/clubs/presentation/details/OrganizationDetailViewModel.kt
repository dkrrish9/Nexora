package com.example.nexora.features.clubs.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.clubs.domain.model.ChildOrganization
import com.example.nexora.features.clubs.domain.model.Organization
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrganizationDetailViewModel @Inject constructor(
    private val repository: ClubsRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val orgId: String = savedStateHandle.get<String>("orgId") ?: ""

    private val _organization = MutableStateFlow<Organization?>(null)
    val organization: StateFlow<Organization?> = _organization

    private val _isCoordinator = MutableStateFlow(false)
    val isCoordinator: StateFlow<Boolean> = _isCoordinator

    val childOrganizations = repository.observeChildOrganizations(orgId)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getOrganizationById(orgId).onSuccess { org ->
                _organization.value = org
                if (org.hasChildren) {
                    repository.syncChildOrganizations(orgId)
                }
            }
            val role = repository.getCurrentUserRole(orgId)
            _isCoordinator.value = role == com.example.nexora.features.clubs.domain.model.OrgRole.OVERALL_COORDINATOR || 
                    role == com.example.nexora.features.clubs.domain.model.OrgRole.WING_COORDINATOR
        }
    }
}
