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
import com.example.nexora.data.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getDashboardDataUseCase: GetDashboardDataUseCase,
    private val userRepository: UserRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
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
                
                // Check if user is developer
                val uid = auth.currentUser?.uid
                if (uid != null) {
                    val user = userRepository.getUser(uid)
                    if (user != null && user.roles.contains("Developer")) {
                        _uiState.update { it.copy(isDeveloper = true) }
                    }
                }
            }.onFailure {
                _uiState.update { it.copy(isLoading = false, isError = true) }
            }
        }
    }
}
