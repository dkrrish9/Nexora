package com.example.nexora.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.ui.components.GlassCard
import com.example.nexora.ui.components.NexoraBackground
import com.example.nexora.ui.components.NexoraButton
import com.example.nexora.ui.components.NexoraTextField
import com.example.nexora.ui.theme.NexoraHint
import com.example.nexora.ui.theme.NexoraOnBackground
import com.example.nexora.ui.theme.NexoraPrimary
import com.example.nexora.ui.theme.NexoraSecondary
import com.example.nexora.ui.theme.NexoraTheme

@Composable
fun ForgotPasswordScreen(
    onNavigateBack: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    ForgotPasswordScreenContent(
        uiState = uiState,
        onSendResetLink = viewModel::sendPasswordReset,
        onNavigateBack = onNavigateBack,
        onResetState = viewModel::resetState
    )
}

@Composable
fun ForgotPasswordScreenContent(
    uiState: AuthUiState,
    onSendResetLink: (String) -> Unit,
    onNavigateBack: () -> Unit,
    onResetState: () -> Unit
) {
    val snackbarState = remember { SnackbarHostState() }
    var email by remember { mutableStateOf("") }
    var emailSent by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is AuthUiState.Success -> {
                emailSent = true
                snackbarState.showSnackbar(state.message.ifEmpty { "Reset email sent!" })
                onResetState()
            }
            is AuthUiState.Error -> {
                snackbarState.showSnackbar(state.message)
                onResetState()
            }
            else -> {}
        }
    }

    NexoraBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            // Back button
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.padding(top = 48.dp, start = 16.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = NexoraOnBackground
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "🔑", fontSize = 56.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Forgot Password",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexoraOnBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Enter your email address and we'll send you\na link to reset your password.",
                    fontSize = 13.sp,
                    color = NexoraHint,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(36.dp))

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        NexoraTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = "Email Address",
                            leadingIcon = { Icon(Icons.Default.Email, null, tint = NexoraHint) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )

                        if (emailSent) {
                            Text(
                                text = "✅  Check your inbox! A reset link has been sent.",
                                color = NexoraSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (uiState is AuthUiState.Loading) {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = NexoraPrimary, modifier = Modifier.size(36.dp))
                            }
                        } else {
                            NexoraButton(
                                text = if (emailSent) "Resend Email" else "Send Reset Link",
                                onClick = { onSendResetLink(email) }
                            )
                        }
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

@Preview
@Composable
fun ForgotPasswordScreenPreview() {
    NexoraTheme {
        ForgotPasswordScreenContent(
            uiState = AuthUiState.Idle,
            onSendResetLink = {},
            onNavigateBack = {},
            onResetState = {}
        )
    }
}
