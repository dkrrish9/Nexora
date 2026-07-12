package com.example.nexora.features.clubs.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClubsListViewModel @Inject constructor(
    private val repository: ClubsRepository
) : ViewModel() {

    val organizations = repository.observeOrganizations()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        // Sync with firestore on screen load to ensure data is fresh
        viewModelScope.launch {
            repository.syncOrganizations()
        }
    }
}
