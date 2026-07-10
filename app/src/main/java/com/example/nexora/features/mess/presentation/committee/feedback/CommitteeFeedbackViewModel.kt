package com.example.nexora.features.mess.presentation.committee.feedback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.mess.domain.model.Feedback
import com.example.nexora.features.mess.domain.repository.MessRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CommitteeFeedbackUiState(
    val allFeedback: List<Feedback> = emptyList(),
    val filteredFeedback: List<Feedback> = emptyList(),
    val searchQuery: String = "",
    val sortOption: FeedbackSortOption = FeedbackSortOption.LATEST,
    val isLoading: Boolean = true,
    val error: String? = null
)

enum class FeedbackSortOption(val displayName: String) {
    LATEST("Latest"),
    HIGHEST_RATING("Highest Rating"),
    LOWEST_RATING("Lowest Rating"),
    MEAL_TYPE("Meal Type")
}

@HiltViewModel
class CommitteeFeedbackViewModel @Inject constructor(
    private val repository: MessRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CommitteeFeedbackUiState())
    val uiState: StateFlow<CommitteeFeedbackUiState> = _uiState.asStateFlow()

    init {
        loadAllFeedback()
    }

    private fun loadAllFeedback() {
        viewModelScope.launch {
            val result = repository.getAllFeedback()
            if (result.isSuccess) {
                val list = result.getOrNull() ?: emptyList()
                _uiState.update { 
                    it.copy(
                        allFeedback = list,
                        isLoading = false
                    ) 
                }
                applyFiltersAndSort()
            } else {
                _uiState.update { it.copy(error = result.exceptionOrNull()?.message, isLoading = false) }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFiltersAndSort()
    }
    
    fun onSortOptionChanged(option: FeedbackSortOption) {
        _uiState.update { it.copy(sortOption = option) }
        applyFiltersAndSort()
    }

    private fun applyFiltersAndSort() {
        val state = _uiState.value
        
        var filtered = state.allFeedback
        
        if (state.searchQuery.isNotBlank()) {
            val q = state.searchQuery.lowercase()
            filtered = filtered.filter { 
                it.studentName.lowercase().contains(q) || 
                it.rollNumber.lowercase().contains(q)
            }
        }
        
        filtered = when (state.sortOption) {
            FeedbackSortOption.LATEST -> filtered.sortedByDescending { it.createdAt }
            FeedbackSortOption.HIGHEST_RATING -> filtered.sortedByDescending { it.rating }
            FeedbackSortOption.LOWEST_RATING -> filtered.sortedBy { it.rating }
            FeedbackSortOption.MEAL_TYPE -> filtered.sortedBy { it.mealName }
        }
        
        _uiState.update { it.copy(filteredFeedback = filtered) }
    }
}
