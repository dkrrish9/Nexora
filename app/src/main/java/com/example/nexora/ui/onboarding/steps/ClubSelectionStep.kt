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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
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

data class Club(val id: String, val name: String, val emoji: String)

val ALL_CLUBS = listOf(
    Club("coding", "Coding Club", "💻"),
    Club("drama", "Drama Club", "🎭"),
    Club("dance", "Dance Club", "💃"),
    Club("robotics", "Robotics Club", "🤖"),
    Club("music", "Music Club", "🎵"),
    Club("photography", "Photography", "📷"),
    Club("debate", "Debate Club", "🗣️"),
    Club("art", "Art & Design", "🎨")
)

@Composable
fun ClubSelectionStep(
    form: OnboardingFormState,
    onToggleClub: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Join Clubs",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = NexoraOnBackground
        )
        Text(
            text = "Select clubs you'd like to be part of",
            fontSize = 14.sp,
            color = NexoraHint
        )
        if (form.selectedClubIds.isNotEmpty()) {
            Text(
                text = "${form.selectedClubIds.size} selected",
                fontSize = 12.sp,
                color = NexoraSecondary,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.height(268.dp)
                ) {
                    items(ALL_CLUBS) { club ->
                        ClubCard(
                            club = club,
                            selected = club.id in form.selectedClubIds,
                            onClick = { onToggleClub(club.id) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NexoraButton(
                        text = "← Back",
                        onClick = onBack,
                        modifier = Modifier.weight(1f)
                    )
                    NexoraButton(
                        text = "Continue →",
                        onClick = onNext,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun ClubCard(club: Club, selected: Boolean, onClick: () -> Unit) {
    val bgBrush = if (selected)
        Brush.linearGradient(listOf(NexoraPrimary.copy(0.3f), NexoraPrimaryVariant.copy(0.3f)))
    else
        Brush.linearGradient(listOf(NexoraGlass, NexoraGlass))

    Box(
        modifier = Modifier
            .background(bgBrush, RoundedCornerShape(14.dp))
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) NexoraPrimary else NexoraGlassBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = club.emoji, fontSize = 28.sp)
            Text(
                text = club.name,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) NexoraPrimary else NexoraOnBackground,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ClubSelectionStepPreview() {
    NexoraTheme {
        ClubSelectionStep(
            form = OnboardingFormState(selectedClubIds = setOf("coding", "robotics")),
            onToggleClub = {},
            onNext = {},
            onBack = {}
        )
    }
}
