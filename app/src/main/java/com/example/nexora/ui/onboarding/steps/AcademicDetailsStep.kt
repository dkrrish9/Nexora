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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import com.example.nexora.core.theme.NexoraTheme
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

private val BRANCHES = listOf(
    "CS",
    "CSAI",
    "CSB",
    "IT"
)

private val YEARS = listOf("1", "2", "3", "4")
private val SEMESTERS = listOf("1", "2", "3", "4", "5", "6", "7", "8")

@Composable
fun AcademicDetailsStep(
    form: OnboardingFormState,
    onBranchChange: (String) -> Unit,
    onYearChange: (String) -> Unit,
    onSemesterChange: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    val batchPreview = if (form.branch.isNotBlank() && form.year.isNotBlank()) {
        form.generateBatchId()
    } else null

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Academic Details",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(text = "Your academic information", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(20.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Branch
                Text("Branch", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(148.dp)
                ) {
                    items(BRANCHES) { branch ->
                        SelectionChip(
                            label = branch,
                            selected = form.branch == branch,
                            onClick = { onBranchChange(branch) }
                        )
                    }
                }

                // Year
                Text("Year", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    YEARS.forEach { year ->
                        SelectionChip(
                            label = year,
                            selected = form.year == year,
                            onClick = { onYearChange(year) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Batch ID preview
                if (batchPreview != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary.copy(0.15f), MaterialTheme.colorScheme.primaryContainer.copy(0.15f))),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Batch ID: $batchPreview",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
                
                // Semester
                Text("Semester", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(100.dp)
                ) {
                    items(SEMESTERS) { sem ->
                        SelectionChip(
                            label = sem,
                            selected = form.semester == sem,
                            onClick = { onSemesterChange(sem) }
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
                        enabled = form.branch.isNotBlank() && form.year.isNotBlank() && form.semester.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun SelectionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgBrush = if (selected)
        Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer))
    else
        Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)))

    Box(
        modifier = modifier
            .background(bgBrush, RoundedCornerShape(10.dp))
            .border(
                width = 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AcademicDetailsStepPreview() {
    NexoraTheme {
        AcademicDetailsStep(
            form = OnboardingFormState(branch = "IT", year = "2", semester = "3"),
            onBranchChange = {},
            onYearChange = {},
            onSemesterChange = {},
            onNext = {},
            onBack = {}
        )
    }
}
