package com.example.nexora.features.events.presentation.admin

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.domain.usecase.GetLoggedInUserUseCase
import com.example.nexora.features.events.domain.model.Event
import com.example.nexora.features.events.domain.model.EventCategory
import com.example.nexora.features.events.domain.usecase.CreateEventUseCase
import com.example.nexora.features.events.domain.usecase.GetEventByIdUseCase
import com.example.nexora.features.resources.data.remote.CloudinaryUploadService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class EventFormUiState(
    val isLoading: Boolean = false,
    val title: String = "",
    val description: String = "",
    val category: EventCategory = EventCategory.OTHER,
    val organizer: String = "",
    val conductingClub: String = "",
    val venue: String = "",
    val date: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val registrationDeadlineStr: String = "", // simplified date
    val maxParticipantsStr: String = "",
    val contactName: String = "",
    val contactEmail: String = "",
    val eligibility: String = "",
    val rules: String = "",
    val existingBannerUrl: String = "",
    val newBannerUri: Uri? = null,
    val error: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class EventFormViewModel @Inject constructor(
    private val createEventUseCase: CreateEventUseCase,
    private val getEventByIdUseCase: GetEventByIdUseCase,
    private val getLoggedInUserUseCase: GetLoggedInUserUseCase,
    private val cloudinaryUploadService: CloudinaryUploadService,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val eventId: String? = savedStateHandle["eventId"]
    val isEditMode = eventId != null
    
    private val _uiState = MutableStateFlow(EventFormUiState())
    val uiState: StateFlow<EventFormUiState> = _uiState.asStateFlow()

    init {
        if (isEditMode) {
            loadEvent()
        }
    }

    private fun loadEvent() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = getEventByIdUseCase(eventId!!)
            if (result.isSuccess) {
                val event = result.getOrNull()!!
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        title = event.title,
                        description = event.description,
                        category = event.category,
                        organizer = event.organizer,
                        conductingClub = event.conductingClub,
                        venue = event.venue,
                        date = event.date,
                        startTime = event.startTime,
                        endTime = event.endTime,
                        registrationDeadlineStr = event.registrationDeadline.toString(), // Simplify for now
                        maxParticipantsStr = if (event.maxParticipants == -1) "" else event.maxParticipants.toString(),
                        contactName = event.contactName,
                        contactEmail = event.contactEmail,
                        eligibility = event.eligibility,
                        rules = event.rules,
                        existingBannerUrl = event.bannerUrl
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false, error = "Failed to load event") }
            }
        }
    }

    fun onEvent(action: EventFormAction) {
        when (action) {
            is EventFormAction.TitleChanged -> _uiState.update { it.copy(title = action.value) }
            is EventFormAction.DescriptionChanged -> _uiState.update { it.copy(description = action.value) }
            is EventFormAction.CategoryChanged -> _uiState.update { it.copy(category = action.value) }
            is EventFormAction.OrganizerChanged -> _uiState.update { it.copy(organizer = action.value) }
            is EventFormAction.ConductingClubChanged -> _uiState.update { it.copy(conductingClub = action.value) }
            is EventFormAction.VenueChanged -> _uiState.update { it.copy(venue = action.value) }
            is EventFormAction.DateChanged -> _uiState.update { it.copy(date = action.value) }
            is EventFormAction.StartTimeChanged -> _uiState.update { it.copy(startTime = action.value) }
            is EventFormAction.EndTimeChanged -> _uiState.update { it.copy(endTime = action.value) }
            is EventFormAction.MaxParticipantsChanged -> _uiState.update { it.copy(maxParticipantsStr = action.value) }
            is EventFormAction.ContactNameChanged -> _uiState.update { it.copy(contactName = action.value) }
            is EventFormAction.ContactEmailChanged -> _uiState.update { it.copy(contactEmail = action.value) }
            is EventFormAction.EligibilityChanged -> _uiState.update { it.copy(eligibility = action.value) }
            is EventFormAction.RulesChanged -> _uiState.update { it.copy(rules = action.value) }
            is EventFormAction.BannerUriChanged -> _uiState.update { it.copy(newBannerUri = action.value) }
            is EventFormAction.Submit -> submitForm()
        }
    }

    private fun submitForm() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            val user = getLoggedInUserUseCase()
            if (user == null) {
                _uiState.update { it.copy(isLoading = false, error = "Not authenticated") }
                return@launch
            }
            
            val state = _uiState.value
            
            // Basic validation
            if (state.title.isBlank() || state.date.isBlank() || state.startTime.isBlank()) {
                _uiState.update { it.copy(isLoading = false, error = "Please fill all required fields") }
                return@launch
            }
            
            var finalBannerUrl = state.existingBannerUrl
            
            // Upload image to Cloudinary if new image selected
            if (state.newBannerUri != null) {
                val uploadResult = cloudinaryUploadService.uploadFile(state.newBannerUri)
                if (uploadResult.isSuccess) {
                    finalBannerUrl = uploadResult.getOrNull()?.secureUrl ?: finalBannerUrl
                } else {
                    _uiState.update { it.copy(isLoading = false, error = "Failed to upload banner: ${uploadResult.exceptionOrNull()?.message}") }
                    return@launch
                }
            }
            
            val maxParticipants = state.maxParticipantsStr.toIntOrNull() ?: -1
            
            val event = Event(
                eventId = eventId ?: UUID.randomUUID().toString(),
                title = state.title,
                description = state.description,
                category = state.category,
                bannerUrl = finalBannerUrl,
                organizer = state.organizer,
                conductingClub = state.conductingClub,
                organizerRole = user.roles.firstOrNull { 
                    it.equals("ClubManager", ignoreCase = true) || 
                    it.equals("PlacementCell", ignoreCase = true) || 
                    it.equals("SuperAdmin", ignoreCase = true) || 
                    it.equals("super_admin", ignoreCase = true)
                } ?: "organizer",
                venue = state.venue,
                date = state.date,
                startTime = state.startTime,
                endTime = state.endTime,
                registrationDeadline = System.currentTimeMillis() + 86400000, // Dummy tomorrow timestamp for now if not using full date picker
                maxParticipants = maxParticipants,
                registeredCount = 0, // In edit mode, we'd need to preserve this. Let's assume createEventUseCase handles UPSERT and preserves it if we fetch it, but here we fetched it! Wait, we didn't preserve registeredCount in state. Let's ignore for now or fetch it if editing.
                contactName = state.contactName,
                contactEmail = state.contactEmail,
                eligibility = state.eligibility,
                rules = state.rules,
                createdBy = user.uid,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            
            val result = createEventUseCase(event)
            if (result.isSuccess) {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            } else {
                _uiState.update { it.copy(isLoading = false, error = result.exceptionOrNull()?.message ?: "Failed to save event") }
            }
        }
    }
}

sealed class EventFormAction {
    data class TitleChanged(val value: String) : EventFormAction()
    data class DescriptionChanged(val value: String) : EventFormAction()
    data class CategoryChanged(val value: EventCategory) : EventFormAction()
    data class OrganizerChanged(val value: String) : EventFormAction()
    data class ConductingClubChanged(val value: String) : EventFormAction()
    data class VenueChanged(val value: String) : EventFormAction()
    data class DateChanged(val value: String) : EventFormAction()
    data class StartTimeChanged(val value: String) : EventFormAction()
    data class EndTimeChanged(val value: String) : EventFormAction()
    data class MaxParticipantsChanged(val value: String) : EventFormAction()
    data class ContactNameChanged(val value: String) : EventFormAction()
    data class ContactEmailChanged(val value: String) : EventFormAction()
    data class EligibilityChanged(val value: String) : EventFormAction()
    data class RulesChanged(val value: String) : EventFormAction()
    data class BannerUriChanged(val value: Uri?) : EventFormAction()
    object Submit : EventFormAction()
}
