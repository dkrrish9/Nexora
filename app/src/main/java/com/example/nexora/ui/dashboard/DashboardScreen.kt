package com.example.nexora.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.ui.auth.AuthViewModel
import com.example.nexora.ui.components.GlassCard
import com.example.nexora.ui.components.NexoraBackground
import com.example.nexora.ui.components.NexoraButton
import com.example.nexora.ui.theme.NexoraHint
import com.example.nexora.ui.theme.NexoraOnBackground
import com.example.nexora.ui.theme.NexoraPrimary
import com.example.nexora.ui.theme.NexoraSecondary

@Composable
fun DashboardScreen(
    onLogout: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    NexoraBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "🎉", fontSize = 64.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Welcome to Nexora!",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NexoraOnBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Your profile is set up.\nDashboard coming in the next phase.",
                    fontSize = 14.sp,
                    color = NexoraHint,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(40.dp))

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "✦  Phase 2 Complete",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = NexoraPrimary
                        )
                        Text(
                            text = "Auth ✓  •  Onboarding ✓  •  Firestore ✓  •  Room ✓",
                            fontSize = 12.sp,
                            color = NexoraSecondary,
                            textAlign = TextAlign.Center
                        )
                        NexoraButton(
                            text = "Sign Out",
                            onClick = {
                                viewModel.logout()
                                onLogout()
                            }
                        )
                    }
                }
            }
        }
    }
}
