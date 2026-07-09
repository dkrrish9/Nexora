package com.example.nexora.features.resources.presentation.resources

import com.example.nexora.features.resources.domain.model.Resource
import com.example.nexora.features.resources.domain.model.ResourceFilter
import com.example.nexora.features.resources.domain.model.ResourceSortOrder

data class ResourcesUiState(
    val isLoading: Boolean = false,
    val resources: List<Resource> = emptyList(),
    val error: String? = null,
    val filter: ResourceFilter = ResourceFilter(),
    val sortOrder: ResourceSortOrder = ResourceSortOrder.NEWEST_FIRST,
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val canUpload: Boolean = false,
    val currentBranch: String = "",
    val currentSemester: Int = 1
)
