package com.example.nexora.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.ui.components.NexoraBackground
import com.example.nexora.ui.onboarding.steps.AcademicDetailsStep
import com.example.nexora.ui.onboarding.steps.ClubSelectionStep
import com.example.nexora.ui.onboarding.steps.HostelDetailsStep
import com.example.nexora.ui.onboarding.steps.PersonalDetailsStep
import com.example.nexora.ui.onboarding.steps.RoleRequestStep
import com.example.nexora.ui.theme.NexoraHint
import com.example.nexora.ui.theme.NexoraOnBackground
import com.example.nexora.ui.theme.NexoraPrimary
import com.example.nexora.ui.theme.NexoraSecondary

import androidx.compose.ui.tooling.preview.Preview
import com.example.nexora.ui.theme.NexoraTheme

@Composable
fun OnboardingScreen(
    onOnboardingComplete: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val form by viewModel.form.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val currentStep by viewModel.currentStep.collectAsState()

    LaunchedEffect(uiState) {
        when (uiState) {
            is OnboardingUiState.Saved -> {
                viewModel.resetState()
                onOnboardingComplete()
            }
            is OnboardingUiState.Error -> {
                // Error handling is now inside OnboardingScreenContent via snackbar
                viewModel.resetState()
            }
            else -> {}
        }
    }

    OnboardingScreenContent(
        form = form,
        uiState = uiState,
        currentStep = currentStep,
        totalSteps = viewModel.totalSteps,
        onNameChange = viewModel::updateName,
        onRollNumberChange = viewModel::updateRollNumber,
        onBranchChange = viewModel::updateBranch,
        onYearChange = viewModel::updateYear,
        onSectionChange = viewModel::updateSection,
        onDayScholarChange = viewModel::updateIsDayScholar,
        onHostelNameChange = viewModel::updateHostelName,
        onToggleClub = viewModel::toggleClub,
        onToggleRole = viewModel::toggleRole,
        onNext = viewModel::nextStep,
        onBack = viewModel::previousStep,
        onSubmit = viewModel::submitOnboarding
    )
}

@Composable
fun OnboardingScreenContent(
    form: OnboardingFormState,
    uiState: OnboardingUiState,
    currentStep: Int,
    totalSteps: Int,
    onNameChange: (String) -> Unit,
    onRollNumberChange: (String) -> Unit,
    onBranchChange: (String) -> Unit,
    onYearChange: (String) -> Unit,
    onSectionChange: (String) -> Unit,
    onDayScholarChange: (Boolean) -> Unit,
    onHostelNameChange: (String) -> Unit,
    onToggleClub: (String) -> Unit,
    onToggleRole: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarState = remember { SnackbarHostState() }

    LaunchedEffect(uiState) {
        if (uiState is OnboardingUiState.Error) {
            snackbarState.showSnackbar(uiState.message)
        }
    }

    NexoraBackground {
        Box(modifier = modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .padding(top = 56.dp, bottom = 24.dp)
            ) {
                // Header
                Text(
                    text = "✦ NEXORA",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NexoraPrimary,
                    letterSpacing = 3.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Step $currentStep of $totalSteps",
                    fontSize = 12.sp,
                    color = NexoraHint
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Progress bar
                LinearProgressIndicator(
                    progress = { currentStep.toFloat() / totalSteps },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                    color = NexoraPrimary,
                    trackColor = NexoraHint.copy(alpha = 0.2f)
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Animated step content
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        if (targetState > initialState) {
                            slideInHorizontally { it } + fadeIn() togetherWith
                                slideOutHorizontally { -it } + fadeOut()
                        } else {
                            slideInHorizontally { -it } + fadeIn() togetherWith
                                slideOutHorizontally { it } + fadeOut()
                        }
                    },
                    label = "onboarding_step"
                ) { step ->
                    when (step) {
                        1 -> PersonalDetailsStep(
                            form = form,
                            onNameChange = onNameChange,
                            onRollNumberChange = onRollNumberChange,
                            onNext = onNext
                        )
                        2 -> AcademicDetailsStep(
                            form = form,
                            onBranchChange = onBranchChange,
                            onYearChange = onYearChange,
                            onSectionChange = onSectionChange,
                            onNext = onNext,
                            onBack = onBack
                        )
                        3 -> HostelDetailsStep(
                            form = form,
                            onDayScholarChange = onDayScholarChange,
                            onHostelNameChange = onHostelNameChange,
                            onNext = onNext,
                            onBack = onBack
                        )
                        4 -> ClubSelectionStep(
                            form = form,
                            onToggleClub = onToggleClub,
                            onNext = onNext,
                            onBack = onBack
                        )
                        5 -> RoleRequestStep(
                            form = form,
                            onToggleRole = onToggleRole,
                            onSubmit = onSubmit,
                            onBack = onBack,
                            isLoading = uiState is OnboardingUiState.Loading
                        )
                        else -> Box(Modifier.fillMaxSize())
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingScreenPreview() {
    NexoraTheme {
        OnboardingScreenContent(
            form = OnboardingFormState(
                name = "John Doe",
                rollNumber = "21001001001"
            ),
            uiState = OnboardingUiState.Idle,
            currentStep = 1,
            totalSteps = 5,
            onNameChange = {},
            onRollNumberChange = {},
            onBranchChange = {},
            onYearChange = {},
            onSectionChange = {},
            onDayScholarChange = {},
            onHostelNameChange = {},
            onToggleClub = {},
            onToggleRole = {},
            onNext = {},
            onBack = {},
            onSubmit = {}
        )
    }
}
