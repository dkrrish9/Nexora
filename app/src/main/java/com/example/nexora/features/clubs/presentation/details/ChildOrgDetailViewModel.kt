package com.example.nexora.features.clubs.presentation.details

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.clubs.domain.model.*
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import com.example.nexora.features.resources.data.remote.CloudinaryUploadService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ChildOrgDetailViewModel @Inject constructor(
    private val repository: ClubsRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val cloudinaryUploadService: CloudinaryUploadService,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val childId: String = savedStateHandle.get<String>("childId") ?: ""

    private val _childOrg = MutableStateFlow<ChildOrganization?>(null)
    val childOrg: StateFlow<ChildOrganization?> = _childOrg

    private val _userRole = MutableStateFlow<OrgRole?>(null)
    val userRole: StateFlow<OrgRole?> = _userRole

    private val _permissions = MutableStateFlow(RolePermissions())
    val permissions: StateFlow<RolePermissions> = _permissions

    val announcements = repository.observeOrgAnnouncements(childId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val discussions = repository.observeOrgDiscussions(childId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gallery = repository.observeOrgGallery(childId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val resources = repository.observeOrgResources(childId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wallOfFame = repository.observeOrgWallOfFame(childId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dynamic members flow dependent on the resolved childOrg
    val members: StateFlow<List<OrgMember>> = _childOrg
        .filterNotNull()
        .flatMapLatest { org ->
            repository.observeOrgMembers(org.parentId, childId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _teamMembers = MutableStateFlow<List<com.example.nexora.data.model.User>>(emptyList())
    val teamMembers: StateFlow<List<com.example.nexora.data.model.User>> = _teamMembers
    
    private val _currentCycle = MutableStateFlow<RecruitmentCycle?>(null)
    val currentCycle: StateFlow<RecruitmentCycle?> = _currentCycle

    private val _uploadState = MutableStateFlow<UploadState>(UploadState.Idle)
    val uploadState: StateFlow<UploadState> = _uploadState

    val currentUserId: String = authRepository.getCurrentUser()?.uid ?: ""

    init {
        refresh()
    }

    fun refresh() {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getChildOrganizationById(childId).onSuccess { org ->
                _childOrg.value = org
                viewModelScope.launch {
                    val role = repository.getCurrentUserRole(org.parentId, childId)
                    _userRole.value = role
                    _permissions.value = role?.permissions() ?: RolePermissions()
                    
                    // Trigger member sync once parentId is known
                    repository.syncOrgMembers(org.parentId)
                    
                    // Load current recruitment cycle
                    repository.getRecruitmentCycle(childId, org.parentId).onSuccess { cycle ->
                        _currentCycle.value = cycle
                    }
                }
            }
            // Trigger sync
            repository.syncOrgAnnouncements(childId)
            repository.syncOrgDiscussions(childId)
            repository.syncOrgGallery(childId)
            repository.syncOrgResources(childId)
            repository.syncOrgWallOfFame(childId)
            
            // Load global team members for this wing
            val rolesToSearch = listOf(
                "coordinator_$childId",
                "senior_member_$childId",
                "member_$childId",
                "volunteer_$childId",
                "coordinator_axios_$childId",
                "senior_member_axios_$childId",
                "member_axios_$childId",
                "volunteer_axios_$childId"
            )
            try {
                _teamMembers.value = userRepository.getUsersByRoles(rolesToSearch)
            } catch (e: Exception) {
                // Ignore for now
            }
        }
    }

    // --- Announcements ---
    fun createAnnouncement(title: String, content: String, isPinned: Boolean = false) {
        val userName = authRepository.getCurrentUser()?.displayName ?: "User"
        val userRoleName = _userRole.value?.name?.replace("_", " ")?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "Member"
        
        viewModelScope.launch {
            val announcement = OrgAnnouncement(
                id = java.util.UUID.randomUUID().toString(),
                orgId = childId,
                title = title,
                content = content,
                authorName = "$userName • $userRoleName", 
                timestamp = System.currentTimeMillis(),
                isPinned = isPinned
            )
            repository.createAnnouncement(announcement)
        }
    }

    fun deleteAnnouncement(announcement: OrgAnnouncement) {
        viewModelScope.launch {
            repository.deleteAnnouncement(announcement.id, childId)
        }
    }

    fun pinAnnouncement(announcement: OrgAnnouncement) {
        viewModelScope.launch {
            repository.updateAnnouncement(announcement.copy(isPinned = !announcement.isPinned))
        }
    }

    // --- Discussions ---
    fun createDiscussion(title: String, content: String, imageUri: Uri? = null) {
        val uid = authRepository.getCurrentUser()?.uid ?: return
        val userName = authRepository.getCurrentUser()?.displayName ?: "Student"
        
        viewModelScope.launch {
            _uploadState.value = UploadState.Uploading
            
            val discussion = OrgDiscussion(
                id = java.util.UUID.randomUUID().toString(),
                orgId = childId,
                authorId = uid,
                authorName = userName,
                title = title,
                content = content,
                timestamp = System.currentTimeMillis(),
                upvotes = 0,
                isPinned = false
            )
            repository.createDiscussion(discussion)
            _uploadState.value = UploadState.Success
        }
    }

    fun deleteDiscussion(discussion: OrgDiscussion) {
        viewModelScope.launch {
            repository.deleteDiscussion(discussion.id, childId)
        }
    }

    // --- Resources ---
    fun uploadResource(title: String, description: String, subject: String, type: String, uri: Uri?, linkUrl: String? = null) {
        val userName = authRepository.getCurrentUser()?.displayName ?: "User"
        
        viewModelScope.launch {
            _uploadState.value = UploadState.Uploading
            
            var finalUrl = linkUrl ?: ""
            
            if (uri != null) {
                val uploadResult = cloudinaryUploadService.uploadFile(uri).getOrNull()
                if (uploadResult != null) {
                    finalUrl = uploadResult.secureUrl
                } else {
                    _uploadState.value = UploadState.Error("Failed to upload file")
                    return@launch
                }
            }
            
            val resource = OrgResource(
                id = java.util.UUID.randomUUID().toString(),
                orgId = childId,
                title = title,
                description = description,
                subject = subject,
                type = type.uppercase(),
                url = finalUrl,
                addedBy = userName,
                timestamp = System.currentTimeMillis()
            )
            repository.addResource(resource)
            _uploadState.value = UploadState.Success
        }
    }

    fun deleteResource(resource: OrgResource) {
        viewModelScope.launch {
            if (resource.url.contains("cloudinary.com")) {
                val publicId = extractCloudinaryPublicId(resource.url)
                if (publicId != null) {
                    val isVideoOrPdf = resource.type.equals("VIDEO", ignoreCase = true) || resource.type.equals("PDF", ignoreCase = true)
                    cloudinaryUploadService.deleteFile(publicId, isVideoOrPdf)
                }
            }
            repository.deleteResource(resource.id, childId)
        }
    }

    // --- Gallery ---
    fun uploadGalleryMedia(albumName: String, uri: Uri) {
        viewModelScope.launch {
            _uploadState.value = UploadState.Uploading
            
            val uploadResult = cloudinaryUploadService.uploadFile(uri).getOrNull()
            if (uploadResult != null) {
                // Check if it's video
                val isVideo = uploadResult.secureUrl.contains("/video/") || 
                             uploadResult.secureUrl.endsWith(".mp4", ignoreCase = true) ||
                             uploadResult.secureUrl.endsWith(".mov", ignoreCase = true)
                             
                val media = OrgGalleryMedia(
                    id = java.util.UUID.randomUUID().toString(),
                    orgId = childId,
                    albumName = albumName,
                    url = uploadResult.secureUrl,
                    isVideo = isVideo,
                    timestamp = System.currentTimeMillis()
                )
                repository.addGalleryMedia(media)
                _uploadState.value = UploadState.Success
            } else {
                _uploadState.value = UploadState.Error("Upload failed")
            }
        }
    }

    fun deleteGalleryMedia(media: OrgGalleryMedia) {
        viewModelScope.launch {
            if (media.url.contains("cloudinary.com")) {
                val publicId = extractCloudinaryPublicId(media.url)
                if (publicId != null) {
                    cloudinaryUploadService.deleteFile(publicId, media.isVideo)
                }
            }
            repository.deleteGalleryMedia(media.id, childId)
        }
    }
    
    fun resetUploadState() {
        _uploadState.value = UploadState.Idle
    }
    
    private fun extractCloudinaryPublicId(url: String): String? {
        try {
            val parts = url.split("/")
            val versionIndex = parts.indexOfFirst { it.matches(Regex("v\\d+")) }
            if (versionIndex != -1 && versionIndex < parts.size - 1) {
                val idWithExtension = parts.subList(versionIndex + 1, parts.size).joinToString("/")
                val dotIndex = idWithExtension.lastIndexOf(".")
                return if (dotIndex != -1) {
                    idWithExtension.substring(0, dotIndex)
                } else {
                    idWithExtension
                }
            }
        } catch (e: Exception) {
            return null
        }
        return null
    }

    // --- Recruitment ---
    fun submitApplication(
        answers: Map<String, String>,
        resumeUri: Uri? = null,
        githubUrl: String = "",
        portfolioUrl: String = ""
    ) {
        val uid = authRepository.getCurrentUser()?.uid ?: return
        val userName = authRepository.getCurrentUser()?.displayName ?: "Applicant"
        val cycle = _currentCycle.value ?: return
        val org = _childOrg.value ?: return
        
        viewModelScope.launch {
            _uploadState.value = UploadState.Uploading
            
            var uploadedResumeUrl = ""
            if (resumeUri != null) {
                val uploadResult = cloudinaryUploadService.uploadFile(resumeUri).getOrNull()
                if (uploadResult != null) {
                    uploadedResumeUrl = uploadResult.secureUrl
                } else {
                    _uploadState.value = UploadState.Error("Failed to upload resume")
                    return@launch
                }
            }
            
            val application = OrgApplication(
                applicationId = java.util.UUID.randomUUID().toString(),
                cycleId = cycle.cycleId,
                userId = uid,
                applicantName = userName,
                organizationId = org.parentId,
                childOrganizationId = childId,
                targetRole = cycle.targetRole,
                answers = answers,
                status = ApplicationStatus.PENDING,
                appliedAt = System.currentTimeMillis(),
                reviewedBy = null,
                reviewedAt = null,
                rejectionReason = "",
                resumeUrl = uploadedResumeUrl,
                githubUrl = githubUrl,
                portfolioUrl = portfolioUrl
            )
            
            repository.applyToOrganization(application).onSuccess {
                _uploadState.value = UploadState.Success
            }.onFailure {
                _uploadState.value = UploadState.Error(it.message ?: "Failed to submit application")
            }
        }
    }
}

sealed class UploadState {
    object Idle : UploadState()
    object Uploading : UploadState()
    object Success : UploadState()
    data class Error(val message: String) : UploadState()
}
