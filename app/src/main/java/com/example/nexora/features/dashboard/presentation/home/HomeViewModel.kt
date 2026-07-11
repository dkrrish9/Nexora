package com.example.nexora.features.dashboard.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.dashboard.domain.usecase.GetDashboardDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getDashboardDataUseCase: GetDashboardDataUseCase,
    private val clubsRepository: ClubsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
        loadClubs()
    }

    private fun loadClubs() {
        viewModelScope.launch {
            clubsRepository.observeJoinedClubIds().combine(clubsRepository.observeClubs()) { joinedIds, allClubs ->
                allClubs.filter { it.id in joinedIds }
            }.collectLatest { joinedClubs ->
                _uiState.update { it.copy(joinedClubs = joinedClubs) }
            }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isError = false) }
            val result = getDashboardDataUseCase()
            result.onSuccess { data ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        greeting = data.greeting,
                        classes = data.classes,
                        assignments = data.assignments,
                        attendance = data.attendance,
                        messMenu = data.messMenu,
                        events = data.events,
                        weather = data.weather,
                        announcements = data.announcements
                    )
                }
            }.onFailure {
                _uiState.update { it.copy(isLoading = false, isError = true) }
            }
        }
    }
}
