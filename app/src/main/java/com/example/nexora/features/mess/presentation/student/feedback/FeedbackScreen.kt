package com.example.nexora.features.mess.presentation.student.feedback

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.mess.domain.model.Feedback
import com.example.nexora.features.mess.domain.usecase.SubmitFeedbackUseCase
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class FeedbackViewModel @Inject constructor(
    private val submitFeedbackUseCase: SubmitFeedbackUseCase,
    private val auth: FirebaseAuth,
    private val userRepository: com.example.nexora.data.repository.UserRepository
) : ViewModel() {

    fun submitFeedback(mealName: String, rating: Int, comment: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val studentId = auth.currentUser?.uid ?: "anonymous"
            val user = if (studentId != "anonymous") userRepository.getUser(studentId) else null
            
            val feedback = Feedback(
                feedbackId = UUID.randomUUID().toString(),
                studentId = studentId,
                studentName = user?.name ?: "Anonymous",
                rollNumber = user?.rollNumber ?: "N/A",
                branch = user?.branch ?: "N/A",
                year = user?.year?.toIntOrNull() ?: 1,
                section = "",
                hostelStatus = user?.hostelStatus ?: "N/A",
                mealName = mealName,
                rating = rating,
                comment = comment,
                createdAt = System.currentTimeMillis()
            )
            val result = submitFeedbackUseCase(feedback)
            if (result.isSuccess) {
                onSuccess()
            } else {
                onError(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackScreen(
    viewModel: FeedbackViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {}
) {
    var mealName by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Submit Feedback", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = mealName,
                onValueChange = { mealName = it },
                label = { Text("Meal Name (e.g., Breakfast Today)") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Text("Rating", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 1..5) {
                    IconButton(onClick = { rating = i }) {
                        Icon(
                            imageVector = if (i <= rating) Icons.Default.Star else Icons.Outlined.StarOutline,
                            contentDescription = "Star $i",
                            tint = if (i <= rating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Comments") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 5
            )
            
            if (errorMessage != null) {
                Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = {
                    if (rating == 0 || mealName.isBlank()) {
                        errorMessage = "Please provide a meal name and a rating."
                        return@Button
                    }
                    isLoading = true
                    errorMessage = null
                    viewModel.submitFeedback(
                        mealName = mealName,
                        rating = rating,
                        comment = comment,
                        onSuccess = {
                            isLoading = false
                            onNavigateBack()
                        },
                        onError = {
                            isLoading = false
                            errorMessage = it
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Submit Feedback")
                }
            }
        }
    }
}
