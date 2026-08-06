package com.example.nexora.features.resources.presentation.upload

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.resources.domain.model.Resource
import com.example.nexora.features.resources.domain.model.ResourceType
import com.example.nexora.features.resources.domain.usecase.UploadResourceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class UploadResourceViewModel @Inject constructor(
    private val uploadResourceUseCase: UploadResourceUseCase,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UploadUiState())
    val uiState: StateFlow<UploadUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val firebaseUser = authRepository.getCurrentUser()
            val user = firebaseUser?.uid?.let { userRepository.getUser(it) }
            if (user != null) {
                _uiState.update { 
                    it.copy(
                        branch = user.branch,
                        semester = user.semester
                    )
                }
            }
        }
    }

    fun onTitleChanged(title: String) {
        _uiState.update { it.copy(title = title, error = null) }
    }

    fun onDescriptionChanged(description: String) {
        _uiState.update { it.copy(description = description, error = null) }
    }

    fun onSubjectChanged(subject: String) {
        _uiState.update { it.copy(subject = subject, error = null) }
    }

    fun onSemesterChanged(semester: Int) {
        _uiState.update { it.copy(semester = semester, error = null) }
    }

    fun onBranchChanged(branch: String) {
        _uiState.update { it.copy(branch = branch, error = null) }
    }

    fun onResourceTypeChanged(resourceType: ResourceType) {
        _uiState.update { it.copy(resourceType = resourceType, error = null) }
    }

    fun onLinkUrlChanged(url: String) {
        _uiState.update { it.copy(linkUrl = url, error = null) }
    }

    fun onFileSelected(uri: Uri?) {
        _uiState.update { it.copy(selectedFileUri = uri, error = null) }
    }

    fun uploadResource() {
        val state = _uiState.value
        val isLinkType = state.resourceType == ResourceType.VIDEO_LINKS || state.resourceType == ResourceType.IMPORTANT_LINKS

        if (state.title.isBlank() || state.subject.isBlank()) {
            _uiState.update { it.copy(error = "Please fill all required fields") }
            return
        }

        if (isLinkType) {
            if (state.linkUrl.isBlank()) {
                _uiState.update { it.copy(error = "Please enter a resource link") }
                return
            }
            if (!state.linkUrl.startsWith("http://") && !state.linkUrl.startsWith("https://")) {
                _uiState.update { it.copy(error = "Link must start with http:// or https://") }
                return
            }
        } else {
            if (state.selectedFileUri == null) {
                _uiState.update { it.copy(error = "Please select a file") }
                return
            }
        }

        _uiState.update { it.copy(isUploading = true, error = null) }
        
        viewModelScope.launch {
            val firebaseUser = authRepository.getCurrentUser()
            val user = firebaseUser?.uid?.let { userRepository.getUser(it) }
            if (user == null) {
                _uiState.update { it.copy(isUploading = false, error = "User not found") }
                return@launch
            }
            
            val resource = Resource(
                resourceId = UUID.randomUUID().toString(),
                title = state.title,
                description = state.description,
                subject = state.subject,
                semester = state.semester,
                branch = state.branch,
                resourceType = state.resourceType,
                cloudinaryUrl = if (isLinkType) state.linkUrl else "",
                uploadedBy = user.name,
                uploaderId = user.uid
            )
            
            val result = uploadResourceUseCase(resource, if (isLinkType) null else state.selectedFileUri)
            
            if (result.isSuccess) {
                _uiState.update { it.copy(isUploading = false, uploadSuccess = true) }
            } else {
                _uiState.update { 
                    it.copy(
                        isUploading = false, 
                        error = result.exceptionOrNull()?.message ?: "Upload failed"
                    ) 
                }
            }
        }
    }
}
