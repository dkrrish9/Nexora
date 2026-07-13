package com.example.nexora.features.community.presentation.lostfound

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.community.domain.model.ClaimRequest
import com.example.nexora.features.community.domain.model.LostFoundItem
import com.example.nexora.features.community.domain.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LostFoundUiState(
    val items: List<LostFoundItem> = emptyList(),
    val filteredItems: List<LostFoundItem> = emptyList(),
    val selectedFilter: String = "ALL", // ALL, LOST, FOUND, RESOLVED, MY_POSTS, TODAY, WEEK
    val searchQuery: String = "",
    val currentUserId: String = "",
    val currentUserDisplayName: String = "Student",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

data class LostFoundDetailUiState(
    val item: LostFoundItem? = null,
    val currentUserId: String = "",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class LostFoundViewModel @Inject constructor(
    private val repository: CommunityRepository,
    private val userRepository: UserRepository,
    private val auth: FirebaseAuth,
    private val uploadService: com.example.nexora.features.resources.data.remote.CloudinaryUploadService,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _listUiState = MutableStateFlow(LostFoundUiState())
    val listUiState: StateFlow<LostFoundUiState> = _listUiState.asStateFlow()

    private val _detailUiState = MutableStateFlow(LostFoundDetailUiState())
    val detailUiState: StateFlow<LostFoundDetailUiState> = _detailUiState.asStateFlow()

    var imageUploadStatus = MutableStateFlow<String?>(null)
        private set

    init {
        val currentUid = auth.currentUser?.uid ?: ""
        _listUiState.update { it.copy(currentUserId = currentUid) }
        _detailUiState.update { it.copy(currentUserId = currentUid) }

        fetchUserInfo(currentUid)
        observeItems()

        savedStateHandle.get<String>("id")?.let { id ->
            observeItemDetails(id)
        }
    }

    private fun fetchUserInfo(uid: String) {
        viewModelScope.launch {
            val user = userRepository.getUser(uid)
            _listUiState.update { it.copy(currentUserDisplayName = user?.name ?: "Student") }
        }
    }

    private fun observeItems() {
        repository.getLostFoundItems()
            .onStart { _listUiState.update { it.copy(isLoading = true) } }
            .onEach { list ->
                _listUiState.update { state ->
                    state.copy(
                        items = list,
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

    fun observeItemDetails(id: String) {
        viewModelScope.launch {
            _detailUiState.update { it.copy(isLoading = true) }
            val item = repository.getLostFoundItem(id)
            if (item != null) {
                // Periodically observe item changes or let flow handle.
                // Since startSyncing updates DAO, we can listen to database or repository get flow.
                // For detail, we can read directly since real-time syncing is done by snapshotListener.
                // To keep it simple, we listen to the complete list flow and extract the item.
                repository.getLostFoundItems().collect { list ->
                    val updated = list.firstOrNull { it.id == id } ?: item
                    _detailUiState.update { state ->
                        state.copy(
                            item = updated,
                            isLoading = false
                        )
                    }
                }
            } else {
                _detailUiState.update { it.copy(errorMessage = "Item not found", isLoading = false) }
            }
        }
    }

    fun setFilter(filter: String) {
        _listUiState.update { it.copy(selectedFilter = filter) }
        applyFilters()
    }

    fun setSearchQuery(query: String) {
        _listUiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    private fun applyFilters() {
        val state = _listUiState.value
        var list = state.items

        // Search Filter
        if (state.searchQuery.isNotBlank()) {
            list = list.filter {
                it.title.contains(state.searchQuery, ignoreCase = true) ||
                        it.description.contains(state.searchQuery, ignoreCase = true) ||
                        it.location.contains(state.searchQuery, ignoreCase = true) ||
                        it.category.contains(state.searchQuery, ignoreCase = true)
            }
        }

        // Category/Status Filters
        list = when (state.selectedFilter) {
            "LOST" -> list.filter { it.isLost && it.status == "ACTIVE" }
            "FOUND" -> list.filter { !it.isLost && it.status == "ACTIVE" }
            "RESOLVED" -> list.filter { it.status == "RESOLVED" }
            "MY_POSTS" -> list.filter { it.reporterId == state.currentUserId }
            "TODAY" -> {
                // Check if reported today (we can check if date contains today's format or estimate)
                // For robust caching, we can filter using date
                list
            }
            "WEEK" -> {
                list
            }
            else -> list // ALL
        }

        _listUiState.update { it.copy(filteredItems = list) }
    }

    // --- Actions ---
    fun uploadItemImage(uri: android.net.Uri, onUploaded: (String) -> Unit) {
        viewModelScope.launch {
            imageUploadStatus.value = "UPLOADING"
            val result = uploadService.uploadFile(uri)
            result.onSuccess {
                imageUploadStatus.value = null
                onUploaded(it.secureUrl)
            }.onFailure {
                imageUploadStatus.value = "Error: ${it.localizedMessage}"
            }
        }
    }

    fun createLostFoundItem(
        title: String,
        description: String,
        imageUrl: String,
        location: String,
        date: String,
        category: String,
        isLost: Boolean,
        contactDetails: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val uid = auth.currentUser?.uid ?: ""
            val displayName = _listUiState.value.currentUserDisplayName
            
            val item = LostFoundItem(
                title = title,
                description = description,
                imageUrl = imageUrl,
                location = location,
                date = date,
                category = category,
                isLost = isLost,
                contactDetails = contactDetails,
                status = "ACTIVE",
                reporterId = uid,
                reporterName = displayName,
                timestamp = System.currentTimeMillis()
            )
            repository.createLostFoundItem(item)
            onSuccess()
        }
    }

    fun submitClaim(itemId: String, message: String) {
        viewModelScope.launch {
            val request = ClaimRequest(
                userId = auth.currentUser?.uid ?: "",
                userName = auth.currentUser?.displayName ?: "Student",
                message = message,
                timestamp = System.currentTimeMillis(),
                status = "PENDING"
            )
            repository.submitClaimRequest(itemId, request)
        }
    }

    fun respondToClaim(itemId: String, requesterId: String, approve: Boolean) {
        viewModelScope.launch {
            val status = if (approve) "APPROVED" else "REJECTED"
            repository.updateClaimStatus(itemId, requesterId, status)
        }
    }

    fun deleteItem(id: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteLostFoundItem(id)
            onDeleted()
        }
    }
}
