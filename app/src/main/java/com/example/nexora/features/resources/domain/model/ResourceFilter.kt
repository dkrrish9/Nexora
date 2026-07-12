package com.example.nexora.features.resources.domain.model

data class ResourceFilter(
    val semester: Int? = null,
    val subject: String? = null,
    val resourceType: ResourceType? = null,
    val showDownloaded: Boolean = false,
    val showFavorites: Boolean = false,
    val showRecent: Boolean = false,
    val orgId: String? = null
)
