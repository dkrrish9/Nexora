package com.example.nexora.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.domain.usecase.ForgotPasswordUseCase
import com.example.nexora.domain.usecase.GetCurrentUserUseCase
import com.example.nexora.domain.usecase.LoginUseCase
import com.example.nexora.domain.usecase.LoginWithGoogleUseCase
import com.example.nexora.domain.usecase.LogoutUseCase
import com.example.nexora.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthUiState {
    data object Idle : AuthUiState()
    data object Loading : AuthUiState()
    data class Success(val message: String = "", val hasProfile: Boolean = true) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

/** Describes where Splash should navigate after auth check */
sealed class SplashDestination {
    data object Checking : SplashDestination()
    data object Login : SplashDestination()
    data object Onboarding : SplashDestination()
    data object Dashboard : SplashDestination()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val loginWithGoogleUseCase: LoginWithGoogleUseCase,
    private val registerUseCase: RegisterUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val forgotPasswordUseCase: ForgotPasswordUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _splashDestination = MutableStateFlow<SplashDestination>(SplashDestination.Checking)
    val splashDestination: StateFlow<SplashDestination> = _splashDestination.asStateFlow()

    fun checkAuthState() {
        viewModelScope.launch {
            _splashDestination.value = SplashDestination.Checking
            val (isLoggedIn, hasProfile) = getCurrentUserUseCase()
            _splashDestination.value = when {
                !isLoggedIn -> SplashDestination.Login
                !hasProfile -> SplashDestination.Onboarding
                else -> SplashDestination.Dashboard
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = loginUseCase(email, password)
            if (result.isSuccess) {
                val (_, hasProfile) = getCurrentUserUseCase()
                _splashDestination.value = if (hasProfile) SplashDestination.Dashboard else SplashDestination.Onboarding
                _uiState.value = AuthUiState.Success(hasProfile = hasProfile)
            } else {
                _uiState.value = AuthUiState.Error(result.exceptionOrNull()?.message ?: "Login failed")
            }
        }
    }

    fun register(email: String, password: String, confirmPassword: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = registerUseCase(email, password, confirmPassword)
            if (result.isSuccess) {
                _splashDestination.value = SplashDestination.Onboarding
                _uiState.value = AuthUiState.Success(hasProfile = false)
            } else {
                _uiState.value = AuthUiState.Error(result.exceptionOrNull()?.message ?: "Registration failed")
            }
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = forgotPasswordUseCase(email)
            _uiState.value = if (result.isSuccess) {
                AuthUiState.Success("Password reset email sent!")
            } else {
                AuthUiState.Error(result.exceptionOrNull()?.message ?: "Failed to send reset email")
            }
        }
    }

    fun loginWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = loginWithGoogleUseCase(idToken)
            if (result.isSuccess) {
                // Check if profile exists and route accordingly
                val (isLoggedIn, hasProfile) = getCurrentUserUseCase()
                _splashDestination.value = when {
                    !isLoggedIn -> SplashDestination.Login
                    !hasProfile -> SplashDestination.Onboarding
                    else -> SplashDestination.Dashboard
                }
                _uiState.value = AuthUiState.Success()
            } else {
                _uiState.value = AuthUiState.Error(result.exceptionOrNull()?.message ?: "Google Login failed")
            }
        }
    }

    fun logout() {
        logoutUseCase()
        _uiState.value = AuthUiState.Idle
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
