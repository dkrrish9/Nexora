package com.example.nexora.features.community.presentation.marketplace

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.community.domain.model.MarketplaceListing
import com.example.nexora.features.community.domain.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MarketplaceUiState(
    val listings: List<MarketplaceListing> = emptyList(),
    val filteredListings: List<MarketplaceListing> = emptyList(),
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val currentUserId: String = "",
    val currentUserHostel: String = "",
    val currentUserDisplayName: String = "Student",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

data class MarketplaceDetailUiState(
    val listing: MarketplaceListing? = null,
    val currentUserId: String = "",
    val interestedUsers: List<com.example.nexora.data.model.User> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class MarketplaceViewModel @Inject constructor(
    private val repository: CommunityRepository,
    private val userRepository: UserRepository,
    private val auth: FirebaseAuth,
    private val uploadService: com.example.nexora.features.resources.data.remote.CloudinaryUploadService,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _listUiState = MutableStateFlow(MarketplaceUiState())
    val listUiState: StateFlow<MarketplaceUiState> = _listUiState.asStateFlow()

    private val _detailUiState = MutableStateFlow(MarketplaceDetailUiState())
    val detailUiState: StateFlow<MarketplaceDetailUiState> = _detailUiState.asStateFlow()

    var imageUploadStatus = MutableStateFlow<String?>(null)
        private set

    init {
        val currentUid = auth.currentUser?.uid ?: ""
        _listUiState.update { it.copy(currentUserId = currentUid) }
        _detailUiState.update { it.copy(currentUserId = currentUid) }

        fetchUserInfo(currentUid)
        observeListings()

        savedStateHandle.get<String>("id")?.let { id ->
            observeListingDetails(id)
        }
    }

    private fun fetchUserInfo(uid: String) {
        viewModelScope.launch {
            val user = userRepository.getUser(uid)
            _listUiState.update {
                it.copy(
                    currentUserDisplayName = user?.name ?: "Student",
                    currentUserHostel = user?.hostelStatus ?: ""
                )
            }
        }
    }

    private fun observeListings() {
        repository.getMarketplaceListings()
            .onStart { _listUiState.update { it.copy(isLoading = true) } }
            .onEach { list ->
                _listUiState.update { state ->
                    state.copy(
                        listings = list,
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

    fun observeListingDetails(id: String) {
        viewModelScope.launch {
            _detailUiState.update { it.copy(isLoading = true) }
            val listing = repository.getMarketplaceListing(id)
            if (listing != null) {
                repository.getMarketplaceListings().collect { list ->
                    val updated = list.firstOrNull { it.id == id } ?: listing
                    val interestedUsersList = mutableListOf<com.example.nexora.data.model.User>()
                    for (userId in updated.interestedUserIds) {
                        val user = userRepository.getUser(userId)
                        if (user != null) interestedUsersList.add(user)
                    }
                    _detailUiState.update { state ->
                        state.copy(
                            listing = updated,
                            interestedUsers = interestedUsersList,
                            isLoading = false
                        )
                    }
                }
            } else {
                _detailUiState.update { it.copy(errorMessage = "Listing not found", isLoading = false) }
            }
        }
    }

    fun setCategory(cat: String) {
        _listUiState.update { it.copy(selectedCategory = cat) }
        applyFilters()
    }

    fun setSearchQuery(query: String) {
        _listUiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    private fun applyFilters() {
        val state = _listUiState.value
        var list = state.listings

        // Search
        if (state.searchQuery.isNotBlank()) {
            list = list.filter {
                it.title.contains(state.searchQuery, ignoreCase = true) ||
                        it.description.contains(state.searchQuery, ignoreCase = true) ||
                        it.sellerName.contains(state.searchQuery, ignoreCase = true) ||
                        it.category.contains(state.searchQuery, ignoreCase = true)
            }
        }

        // Category
        if (state.selectedCategory != "All") {
            list = list.filter { it.category.replace(" ", "_").equals(state.selectedCategory.replace(" ", "_"), ignoreCase = true) }
        }

        _listUiState.update { it.copy(filteredListings = list) }
    }

    // --- Actions ---
    fun uploadListingImage(uri: android.net.Uri, onUploaded: (String) -> Unit) {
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

    fun createListing(
        title: String,
        description: String,
        imageUrls: List<String>,
        price: Double,
        category: String,
        condition: String,
        contact: String,
        sellerContactNumber: String,
        otherContactDetails: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val uid = auth.currentUser?.uid ?: ""
            val name = _listUiState.value.currentUserDisplayName
            val hostel = _listUiState.value.currentUserHostel
            
            val listing = MarketplaceListing(
                title = title,
                description = description,
                imageUrls = imageUrls,
                price = price,
                category = category,
                condition = condition,
                sellerId = uid,
                sellerName = name,
                sellerHostel = hostel,
                sellerContactNumber = sellerContactNumber,
                otherContactDetails = otherContactDetails,
                status = "AVAILABLE",
                timestamp = System.currentTimeMillis()
            )
            repository.createMarketplaceListing(listing)
            onSuccess()
        }
    }

    fun toggleInterest(listingId: String) {
        viewModelScope.launch {
            repository.toggleMarketplaceInterest(listingId, auth.currentUser?.uid ?: "")
        }
    }

    fun markSold(listingId: String, sold: Boolean) {
        viewModelScope.launch {
            repository.markListingSold(listingId, sold)
            _detailUiState.value.listing?.let {
                if (it.id == listingId) {
                    _detailUiState.update { state -> state.copy(listing = state.listing?.copy(status = if (sold) "SOLD" else "AVAILABLE")) }
                }
            }
        }
    }

    fun deleteListing(listingId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteMarketplaceListing(listingId)
            onDeleted()
        }
    }

    fun reportListing(listingId: String, reason: String) {
        viewModelScope.launch {
            repository.submitReport(
                com.example.nexora.features.community.domain.model.Report(
                    targetId = listingId,
                    targetType = "MARKETPLACE",
                    reportedById = auth.currentUser?.uid ?: "",
                    reason = reason,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }
}
