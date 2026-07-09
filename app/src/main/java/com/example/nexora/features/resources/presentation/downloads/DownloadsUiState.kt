package com.example.nexora.features.resources.presentation.downloads

import com.example.nexora.features.resources.domain.model.Resource

data class DownloadsUiState(
    val isLoading: Boolean = false,
    val downloads: List<Resource> = emptyList(),
    val error: String? = null
)
