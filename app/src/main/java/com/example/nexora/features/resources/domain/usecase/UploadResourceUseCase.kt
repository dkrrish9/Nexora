package com.example.nexora.features.resources.domain.usecase

import android.net.Uri
import com.example.nexora.features.resources.domain.model.Resource
import com.example.nexora.features.resources.domain.repository.ResourceRepository
import javax.inject.Inject

class UploadResourceUseCase @Inject constructor(
    private val repository: ResourceRepository
) {
    suspend operator fun invoke(resource: Resource, fileUri: Uri? = null): Result<Unit> {
        return repository.uploadResource(resource, fileUri)
    }
}
