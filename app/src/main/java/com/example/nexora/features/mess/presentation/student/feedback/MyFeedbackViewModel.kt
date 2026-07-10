package com.example.nexora.features.mess.presentation.student.feedback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.mess.domain.model.Feedback
import com.example.nexora.features.mess.domain.repository.MessRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MyFeedbackUiState(
    val feedbackList: List<Feedback> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class MyFeedbackViewModel @Inject constructor(
    private val repository: MessRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyFeedbackUiState())
    val uiState: StateFlow<MyFeedbackUiState> = _uiState.asStateFlow()

    init {
        loadMyFeedback()
    }

    private fun loadMyFeedback() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val studentId = auth.currentUser?.uid ?: return@launch
            
            val result = repository.getStudentFeedback(studentId)
            if (result.isSuccess) {
                _uiState.update { 
                    it.copy(
                        feedbackList = result.getOrNull()?.sortedByDescending { it.createdAt } ?: emptyList(),
                        isLoading = false
                    ) 
                }
            } else {
                _uiState.update { it.copy(error = result.exceptionOrNull()?.message, isLoading = false) }
            }
        }
    }

    fun deleteFeedback(feedbackId: String) {
        viewModelScope.launch {
            val result = repository.deleteFeedback(feedbackId)
            if (result.isSuccess) {
                _uiState.update { state -> 
                    state.copy(feedbackList = state.feedbackList.filter { it.feedbackId != feedbackId })
                }
            }
        }
    }
}
