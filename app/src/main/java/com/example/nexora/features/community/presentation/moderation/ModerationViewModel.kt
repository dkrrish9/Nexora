package com.example.nexora.features.community.presentation.moderation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.community.domain.model.Report
import com.example.nexora.features.community.domain.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.FirebaseFirestore
import com.example.nexora.features.community.domain.model.Comment
import javax.inject.Inject

data class ModerationUiState(
    val reports: List<Report> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class ModerationViewModel @Inject constructor(
    private val repository: CommunityRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ModerationUiState())
    val uiState: StateFlow<ModerationUiState> = _uiState.asStateFlow()

    init {
        observeReports()
    }

    private fun observeReports() {
        repository.getReports()
            .onStart { _uiState.update { it.copy(isLoading = true) } }
            .onEach { list ->
                _uiState.update {
                    it.copy(
                        reports = list.filter { it.status == "PENDING" },
                        isLoading = false
                    )
                }
            }
            .catch { e ->
                _uiState.update { it.copy(errorMessage = e.message, isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    fun deleteContent(reportId: String, reason: String) {
        viewModelScope.launch {
            repository.handleReport(reportId, "DELETE", reason)
        }
    }

    fun getDiscussionIdForComment(commentId: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                val db = FirebaseFirestore.getInstance()
                val snapshot = db.collection("comments").document(commentId).get().await()
                val comment = snapshot.toObject(Comment::class.java)
                onResult(comment?.discussionId)
            } catch(e: Exception) {
                onResult(null)
            }
        }
    }

    fun dismissReport(reportId: String, reason: String) {
        viewModelScope.launch {
            repository.handleReport(reportId, "RESOLVE", reason)
        }
    }
}
