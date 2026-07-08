package com.example.nexora.ui.onboarding.steps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import com.example.nexora.core.theme.NexoraTheme
import androidx.compose.runtime.Composable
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
fun PersonalDetailsStep(
    form: OnboardingFormState,
    onNameChange: (String) -> Unit,
    onRollNumberChange: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Personal Details",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Tell us a bit about yourself",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                NexoraTextField(
                    value = form.name,
                    onValueChange = onNameChange,
                    label = "Full Name",
                    leadingIcon = { Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words
                    )
                )

                NexoraTextField(
                    value = form.rollNumber,
                    onValueChange = onRollNumberChange,
                    label = "Roll Number",
                    leadingIcon = { Icon(Icons.Default.Badge, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                NexoraButton(
                    text = "Continue →",
                    onClick = onNext,
                    enabled = form.name.isNotBlank() && form.rollNumber.isNotBlank()
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PersonalDetailsStepPreview() {
    NexoraTheme {
        PersonalDetailsStep(
            form = OnboardingFormState(name = "Ayushi", rollNumber = "21IT001"),
            onNameChange = {},
            onRollNumberChange = {},
            onNext = {}
        )
    }
}
