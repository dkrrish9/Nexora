package com.example.nexora.features.resources.presentation.upload

import android.net.Uri
import com.example.nexora.features.resources.domain.model.ResourceType

data class UploadUiState(
    val title: String = "",
    val description: String = "",
    val subject: String = "",
    val semester: Int = 1,
    val branch: String = "",
    val resourceType: ResourceType = ResourceType.NOTES,
    val selectedFileUri: Uri? = null,
    val linkUrl: String = "",
    val isUploading: Boolean = false,
    val uploadSuccess: Boolean = false,
    val error: String? = null
)
