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
    val startDate: String = "",
    val endDate: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val registrationDeadlineDate: String = "",
    val registrationDeadlineTime: String = "",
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
                        startDate = event.startDate,
                        endDate = event.endDate,
                        startTime = event.startTime,
                        endTime = event.endTime,
                        registrationDeadlineDate = if (event.registrationDeadline > 0) java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date(event.registrationDeadline)) else "",
                        registrationDeadlineTime = if (event.registrationDeadline > 0) java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date(event.registrationDeadline)) else "",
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
            is EventFormAction.StartDateChanged -> _uiState.update { it.copy(startDate = action.value) }
            is EventFormAction.EndDateChanged -> _uiState.update { it.copy(endDate = action.value) }
            is EventFormAction.StartTimeChanged -> _uiState.update { it.copy(startTime = action.value) }
            is EventFormAction.EndTimeChanged -> _uiState.update { it.copy(endTime = action.value) }
            is EventFormAction.RegistrationDeadlineDateChanged -> _uiState.update { it.copy(registrationDeadlineDate = action.value) }
            is EventFormAction.RegistrationDeadlineTimeChanged -> _uiState.update { it.copy(registrationDeadlineTime = action.value) }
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
            if (state.title.isBlank() || state.startDate.isBlank() || state.endDate.isBlank() || state.startTime.isBlank() || state.endTime.isBlank()) {
                _uiState.update { it.copy(isLoading = false, error = "Please fill all required fields, including end time") }
                return@launch
            }

            // Date validation parsing
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
            val eventStartMillis = try { sdf.parse("${state.startDate} ${state.startTime}")?.time ?: 0L } catch(e: Exception) { 0L }
            val eventEndMillis = try { sdf.parse("${state.endDate} ${state.endTime}")?.time ?: 0L } catch(e: Exception) { 0L }
            val currentTime = System.currentTimeMillis()

            if (eventStartMillis < currentTime + 86400000L) {
                _uiState.update { it.copy(isLoading = false, error = "Event must be created at least 24 hours in advance") }
                return@launch
            }

            if (eventEndMillis <= eventStartMillis) {
                _uiState.update { it.copy(isLoading = false, error = "End time must be after start time") }
                return@launch
            }

            val regDeadlineMillis = if (state.registrationDeadlineDate.isNotBlank() && state.registrationDeadlineTime.isNotBlank()) {
                try { sdf.parse("${state.registrationDeadlineDate} ${state.registrationDeadlineTime}")?.time ?: eventStartMillis } catch(e: Exception) { eventStartMillis }
            } else {
                eventStartMillis
            }

            if (regDeadlineMillis > eventStartMillis) {
                _uiState.update { it.copy(isLoading = false, error = "Registration deadline must be before or exactly at event start time") }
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
                startDate = state.startDate,
                endDate = state.endDate,
                startTime = state.startTime,
                endTime = state.endTime,
                registrationDeadline = regDeadlineMillis,
                maxParticipants = maxParticipants,
                registeredCount = 0, 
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
    data class StartDateChanged(val value: String) : EventFormAction()
    data class EndDateChanged(val value: String) : EventFormAction()
    data class StartTimeChanged(val value: String) : EventFormAction()
    data class EndTimeChanged(val value: String) : EventFormAction()
    data class RegistrationDeadlineDateChanged(val value: String) : EventFormAction()
    data class RegistrationDeadlineTimeChanged(val value: String) : EventFormAction()
    data class MaxParticipantsChanged(val value: String) : EventFormAction()
    data class ContactNameChanged(val value: String) : EventFormAction()
    data class ContactEmailChanged(val value: String) : EventFormAction()
    data class EligibilityChanged(val value: String) : EventFormAction()
    data class RulesChanged(val value: String) : EventFormAction()
    data class BannerUriChanged(val value: Uri?) : EventFormAction()
    object Submit : EventFormAction()
}
