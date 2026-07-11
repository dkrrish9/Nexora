package com.example.nexora.features.academics.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.nexora.features.academics.domain.model.Subject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TargetClassSelector(
    selectedBranch: String,
    selectedSemester: Int?,
    onBranchChange: (String) -> Unit,
    onSemesterChange: (Int?) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var expandedYear by remember { mutableStateOf(false) }
    var expandedSemester by remember { mutableStateOf(false) }
    var expandedBranch by remember { mutableStateOf(false) }

    var internalYear by remember { mutableStateOf(selectedSemester?.let { (it + 1) / 2 }?.toString() ?: "") }

    LaunchedEffect(selectedSemester) {
        if (selectedSemester != null) {
            internalYear = ((selectedSemester + 1) / 2).toString()
        }
    }

    val years = listOf("1", "2", "3", "4")
    val branches = listOf("CS", "CSAI", "CSB", "IT")

    // The available semesters depend on the selected year
    val availableSemesters = if (internalYear.isNotEmpty()) {
        val y = internalYear.toIntOrNull() ?: 1
        listOf(y * 2 - 1, y * 2)
    } else emptyList()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
        // Year Dropdown
        ExposedDropdownMenuBox(
            expanded = expandedYear && enabled,
            onExpandedChange = { if (enabled) expandedYear = !expandedYear },
            modifier = Modifier.weight(1f)
        ) {
            OutlinedTextField(
                value = if (internalYear.isNotEmpty()) "Year $internalYear" else "",
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                label = { Text("Year") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedYear) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expandedYear,
                onDismissRequest = { expandedYear = false }
            ) {
                years.forEach { year ->
                    DropdownMenuItem(
                        text = { Text("Year $year") },
                        onClick = {
                            expandedYear = false
                            internalYear = year
                            // Reset semester when year changes
                            onSemesterChange(null)
                        }
                    )
                }
            }
        }

        // Semester Dropdown
        ExposedDropdownMenuBox(
            expanded = expandedSemester && enabled,
            onExpandedChange = { if (availableSemesters.isNotEmpty() && enabled) expandedSemester = !expandedSemester },
            modifier = Modifier.weight(1f)
        ) {
            OutlinedTextField(
                value = if (selectedSemester != null) "Sem $selectedSemester" else "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Semester") },
                enabled = availableSemesters.isNotEmpty() && enabled,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSemester) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expandedSemester,
                onDismissRequest = { expandedSemester = false }
            ) {
                availableSemesters.forEach { sem ->
                    DropdownMenuItem(
                        text = { Text("Sem $sem") },
                        onClick = {
                            onSemesterChange(sem)
                            expandedSemester = false
                        }
                    )
                }
            }
        }

        }

        // Branch Dropdown
        ExposedDropdownMenuBox(
            expanded = expandedBranch && enabled,
            onExpandedChange = { if (enabled) expandedBranch = !expandedBranch },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedBranch,
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                label = { Text("Branch") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedBranch) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expandedBranch,
                onDismissRequest = { expandedBranch = false }
            ) {
                branches.forEach { branch ->
                    DropdownMenuItem(
                        text = { Text(branch) },
                        onClick = {
                            onBranchChange(branch)
                            expandedBranch = false
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectSelector(
    subjects: List<Subject>,
    selectedSubject: String,
    onSubjectChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled && subjects.isNotEmpty()) expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedSubject,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text("Subject") },
            placeholder = { Text(if (subjects.isEmpty()) "Select a target class first" else "Select Subject") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            subjects.forEach { subject ->
                DropdownMenuItem(
                    text = { Text(subject.subjectName) },
                    onClick = {
                        onSubjectChange(subject.subjectName)
                        expanded = false
                    }
                )
            }
        }
    }
}
