package com.example.nexora.features.dashboard.presentation.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.graphics.Color
import coil.compose.AsyncImage
import com.example.nexora.data.model.User
import com.example.nexora.features.dashboard.domain.model.LinkedAccounts
import com.example.nexora.features.dashboard.domain.model.RoleRequestType
import com.example.nexora.ui.components.NexoraTextField
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPersonalInfoDialog(
    user: User,
    onDismiss: () -> Unit,
    onSave: (User) -> Unit
) {
    var name by remember { mutableStateOf(user.name) }
    var phone by remember { mutableStateOf(user.phoneNumber) }
    var personalEmail by remember { mutableStateOf(user.personalEmail) }
    var dob by remember { mutableStateOf(user.dob) }
    var gender by remember { mutableStateOf(user.gender) }
    var hostelName by remember { mutableStateOf(user.hostelName) }
    var roomNumber by remember { mutableStateOf(user.roomNumber) }

    var showDatePicker by remember { mutableStateOf(false) }
    var genderExpanded by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = if (dob.isNotBlank()) {
                try {
                    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(dob)?.time
                } catch (e: Exception) { null }
            } else null
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        dob = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(millis))
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Edit Personal Info",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                // Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    NexoraTextField(value = name, onValueChange = { name = it }, label = "Full Name")
                    NexoraTextField(value = phone, onValueChange = { phone = it }, label = "Phone Number")
                    NexoraTextField(value = personalEmail, onValueChange = { personalEmail = it }, label = "Personal Email")
                    
                    OutlinedTextField(
                        value = dob,
                        onValueChange = {},
                        label = { Text("Date of Birth") },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(Icons.Default.DateRange, contentDescription = "Pick Date")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDatePicker = true }
                    )

                    ExposedDropdownMenuBox(
                        expanded = genderExpanded,
                        onExpandedChange = { genderExpanded = !genderExpanded }
                    ) {
                        OutlinedTextField(
                            value = gender,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Gender") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = genderExpanded,
                            onDismissRequest = { genderExpanded = false }
                        ) {
                            listOf("Female", "Male", "Others").forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        gender = option
                                        genderExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    NexoraTextField(value = hostelName, onValueChange = { hostelName = it }, label = "Hostel Name")
                    NexoraTextField(value = roomNumber, onValueChange = { roomNumber = it }, label = "Room Number")
                }

                // Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.padding(end = 8.dp)) {
                        Text("Cancel")
                    }
                    Button(onClick = {
                        onSave(
                            user.copy(
                                name = name,
                                phoneNumber = phone,
                                personalEmail = personalEmail,
                                dob = dob,
                                gender = gender,
                                hostelName = hostelName,
                                roomNumber = roomNumber
                            )
                        )
                    }) {
                        Text("Save Changes")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleRequestDialog(
    userRoles: List<String> = emptyList(),
    pendingRequests: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onSubmit: (RoleRequestType) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    val normalizedUserRoles = remember(userRoles) { userRoles.map { it.lowercase().trim() } }
    val normalizedRequests = remember(pendingRequests) { pendingRequests.map { it.lowercase().trim() } }

    val availableRoles = remember(normalizedUserRoles, normalizedRequests) {
        RoleRequestType.values().filter { roleType ->
            val roleName = roleType.name.lowercase().trim()
            val roleDisplay = roleType.displayName.lowercase().trim()
            
            val isPossessed = normalizedUserRoles.any { r ->
                r == roleName || r == roleDisplay || (roleType == RoleRequestType.CR && (r == "cr" || r == "class_representative"))
            }
            
            val isAlreadyApplied = normalizedRequests.any { req ->
                req == roleName || req == roleDisplay || (roleType == RoleRequestType.CR && (req == "cr" || req == "class_representative"))
            }
            
            !isPossessed && !isAlreadyApplied
        }
    }

    var selectedRole by remember(availableRoles) { 
        mutableStateOf(availableRoles.firstOrNull()) 
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Apply for Role") },
        text = {
            Column {
                if (availableRoles.isEmpty()) {
                    Text("No additional roles available to request at this time.")
                } else {
                    Text("Select the role you wish to apply for:")
                    Spacer(modifier = Modifier.height(16.dp))
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedRole?.displayName ?: "No Roles Available",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            availableRoles.forEach { role ->
                                DropdownMenuItem(
                                    text = { Text(role.displayName) },
                                    onClick = {
                                        selectedRole = role
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (availableRoles.isNotEmpty() && selectedRole != null) {
                Button(onClick = { selectedRole?.let { onSubmit(it) } }) { Text("Submit Request") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddSkillDialog(
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var skillName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Skill") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                NexoraTextField(value = skillName, onValueChange = { skillName = it }, label = "Skill Name (e.g. Kotlin)")
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(skillName) },
                enabled = skillName.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun EditLinkedAccountsDialog(
    accounts: LinkedAccounts,
    onDismiss: () -> Unit,
    onSave: (LinkedAccounts) -> Unit
) {
    var github by remember { mutableStateOf(accounts.githubUrl) }
    var linkedin by remember { mutableStateOf(accounts.linkedinUrl) }
    var leetcode by remember { mutableStateOf(accounts.leetcodeUrl) }
    var codeforces by remember { mutableStateOf(accounts.codeforcesUrl) }
    var codechef by remember { mutableStateOf(accounts.codechefUrl) }
    var portfolio by remember { mutableStateOf(accounts.portfolioUrl) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Edit Linked Accounts",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Close") }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    NexoraTextField(value = github, onValueChange = { github = it }, label = "GitHub URL")
                    NexoraTextField(value = linkedin, onValueChange = { linkedin = it }, label = "LinkedIn URL")
                    NexoraTextField(value = leetcode, onValueChange = { leetcode = it }, label = "LeetCode URL")
                    NexoraTextField(value = codeforces, onValueChange = { codeforces = it }, label = "Codeforces URL")
                    NexoraTextField(value = codechef, onValueChange = { codechef = it }, label = "CodeChef URL")
                    NexoraTextField(value = portfolio, onValueChange = { portfolio = it }, label = "Portfolio URL")
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.padding(end = 8.dp)) { Text("Cancel") }
                    Button(onClick = {
                        onSave(accounts.copy(
                            githubUrl = github,
                            linkedinUrl = linkedin,
                            leetcodeUrl = leetcode,
                            codeforcesUrl = codeforces,
                            codechefUrl = codechef,
                            portfolioUrl = portfolio
                        ))
                    }) {
                        Text("Save Links")
                    }
                }
            }
        }
    }
}

@Composable
fun AddAchievementDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var issuedBy by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Achievement") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                NexoraTextField(value = title, onValueChange = { title = it }, label = "Title (e.g. Hackathon Winner)")
                NexoraTextField(value = description, onValueChange = { description = it }, label = "Description")
                NexoraTextField(value = date, onValueChange = { date = it }, label = "Date (e.g. 2025)")
                NexoraTextField(value = issuedBy, onValueChange = { issuedBy = it }, label = "Issued By (e.g. Google)")
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(title, description, date, issuedBy) },
                enabled = title.isNotBlank() && description.isNotBlank() && issuedBy.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ImageViewerDialog(
    imageUrl: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.9f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Profile Picture Full",
                modifier = Modifier.fillMaxWidth()
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
        }
    }
}

@Composable
fun EditAchievementDialog(
    achievement: com.example.nexora.features.dashboard.domain.model.Achievement,
    onDismiss: () -> Unit,
    onSave: (com.example.nexora.features.dashboard.domain.model.Achievement) -> Unit
) {
    var title by remember { mutableStateOf(achievement.title) }
    var description by remember { mutableStateOf(achievement.description) }
    var date by remember { mutableStateOf(achievement.date) }
    var issuedBy by remember { mutableStateOf(achievement.issuedBy) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Achievement") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                NexoraTextField(value = title, onValueChange = { title = it }, label = "Title (e.g. Hackathon Winner)")
                NexoraTextField(value = description, onValueChange = { description = it }, label = "Description")
                NexoraTextField(value = date, onValueChange = { date = it }, label = "Date (e.g. 2025)")
                NexoraTextField(value = issuedBy, onValueChange = { issuedBy = it }, label = "Issued By (e.g. Google)")
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    onSave(achievement.copy(
                        title = title,
                        description = description,
                        date = date,
                        issuedBy = issuedBy
                    )) 
                },
                enabled = title.isNotBlank() && description.isNotBlank() && issuedBy.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
