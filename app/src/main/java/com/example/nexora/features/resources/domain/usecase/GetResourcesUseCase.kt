package com.example.nexora.features.resources.domain.usecase

import com.example.nexora.features.resources.domain.model.Resource
import com.example.nexora.features.resources.domain.model.ResourceFilter
import com.example.nexora.features.resources.domain.model.ResourceSortOrder
import com.example.nexora.features.resources.domain.repository.ResourceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetResourcesUseCase @Inject constructor(
    private val repository: ResourceRepository
) {
    operator fun invoke(
        branch: String,
        semester: Int,
        filter: ResourceFilter,
        sortOrder: ResourceSortOrder
    ): Flow<List<Resource>> {
        return repository.observeResources(branch, semester, filter, sortOrder)
    }
}
