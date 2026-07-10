package com.example.nexora.features.resources.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.core.security.PermissionManager
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.resources.domain.usecase.DeleteResourceUseCase
import com.example.nexora.features.resources.domain.usecase.DownloadResourceUseCase
import com.example.nexora.features.resources.domain.usecase.GetResourceByIdUseCase
import com.example.nexora.features.resources.domain.usecase.ToggleFavoriteUseCase
import com.example.nexora.features.resources.domain.repository.DownloadRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResourceDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getResourceByIdUseCase: GetResourceByIdUseCase,
    private val deleteResourceUseCase: DeleteResourceUseCase,
    private val downloadResourceUseCase: DownloadResourceUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val permissionManager: PermissionManager,
    private val downloadRepository: DownloadRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResourceDetailUiState())
    val uiState: StateFlow<ResourceDetailUiState> = _uiState.asStateFlow()

    private val resourceId: String? = savedStateHandle["resourceId"]

    init {
        loadResource()
    }

    private fun loadResource() {
        resourceId?.let { id ->
            _uiState.update { it.copy(isLoading = true) }
            viewModelScope.launch {
                val resource = getResourceByIdUseCase(id)
                val firebaseUser = authRepository.getCurrentUser()
                val user = firebaseUser?.uid?.let { userRepository.getUser(it) }
                val canDelete = permissionManager.canDeleteResource(user) || resource?.uploaderId == user?.uid

                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        resource = resource,
                        canDelete = canDelete,
                        error = if (resource == null) "Resource not found" else null
                    )
                }
            }
        } ?: run {
            _uiState.update { it.copy(error = "Invalid resource ID") }
        }
    }

    fun downloadResource() {
        val resource = _uiState.value.resource ?: return
        viewModelScope.launch {
            downloadResourceUseCase(resource)
            loadResource()
        }
    }

    fun toggleFavorite() {
        val resource = _uiState.value.resource ?: return
        viewModelScope.launch {
            toggleFavoriteUseCase(resource.resourceId, !resource.isFavorite)
            loadResource()
        }
    }

    fun deleteResource(onSuccess: () -> Unit) {
        val resource = _uiState.value.resource ?: return
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val result = deleteResourceUseCase(resource.resourceId)
            if (result.isSuccess) {
                onSuccess()
            } else {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = result.exceptionOrNull()?.message ?: "Failed to delete from database/Cloudinary"
                    )
                }
            }
        }
    }

    fun deleteDownloadedFile() {
        val resource = _uiState.value.resource ?: return
        viewModelScope.launch {
            downloadRepository.deleteDownloadedFile(resource.resourceId)
            loadResource()
        }
    }
}
