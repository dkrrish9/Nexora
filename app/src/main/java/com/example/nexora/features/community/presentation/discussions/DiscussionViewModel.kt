package com.example.nexora.features.community.presentation.discussions

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.community.domain.model.Comment
import com.example.nexora.features.community.domain.model.Discussion
import com.example.nexora.features.community.domain.model.Report
import com.example.nexora.features.community.domain.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DiscussionsUiState(
    val discussions: List<Discussion> = emptyList(),
    val filteredDiscussions: List<Discussion> = emptyList(),
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val sortBy: String = "RECENT", // RECENT, TRENDING
    val currentUserId: String = "",
    val currentUserDisplayName: String = "Student",
    val isModerator: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

data class DiscussionDetailUiState(
    val discussion: Discussion? = null,
    val comments: List<Comment> = emptyList(),
    val currentUserId: String = "",
    val isModerator: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val reportStatusMessage: String? = null
)

@HiltViewModel
class DiscussionViewModel @Inject constructor(
    private val repository: CommunityRepository,
    private val userRepository: UserRepository,
    private val auth: FirebaseAuth,
    private val uploadService: com.example.nexora.features.resources.data.remote.CloudinaryUploadService,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _listUiState = MutableStateFlow(DiscussionsUiState())
    val listUiState: StateFlow<DiscussionsUiState> = _listUiState.asStateFlow()

    private val _detailUiState = MutableStateFlow(DiscussionDetailUiState())
    val detailUiState: StateFlow<DiscussionDetailUiState> = _detailUiState.asStateFlow()

    var fileUploadStatus = MutableStateFlow<String?>(null)
        private set

    init {
        val currentUid = auth.currentUser?.uid ?: ""
        _listUiState.update { it.copy(currentUserId = currentUid) }
        _detailUiState.update { it.copy(currentUserId = currentUid) }

        checkUserRoles(currentUid)
        observeDiscussions()
        
        // If we opened details with id argument
        savedStateHandle.get<String>("id")?.let { id ->
            observeDiscussionDetails(id)
        }
    }

    fun uploadAttachedFile(uri: android.net.Uri, onUploaded: (com.example.nexora.features.resources.data.remote.CloudinaryUploadResult) -> Unit) {
        viewModelScope.launch {
            fileUploadStatus.value = "UPLOADING"
            val result = uploadService.uploadFile(uri)
            result.onSuccess {
                fileUploadStatus.value = null
                onUploaded(it)
            }.onFailure {
                fileUploadStatus.value = "Error: ${it.localizedMessage}"
            }
        }
    }

    fun deleteAttachedFile(publicId: String, isImage: Boolean, onDeleted: () -> Unit) {
        viewModelScope.launch {
            fileUploadStatus.value = "DELETING"
            val result = uploadService.deleteFile(publicId, isImage)
            result.onSuccess {
                fileUploadStatus.value = null
                onDeleted()
            }.onFailure {
                fileUploadStatus.value = "Error: ${it.localizedMessage}"
            }
        }
    }

    private fun checkUserRoles(uid: String) {
        viewModelScope.launch {
            val userProfile = userRepository.getUser(uid)
            val isMod = userProfile?.roles?.any { role ->
                val r = role.lowercase()
                r == "coordinator" || r == "developer" || r == "super_admin"
            } == true
            _listUiState.update { it.copy(isModerator = isMod, currentUserDisplayName = userProfile?.name ?: "Student") }
            _detailUiState.update { it.copy(isModerator = isMod) }
        }
    }

    private fun observeDiscussions() {
        repository.getDiscussions()
            .onStart { _listUiState.update { it.copy(isLoading = true) } }
            .onEach { list ->
                _listUiState.update { state ->
                    state.copy(
                        discussions = list,
                        isLoading = false
                    )
                }
                applyFilters()
            }
            .catch { e ->
                _listUiState.update { it.copy(errorMessage = e.message, isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    fun observeDiscussionDetails(id: String) {
        viewModelScope.launch {
            val uid = auth.currentUser?.uid
            if (uid != null) {
                repository.incrementViewCount(id, uid)
            }
            _detailUiState.update { it.copy(isLoading = true) }
            val disc = repository.getDiscussion(id)
            if (disc != null) {
                // Fetch comments
                repository.getComments(id).collect { commentsList ->
                    _detailUiState.update { state ->
                        state.copy(
                            discussion = disc,
                            comments = commentsList,
                            isLoading = false
                        )
                    }
                }
            } else {
                _detailUiState.update { it.copy(errorMessage = "Post not found", isLoading = false) }
            }
        }
    }

    fun setCategory(category: String) {
        _listUiState.update { it.copy(selectedCategory = category) }
        applyFilters()
    }

    fun setSearchQuery(query: String) {
        _listUiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    fun setSortBy(sort: String) {
        _listUiState.update { it.copy(sortBy = sort) }
        applyFilters()
    }

    private fun applyFilters() {
        val state = _listUiState.value
        var list = state.discussions

        // Category Filter
        if (state.selectedCategory != "All") {
            list = list.filter { it.category.equals(state.selectedCategory, ignoreCase = true) }
        }

        // Search Filter
        if (state.searchQuery.isNotBlank()) {
            list = list.filter {
                it.title.contains(state.searchQuery, ignoreCase = true) ||
                        it.content.contains(state.searchQuery, ignoreCase = true) ||
                        it.tags.any { tag -> tag.contains(state.searchQuery, ignoreCase = true) }
            }
        }

        // Sorting
        list = if (state.sortBy == "TRENDING") {
            // Trending formula: Upvotes + Views + Activity (approx. based on upvotes + viewCount)
            list.sortedWith(compareByDescending<Discussion> { it.isPinned }.thenByDescending { it.upvotes + it.viewCount })
        } else {
            list.sortedWith(compareByDescending<Discussion> { it.isPinned }.thenByDescending { it.timestamp })
        }

        _listUiState.update { it.copy(filteredDiscussions = list) }
    }

    // --- Actions ---
    fun toggleLike(discussionId: String) {
        val uid = auth.currentUser?.uid ?: return
        
        // Optimistic update for list state
        _listUiState.update { state ->
            val updatedDiscussions = state.discussions.map { doc ->
                if (doc.id == discussionId) {
                    val isLiked = doc.likedBy.contains(uid)
                    val newLikedBy = if (isLiked) doc.likedBy - uid else doc.likedBy + uid
                    val newLikes = if (isLiked) doc.upvotes - 1 else doc.upvotes + 1
                    doc.copy(likedBy = newLikedBy, upvotes = newLikes)
                } else doc
            }
            state.copy(discussions = updatedDiscussions, filteredDiscussions = updatedDiscussions)
        }
        
        // Optimistic update for detail state
        _detailUiState.update { state ->
            val doc = state.discussion
            if (doc != null && doc.id == discussionId) {
                val isLiked = doc.likedBy.contains(uid)
                val newLikedBy = if (isLiked) doc.likedBy - uid else doc.likedBy + uid
                val newLikes = if (isLiked) doc.upvotes - 1 else doc.upvotes + 1
                state.copy(discussion = doc.copy(likedBy = newLikedBy, upvotes = newLikes))
            } else state
        }
        
        viewModelScope.launch {
            repository.toggleLikeDiscussion(discussionId, uid)
        }
    }

    fun voteInPoll(discussionId: String, optionIndex: Int) {
        viewModelScope.launch {
            repository.voteInPoll(discussionId, optionIndex, auth.currentUser?.uid ?: "")
            // Refresh detail state
            observeDiscussionDetails(discussionId)
        }
    }

    fun deleteDiscussion(id: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteDiscussion(id)
            onDeleted()
        }
    }

    fun togglePin(id: String, currentPinned: Boolean) {
        if (!currentPinned) {
            val pinnedCount = _listUiState.value.discussions.count { it.isPinned }
            if (pinnedCount >= 3) {
                val errorMsg = "You can pin a maximum of 3 discussions. Please unpin an existing discussion before pinning another."
                _listUiState.update { it.copy(errorMessage = errorMsg) }
                _detailUiState.update { it.copy(errorMessage = errorMsg) }
                return
            }
        }
        viewModelScope.launch {
            val result = repository.pinDiscussion(id, !currentPinned)
            result.onFailure { error ->
                val msg = error.localizedMessage ?: "Failed to pin discussion"
                _listUiState.update { it.copy(errorMessage = msg) }
                _detailUiState.update { it.copy(errorMessage = msg) }
            }.onSuccess {
                _detailUiState.value.discussion?.let {
                    if (it.id == id) {
                        _detailUiState.update { state -> state.copy(discussion = state.discussion?.copy(isPinned = !currentPinned)) }
                    }
                }
            }
        }
    }

    fun clearErrorMessage() {
        _listUiState.update { it.copy(errorMessage = null) }
        _detailUiState.update { it.copy(errorMessage = null) }
    }

    fun toggleLock(id: String, currentLocked: Boolean) {
        viewModelScope.launch {
            repository.lockDiscussion(id, !currentLocked)
            _detailUiState.value.discussion?.let {
                if (it.id == id) {
                    _detailUiState.update { state -> state.copy(discussion = state.discussion?.copy(isLocked = !currentLocked)) }
                }
            }
        }
    }

    fun submitComment(content: String, parentId: String? = null) {
        val detailState = _detailUiState.value
        val disc = detailState.discussion ?: return
        
        viewModelScope.launch {
            val user = userRepository.getUser(auth.currentUser?.uid ?: "")
            val comment = Comment(
                discussionId = disc.id,
                parentId = parentId,
                content = content,
                authorId = user?.uid ?: "",
                authorName = user?.name ?: "Student",
                timestamp = System.currentTimeMillis()
            )
            repository.createComment(comment)
        }
    }

    fun toggleCommentLike(commentId: String) {
        val uid = auth.currentUser?.uid ?: return
        
        // Optimistic update for detail state comments
        _detailUiState.update { state ->
            // Helper function to update nested replies
            fun updateNestedComments(comments: List<Comment>): List<Comment> {
                return comments.map { c ->
                    if (c.id == commentId) {
                        val isLiked = c.likedBy.contains(uid)
                        val newLikedBy = if (isLiked) c.likedBy - uid else c.likedBy + uid
                        val newLikes = if (isLiked) c.upvotes - 1 else c.upvotes + 1
                        c.copy(likedBy = newLikedBy, upvotes = newLikes)
                    } else if (c.replies.isNotEmpty()) {
                        c.copy(replies = updateNestedComments(c.replies))
                    } else {
                        c
                    }
                }
            }
            state.copy(comments = updateNestedComments(state.comments))
        }

        viewModelScope.launch {
            repository.toggleLikeComment(commentId, uid)
        }
    }

    fun deleteComment(commentId: String, discussionId: String) {
        viewModelScope.launch {
            repository.deleteComment(commentId, discussionId)
        }
    }

    fun reportDiscussion(discussionId: String, reason: String) {
        val uid = auth.currentUser?.uid ?: return
        
        // Optimistic update
        _listUiState.update { state ->
            val updated = state.discussions.map { doc ->
                if (doc.id == discussionId) {
                    val newReportedBy = if (reason == "Undo") doc.reportedBy - uid else doc.reportedBy + uid
                    doc.copy(reportedBy = newReportedBy)
                } else doc
            }
            state.copy(discussions = updated, filteredDiscussions = updated)
        }
        _detailUiState.update { state ->
            val doc = state.discussion
            if (doc != null && doc.id == discussionId) {
                val newReportedBy = if (reason == "Undo") doc.reportedBy - uid else doc.reportedBy + uid
                state.copy(discussion = doc.copy(reportedBy = newReportedBy))
            } else state
        }

        viewModelScope.launch {
            val res = repository.submitReport(
                Report(
                    targetId = discussionId,
                    targetType = "DISCUSSION",
                    reportedById = auth.currentUser?.uid ?: "",
                    reason = reason,
                    timestamp = System.currentTimeMillis()
                )
            )
            if (res.isSuccess) {
                _detailUiState.update { it.copy(reportStatusMessage = "Discussion reported successfully.") }
            } else {
                _detailUiState.update { it.copy(reportStatusMessage = "Failed to submit report.") }
            }
        }
    }

    fun reportComment(commentId: String, reason: String) {
        val uid = auth.currentUser?.uid ?: return
        
        // Optimistic update
        _detailUiState.update { state ->
            fun updateNestedComments(comments: List<Comment>): List<Comment> {
                return comments.map { c ->
                    if (c.id == commentId) {
                        val newReportedBy = if (reason == "Undo") c.reportedBy - uid else c.reportedBy + uid
                        c.copy(reportedBy = newReportedBy)
                    } else if (c.replies.isNotEmpty()) {
                        c.copy(replies = updateNestedComments(c.replies))
                    } else {
                        c
                    }
                }
            }
            state.copy(comments = updateNestedComments(state.comments))
        }

        viewModelScope.launch {
            val discussionId = _detailUiState.value.discussion?.id ?: return@launch
            val res = repository.submitReport(
                Report(
                    targetId = commentId,
                    targetType = "COMMENT",
                    parentTargetId = discussionId,
                    reportedById = auth.currentUser?.uid ?: "",
                    reason = reason,
                    timestamp = System.currentTimeMillis()
                )
            )
            if (res.isSuccess) {
                _detailUiState.update { it.copy(reportStatusMessage = "Comment reported successfully.") }
            } else {
                _detailUiState.update { it.copy(reportStatusMessage = "Failed to submit report.") }
            }
        }
    }

    fun clearReportStatusMessage() {
        _detailUiState.update { it.copy(reportStatusMessage = null) }
    }

    fun createPost(
        title: String,
        content: String,
        category: String,
        tags: List<String>,
        imageUrl: String,
        pdfUrl: String,
        pollOptions: List<String>,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val uid = auth.currentUser?.uid ?: ""
            val user = userRepository.getUser(uid)
            val discussion = Discussion(
                title = title,
                content = content,
                authorId = uid,
                authorName = user?.name ?: "Student",
                authorReputation = user?.communityReputation ?: 0,
                authorAvatarUrl = "", // Set up default avatar representation
                category = category,
                timestamp = System.currentTimeMillis(),
                tags = tags,
                imageUrl = imageUrl,
                pdfUrl = pdfUrl,
                pollOptions = pollOptions,
                pollVotes = if (pollOptions.isNotEmpty()) pollOptions.indices.associate { it.toString() to emptyList<String>() } else emptyMap()
            )
            repository.createDiscussion(discussion)
            onSuccess()
        }
    }
}
