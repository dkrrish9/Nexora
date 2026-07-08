package com.example.nexora.ui.auth

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.ui.components.NexoraBackground
import com.example.nexora.ui.theme.NexoraOnBackground
import com.example.nexora.ui.theme.NexoraPrimary
import com.example.nexora.ui.theme.NexoraSecondary
import com.example.nexora.ui.theme.NexoraTheme

@Composable
fun SplashScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val destination by viewModel.splashDestination.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.checkAuthState()
    }

    LaunchedEffect(destination) {
        when (destination) {
            SplashDestination.Login -> onNavigateToLogin()
            SplashDestination.Onboarding -> onNavigateToOnboarding()
            SplashDestination.Dashboard -> onNavigateToDashboard()
            SplashDestination.Checking -> { /* wait */ }
        }
    }

    SplashScreenContent()
}

@Composable
fun SplashScreenContent() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoAlpha"
    )

    NexoraBackground {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "✦",
                    fontSize = 72.sp,
                    color = NexoraPrimary,
                    modifier = Modifier.alpha(alpha)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "NEXORA",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NexoraOnBackground,
                    letterSpacing = 6.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Your Campus, Connected",
                    fontSize = 14.sp,
                    color = NexoraSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(56.dp))
                CircularProgressIndicator(
                    color = NexoraPrimary,
                    modifier = Modifier.size(28.dp),
                    strokeWidth = 2.dp
                )
            }
        }
    }
}

@Preview
@Composable
fun SplashScreenPreview() {
    NexoraTheme {
        SplashScreenContent()
    }
}
