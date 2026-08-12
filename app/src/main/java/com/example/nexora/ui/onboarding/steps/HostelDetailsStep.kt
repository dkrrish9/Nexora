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
import androidx.compose.material3.MaterialTheme
import com.example.nexora.core.theme.NexoraTheme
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

@Composable
fun HostelDetailsStep(
    form: OnboardingFormState,
    onDayScholarChange: (Boolean) -> Unit,
    onHostelNameChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
    isLoading: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Hostel Details",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(text = "Where do you stay?", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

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
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "I commute daily",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = form.isDayScholar,
                        onCheckedChange = onDayScholarChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onBackground,
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                            uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            uncheckedTrackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                        )
                    )
                }

                // Hostel name (only shown if not day scholar)
                AnimatedVisibility(visible = !form.isDayScholar) {
                    NexoraTextField(
                        value = form.hostelName,
                        onValueChange = onHostelNameChange,
                        label = "Hostel Name / Room no.",
                        leadingIcon = { Icon(Icons.Default.Home, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words
                        )
                    )
                }

                if (form.isDayScholar) {
                    Text(
                        text = "🏠  Registered as Day Scholar",
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                val canProceed = form.isDayScholar || form.hostelName.isNotBlank()

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NexoraButton(
                        text = "← Back",
                        onClick = onBack,
                        modifier = Modifier.weight(1f),
                        enabled = !isLoading
                    )
                    if (isLoading) {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.height(32.dp)
                            )
                        }
                    } else {
                        NexoraButton(
                            text = "Complete ✓",
                            onClick = onSubmit,
                            enabled = canProceed,
                            modifier = Modifier.weight(1f)
                        )
                    }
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
            onSubmit = {},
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
            onSubmit = {},
            onBack = {}
        )
    }
}
