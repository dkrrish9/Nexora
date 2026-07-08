package com.example.nexora.ui.onboarding.steps

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexora.ui.components.GlassCard
import com.example.nexora.ui.components.NexoraButton
import com.example.nexora.ui.components.NexoraTextField
import com.example.nexora.ui.onboarding.OnboardingFormState
import com.example.nexora.ui.theme.NexoraHint
import com.example.nexora.ui.theme.NexoraOnBackground
import com.example.nexora.ui.theme.NexoraPrimary
import com.example.nexora.ui.theme.NexoraSecondary
import com.example.nexora.ui.theme.NexoraTheme

@Composable
fun HostelDetailsStep(
    form: OnboardingFormState,
    onDayScholarChange: (Boolean) -> Unit,
    onHostelNameChange: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Hostel Details",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = NexoraOnBackground
        )
        Text(text = "Where do you stay?", fontSize = 14.sp, color = NexoraHint)

        Spacer(modifier = Modifier.height(20.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Day Scholar toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Day Scholar",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = NexoraOnBackground
                        )
                        Text(
                            text = "I commute daily",
                            fontSize = 12.sp,
                            color = NexoraHint
                        )
                    }
                    Switch(
                        checked = form.isDayScholar,
                        onCheckedChange = onDayScholarChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NexoraOnBackground,
                            checkedTrackColor = NexoraPrimary,
                            uncheckedThumbColor = NexoraHint,
                            uncheckedTrackColor = NexoraHint.copy(alpha = 0.2f)
                        )
                    )
                }

                // Hostel name (only shown if not day scholar)
                AnimatedVisibility(visible = !form.isDayScholar) {
                    NexoraTextField(
                        value = form.hostelName,
                        onValueChange = onHostelNameChange,
                        label = "Hostel Name / Block",
                        leadingIcon = { Icon(Icons.Default.Home, null, tint = NexoraHint) },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words
                        )
                    )
                }

                if (form.isDayScholar) {
                    Text(
                        text = "🏠  Registered as Day Scholar",
                        color = NexoraSecondary,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                val canProceed = form.isDayScholar || form.hostelName.isNotBlank()

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NexoraButton(
                        text = "← Back",
                        onClick = onBack,
                        modifier = Modifier.weight(1f)
                    )
                    NexoraButton(
                        text = "Continue →",
                        onClick = onNext,
                        enabled = canProceed,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HostelDetailsStepPreview() {
    NexoraTheme {
        HostelDetailsStep(
            form = OnboardingFormState(isDayScholar = false, hostelName = "Ramanujan"),
            onDayScholarChange = {},
            onHostelNameChange = {},
            onNext = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HostelDetailsStepDayScholarPreview() {
    NexoraTheme {
        HostelDetailsStep(
            form = OnboardingFormState(isDayScholar = true),
            onDayScholarChange = {},
            onHostelNameChange = {},
            onNext = {},
            onBack = {}
        )
    }
}
