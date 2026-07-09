package com.example.nexora.features.resources.presentation.details

import com.example.nexora.features.resources.domain.model.Resource

data class ResourceDetailUiState(
    val isLoading: Boolean = false,
    val resource: Resource? = null,
    val error: String? = null,
    val canDelete: Boolean = false
)
