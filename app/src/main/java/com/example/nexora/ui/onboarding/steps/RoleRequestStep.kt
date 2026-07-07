package com.example.nexora.ui.onboarding.steps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexora.ui.components.GlassCard
import com.example.nexora.ui.components.NexoraButton
import com.example.nexora.ui.onboarding.OnboardingFormState
import com.example.nexora.ui.theme.NexoraGlass
import com.example.nexora.ui.theme.NexoraGlassBorder
import com.example.nexora.ui.theme.NexoraHint
import com.example.nexora.ui.theme.NexoraOnBackground
import com.example.nexora.ui.theme.NexoraPrimary
import com.example.nexora.ui.theme.NexoraPrimaryVariant
import com.example.nexora.ui.theme.NexoraSecondary
import com.example.nexora.ui.theme.NexoraTheme

data class RoleOption(val id: String, val label: String, val description: String, val emoji: String)

val ALL_ROLES = listOf(
    RoleOption("CR", "Class Representative", "Represent your class", "📋"),
    RoleOption("Faculty", "Faculty", "Academic staff member", "👨‍🏫"),
    RoleOption("MessCommittee", "Mess Committee", "Manage dining services", "🍽️"),
    RoleOption("ClubManager", "Club Manager", "Run a campus club", "🎯"),
    RoleOption("PlacementCell", "Placement Cell", "Help with placements", "💼"),
    RoleOption("Librarian", "Librarian", "Manage the library", "📚")
)

@Composable
fun RoleRequestStep(
    form: OnboardingFormState,
    onToggleRole: (String) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
    isLoading: Boolean
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Role Requests",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = NexoraOnBackground
        )
        Text(
            text = "Request additional roles (optional — requires approval)",
            fontSize = 13.sp,
            color = NexoraHint
        )

        Spacer(modifier = Modifier.height(16.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ALL_ROLES.forEach { role ->
                    val selected = role.id in form.pendingRoleRequests
                    RoleCheckRow(
                        role = role,
                        selected = selected,
                        onClick = { onToggleRole(role.id) }
                    )
                }

                if (form.pendingRoleRequests.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "✅  ${form.pendingRoleRequests.size} role(s) selected — pending approval",
                        color = NexoraSecondary,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NexoraButton(
                        text = "← Back",
                        onClick = onBack,
                        modifier = Modifier.weight(1f),
                        enabled = !isLoading
                    )
                    if (isLoading) {
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = NexoraPrimary, modifier = Modifier.size(32.dp))
                        }
                    } else {
                        NexoraButton(
                            text = "Complete ✓",
                            onClick = onSubmit,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RoleCheckRow(role: RoleOption, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (selected) NexoraPrimary.copy(alpha = 0.1f) else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = if (selected) NexoraPrimary.copy(alpha = 0.4f) else NexoraGlassBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = role.emoji, fontSize = 22.sp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = role.label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = NexoraOnBackground
            )
            Text(
                text = role.description,
                fontSize = 11.sp,
                color = NexoraHint
            )
        }
        Icon(
            imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
            contentDescription = null,
            tint = if (selected) NexoraPrimary else NexoraHint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RoleRequestStepPreview() {
    NexoraTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            RoleRequestStep(
                form = OnboardingFormState(
                    pendingRoleRequests = setOf("CR", "ClubManager")
                ),
                onToggleRole = {},
                onSubmit = {},
                onBack = {},
                isLoading = false
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RoleRequestStepLoadingPreview() {
    NexoraTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            RoleRequestStep(
                form = OnboardingFormState(),
                onToggleRole = {},
                onSubmit = {},
                onBack = {},
                isLoading = true
            )
        }
    }
}
