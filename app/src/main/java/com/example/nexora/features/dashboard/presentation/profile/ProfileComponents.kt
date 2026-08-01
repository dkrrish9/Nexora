package com.example.nexora.features.dashboard.presentation.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexora.data.model.User
import com.example.nexora.features.dashboard.domain.model.*

// ═══════════════════════════════════════════════════════════════
//  UTILITY: Role Badge Formatter
// ═══════════════════════════════════════════════════════════════

fun formatRoleBadge(rawRole: String): String {
    if (rawRole.isBlank()) return "Student"
    val cleaned = rawRole.trim()
    return when (cleaned.lowercase()) {
        "student" -> "Student"
        "cr" -> "Class Representative (CR)"
        "mess_committee" -> "Mess Committee"
        "club_volunteer" -> "Club Volunteer"
        "club_member" -> "Club Member"
        "e_cell_member" -> "E-Cell Member"
        "placement_volunteer" -> "Placement Volunteer"
        "overall_coordinator" -> "Overall Coordinator"
        "wing_coordinator" -> "Wing Coordinator"
        "senior_member" -> "Senior Member"
        else -> {
            cleaned.split("_")
                .joinToString(" ") { word ->
                    word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                }
                .replace("Appdev", "App Dev")
                .replace("Webdev", "Web Dev")
        }
    }
}


// ═══════════════════════════════════════════════════════════════
//  DIALOG: Personal Details Edit
// ═══════════════════════════════════════════════════════════════

@Composable
fun PersonalDetailsEditDialog(
    user: User?,
    onDismiss: () -> Unit,
    onSave: (
        personalEmail: String,
        phoneNumber: String,
        gender: String,
        dob: String,
        hostelStatus: String,
        hostelName: String,
        roomNumber: String,
        bio: String
    ) -> Unit
) {
    var personalEmail by remember { mutableStateOf(user?.personalEmail ?: "") }
    var phoneNumber by remember { mutableStateOf(user?.phoneNumber ?: "") }
    var gender by remember { mutableStateOf(user?.gender ?: "") }
    var dob by remember { mutableStateOf(user?.dob ?: "") }
    var hostelStatus by remember { mutableStateOf(user?.hostelStatus?.ifBlank { "Day Scholar" } ?: "Day Scholar") }
    var hostelName by remember { mutableStateOf(user?.hostelName ?: "") }
    var roomNumber by remember { mutableStateOf(user?.roomNumber ?: "") }
    var bio by remember { mutableStateOf(user?.bio ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Personal Information", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Read-Only Fields
                OutlinedTextField(value = user?.name ?: "", onValueChange = {}, label = { Text("Full Name (Institute Control)") }, readOnly = true, enabled = false, trailingIcon = { Icon(Icons.Default.Lock, contentDescription = "Read Only") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = user?.rollNumber ?: "", onValueChange = {}, label = { Text("Roll Number (Read-Only)") }, readOnly = true, enabled = false, trailingIcon = { Icon(Icons.Default.Lock, contentDescription = "Read Only") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = user?.email ?: "", onValueChange = {}, label = { Text("Institute Email (Read-Only)") }, readOnly = true, enabled = false, trailingIcon = { Icon(Icons.Default.Lock, contentDescription = "Read Only") }, modifier = Modifier.fillMaxWidth())

                // Editable Fields
                OutlinedTextField(value = personalEmail, onValueChange = { personalEmail = it }, label = { Text("Personal Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phoneNumber, onValueChange = { phoneNumber = it }, label = { Text("Phone Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = gender, onValueChange = { gender = it }, label = { Text("Gender") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("Date of Birth") }, singleLine = true, modifier = Modifier.weight(1f))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Residence:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(selected = hostelStatus == "Day Scholar", onClick = { hostelStatus = "Day Scholar" }, label = { Text("Day Scholar", fontSize = 12.sp) })
                    Spacer(modifier = Modifier.width(6.dp))
                    FilterChip(selected = hostelStatus == "Hostel", onClick = { hostelStatus = "Hostel" }, label = { Text("Hostel", fontSize = 12.sp) })
                }

                AnimatedVisibility(visible = hostelStatus == "Hostel") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = hostelName, onValueChange = { hostelName = it }, label = { Text("Hostel Name") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = roomNumber, onValueChange = { roomNumber = it }, label = { Text("Room No") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                }

                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio / About Me") }, minLines = 2, maxLines = 4, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onSave(personalEmail, phoneNumber, gender, dob, hostelStatus, hostelName, roomNumber, bio); onDismiss() }) {
                Text("Save Changes")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}


// ═══════════════════════════════════════════════════════════════
//  DIALOG: Add Skill
// ═══════════════════════════════════════════════════════════════

@Composable
fun SkillAddDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, category: SkillCategory, proficiency: SkillProficiency) -> Unit
) {
    var skillName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(SkillCategory.PROGRAMMING_LANGUAGES) }
    var selectedProficiency by remember { mutableStateOf(SkillProficiency.INTERMEDIATE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Skill", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = skillName, onValueChange = { skillName = it }, label = { Text("Skill Name (e.g. Kotlin, React, Docker)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Text("Category", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                ScrollableTabRow(selectedTabIndex = selectedCategory.ordinal, edgePadding = 0.dp) {
                    SkillCategory.values().forEach { cat ->
                        Tab(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, text = { Text(cat.displayName, fontSize = 11.sp, maxLines = 1) })
                    }
                }

                Text("Proficiency Level", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    SkillProficiency.values().forEach { prof ->
                        FilterChip(selected = selectedProficiency == prof, onClick = { selectedProficiency = prof }, label = { Text(prof.displayName, fontSize = 10.sp, maxLines = 1) }, modifier = Modifier.weight(1f))
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (skillName.isNotBlank()) { onAdd(skillName.trim(), selectedCategory, selectedProficiency); onDismiss() } }) {
                Text("Add Skill")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}


// ═══════════════════════════════════════════════════════════════
//  DIALOG: Add Achievement
// ═══════════════════════════════════════════════════════════════

@Composable
fun AchievementAddDialog(
    onDismiss: () -> Unit,
    onAdd: (title: String, category: AchievementCategory, description: String, date: String, issuedBy: String, imageUri: Uri?, pdfUri: Uri?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(AchievementCategory.HACKATHON) }
    var description by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var issuedBy by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var pdfUri by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> imageUri = uri }
    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> pdfUri = uri }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Achievement", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title (e.g. Smart India Hackathon Winner)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = issuedBy, onValueChange = { issuedBy = it }, label = { Text("Issued By (e.g. Ministry of Education)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (e.g. Aug 2024)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())

                Text("Certificate Attachments", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { imagePicker.launch("image/*") }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (imageUri != null) "Photo Set" else "Add Photo", fontSize = 11.sp)
                    }
                    OutlinedButton(onClick = { pdfPicker.launch("application/pdf") }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (pdfUri != null) "PDF Set" else "Add PDF", fontSize = 11.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (title.isNotBlank()) { onAdd(title, selectedCategory, description, date, issuedBy, imageUri, pdfUri); onDismiss() } }) {
                Text("Save Achievement")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}


// ═══════════════════════════════════════════════════════════════
//  DIALOG: Role Request
// ═══════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleRequestDialog(
    onDismiss: () -> Unit,
    onSubmit: (requestedRole: String, org: String, reason: String, docUri: Uri?) -> Unit
) {
    var selectedRole by remember { mutableStateOf("CR") }
    var organization by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var docUri by remember { mutableStateOf<Uri?>(null) }

    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> docUri = uri }
    val rolesList = listOf("CR", "Mess Committee", "Club Volunteer", "Club Member", "E-Cell Member", "Placement Volunteer")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Request Organizational Role", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Target Role", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    rolesList.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { r ->
                                FilterChip(selected = selectedRole == r, onClick = { selectedRole = r }, label = { Text(r, fontSize = 11.sp) }, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (selectedRole == "Club Volunteer" || selectedRole == "Club Member" || selectedRole == "E-Cell Member") {
                    var expanded by remember { mutableStateOf(false) }
                    val clubs = listOf(
                        "Axios", "Competitive Programming", "App Development", "Web Development",
                        "FOSS", "InfoSec", "Machine Learning", "Web3", "Design",
                        "Cultural Clubs", "Goonj", "Zephyr", "Crotonia", "Estrella",
                        "Utkrisht", "AfterDark", "E-Cell", "Placement Cell"
                    )

                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                        OutlinedTextField(
                            value = organization, onValueChange = {}, readOnly = true,
                            label = { Text("Select Organization") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            clubs.forEach { selectionOption ->
                                DropdownMenuItem(text = { Text(selectionOption) }, onClick = { organization = selectionOption; expanded = false })
                            }
                        }
                    }
                } else {
                    OutlinedTextField(value = organization, onValueChange = { organization = it }, label = { Text("Organization / Wing (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }

                OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason for Request") }, minLines = 2, modifier = Modifier.fillMaxWidth())

                OutlinedButton(onClick = { docPicker.launch("*/*") }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.AttachFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (docUri != null) "Document Attached" else "Attach Document (Optional)")
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (reason.isNotBlank()) { onSubmit(selectedRole, organization, reason, docUri); onDismiss() } }) {
                Text("Submit Request")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}


// ═══════════════════════════════════════════════════════════════
//  DIALOG: Linked Accounts
// ═══════════════════════════════════════════════════════════════

@Composable
fun LinkedAccountsDialog(
    currentAccounts: LinkedAccounts,
    onDismiss: () -> Unit,
    onSave: (LinkedAccounts) -> Unit
) {
    var github by remember { mutableStateOf(currentAccounts.githubUrl) }
    var linkedin by remember { mutableStateOf(currentAccounts.linkedinUrl) }
    var portfolio by remember { mutableStateOf(currentAccounts.portfolioUrl) }
    var leetcode by remember { mutableStateOf(currentAccounts.leetcodeUrl) }
    var codeforces by remember { mutableStateOf(currentAccounts.codeforcesUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Linked Accounts & Profiles", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = github, onValueChange = { github = it }, label = { Text("GitHub Profile URL") }, leadingIcon = { Icon(Icons.Default.Code, contentDescription = null) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = linkedin, onValueChange = { linkedin = it }, label = { Text("LinkedIn Profile URL") }, leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = portfolio, onValueChange = { portfolio = it }, label = { Text("Portfolio Website URL") }, leadingIcon = { Icon(Icons.Default.Language, contentDescription = null) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = leetcode, onValueChange = { leetcode = it }, label = { Text("LeetCode Profile URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = codeforces, onValueChange = { codeforces = it }, label = { Text("Codeforces Profile URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(currentAccounts.copy(githubUrl = github, linkedinUrl = linkedin, portfolioUrl = portfolio, leetcodeUrl = leetcode, codeforcesUrl = codeforces))
                onDismiss()
            }) { Text("Save Accounts") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
