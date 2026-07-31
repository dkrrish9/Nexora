package com.example.nexora.features.dashboard.presentation.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.nexora.data.model.User
import com.example.nexora.features.dashboard.domain.model.*

@Composable
fun HeroHeaderCard(
    user: User?,
    onEditPicClick: () -> Unit,
    onEditDetailsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Background Header Gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.tertiary
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 40.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile Avatar with Cloudinary Edit Badge
                Box(
                    modifier = Modifier.size(104.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Surface(
                        modifier = Modifier
                            .size(100.dp)
                            .border(4.dp, MaterialTheme.colorScheme.surface, CircleShape),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        if (user?.profilePicUrl?.isNotBlank() == true) {
                            AsyncImage(
                                model = user.profilePicUrl,
                                contentDescription = "Profile Picture",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(52.dp),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    // Edit Picture Fab Button
                    SmallFloatingActionButton(
                        onClick = onEditPicClick,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        shape = CircleShape,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Edit Picture",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Name
                Text(
                    text = user?.name?.ifBlank { "Student User" } ?: "Student User",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Academic Line (Roll No | Branch | Year - Sem)
                Text(
                    text = listOfNotNull(
                        user?.rollNumber?.takeIf { it.isNotBlank() } ?: "2024CS101",
                        user?.branch?.takeIf { it.isNotBlank() } ?: "Computer Science",
                        "${user?.year ?: "2nd Year"} • Sem ${user?.semester ?: 4}"
                    ).joinToString(" | "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Contact Chips (Email & Optional Phone)
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AssistChip(
                        onClick = {},
                        label = { Text(user?.email?.ifBlank { "student@nexora.edu" } ?: "student@nexora.edu") },
                        leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    )

                    if (user?.phoneNumber?.isNotBlank() == true) {
                        Spacer(modifier = Modifier.width(8.dp))
                        AssistChip(
                            onClick = {},
                            label = { Text(user.phoneNumber) },
                            leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Roles Chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val roles = user?.roles?.ifEmpty { listOf("Student") } ?: listOf("Student")
                    roles.forEach { role ->
                        SuggestionChip(
                            onClick = {},
                            label = { Text(role, fontWeight = FontWeight.SemiBold, fontSize = 12.sp) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }

                    IconButton(onClick = onEditDetailsClick) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Details",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuickStatsGrid(
    attendancePct: Float,
    cgpa: Float,
    joinedClubsCount: Int,
    eventsAttendedCount: Int,
    achievementsCount: Int,
    reputation: Int,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(
                title = "Attendance",
                value = "${String.format("%.1f", attendancePct)}%",
                subtitle = "Academic Record",
                icon = Icons.Default.CheckCircle,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.weight(1f)
            )

            StatCard(
                title = "CGPA",
                value = String.format("%.2f", cgpa),
                subtitle = "Current Score",
                icon = Icons.Default.Star,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.weight(1f)
            )

            StatCard(
                title = "Clubs",
                value = joinedClubsCount.toString(),
                subtitle = "Joined Societies",
                icon = Icons.Default.Groups,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.weight(1f)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(
                title = "Events",
                value = eventsAttendedCount.toString(),
                subtitle = "Attended",
                icon = Icons.Default.Event,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.weight(1f)
            )

            StatCard(
                title = "Achievements",
                value = achievementsCount.toString(),
                subtitle = "Certificates",
                icon = Icons.Default.EmojiEvents,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.weight(1f)
            )

            StatCard(
                title = "Reputation",
                value = reputation.toString(),
                subtitle = "Community Points",
                icon = Icons.Default.Verified,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ProfileCompletenessCard(
    completeness: ProfileCompleteness,
    onCompleteActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TaskAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Profile Completeness",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Text(
                    text = "${completeness.percentage}%",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { completeness.percentage / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            if (completeness.missingItems.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Add missing: ${completeness.missingItems.take(3).joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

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
        title = { Text("Edit Personal Details") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Read-Only Fields Notice
                OutlinedTextField(
                    value = user?.name ?: "",
                    onValueChange = {},
                    label = { Text("Full Name (Read-Only)") },
                    readOnly = true,
                    enabled = false,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = user?.rollNumber ?: "",
                    onValueChange = {},
                    label = { Text("Roll Number (Institute Control)") },
                    readOnly = true,
                    enabled = false,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = user?.email ?: "",
                    onValueChange = {},
                    label = { Text("Institute Email (Read-Only)") },
                    readOnly = true,
                    enabled = false,
                    modifier = Modifier.fillMaxWidth()
                )

                // Editable Fields
                OutlinedTextField(
                    value = personalEmail,
                    onValueChange = { personalEmail = it },
                    label = { Text("Personal Email") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = gender,
                        onValueChange = { gender = it },
                        label = { Text("Gender") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dob,
                        onValueChange = { dob = it },
                        label = { Text("Date of Birth") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Residence: ", fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = hostelStatus == "Day Scholar",
                        onClick = { hostelStatus = "Day Scholar" },
                        label = { Text("Day Scholar") }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    FilterChip(
                        selected = hostelStatus == "Hostel",
                        onClick = { hostelStatus = "Hostel" },
                        label = { Text("Hostel") }
                    )
                }

                AnimatedVisibility(visible = hostelStatus == "Hostel") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = hostelName,
                            onValueChange = { hostelName = it },
                            label = { Text("Hostel Name") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = roomNumber,
                            onValueChange = { roomNumber = it },
                            label = { Text("Room No") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Bio / About Me") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(personalEmail, phoneNumber, gender, dob, hostelStatus, hostelName, roomNumber, bio)
                    onDismiss()
                }
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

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
        title = { Text("Add Skill") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = skillName,
                    onValueChange = { skillName = it },
                    label = { Text("Skill Name (e.g. Kotlin, React, Docker)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Category", style = MaterialTheme.typography.labelMedium)
                ScrollableTabRow(selectedTabIndex = selectedCategory.ordinal, edgePadding = 0.dp) {
                    SkillCategory.values().forEach { cat ->
                        Tab(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            text = { Text(cat.displayName, fontSize = 11.sp) }
                        )
                    }
                }

                Text("Proficiency Level", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SkillProficiency.values().forEach { prof ->
                        FilterChip(
                            selected = selectedProficiency == prof,
                            onClick = { selectedProficiency = prof },
                            label = { Text(prof.displayName, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (skillName.isNotBlank()) {
                        onAdd(skillName.trim(), selectedCategory, selectedProficiency)
                        onDismiss()
                    }
                }
            ) {
                Text("Add Skill")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AchievementAddDialog(
    onDismiss: () -> Unit,
    onAdd: (
        title: String,
        category: AchievementCategory,
        description: String,
        date: String,
        issuedBy: String,
        imageUri: Uri?,
        pdfUri: Uri?
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(AchievementCategory.HACKATHON) }
    var description by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var issuedBy by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var pdfUri by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        imageUri = uri
    }
    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        pdfUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Achievement") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (e.g. Smart India Hackathon Winner)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = issuedBy,
                    onValueChange = { issuedBy = it },
                    label = { Text("Issued By (e.g. Ministry of Education)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Date (e.g. Aug 2024)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Upload Certificate", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { imagePicker.launch("image/*") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (imageUri != null) "Image Selected" else "Add Image", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = { pdfPicker.launch("application/pdf") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (pdfUri != null) "PDF Selected" else "Add PDF", fontSize = 11.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onAdd(title, selectedCategory, description, date, issuedBy, imageUri, pdfUri)
                        onDismiss()
                    }
                }
            ) {
                Text("Save Achievement")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun RoleRequestDialog(
    onDismiss: () -> Unit,
    onSubmit: (requestedRole: String, org: String, reason: String, docUri: Uri?) -> Unit
) {
    var selectedRole by remember { mutableStateOf("Class Representative (CR)") }
    var organization by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var docUri by remember { mutableStateOf<Uri?>(null) }

    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        docUri = uri
    }

    val rolesList = listOf(
        "CR",
        "Mess Committee",
        "Club Volunteer",
        "Club Member",
        "E-Cell Member",
        "Placement Volunteer"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Request Organizational Role") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Select Requested Role", style = MaterialTheme.typography.labelMedium)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    rolesList.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { r ->
                                FilterChip(
                                    selected = selectedRole == r,
                                    onClick = { selectedRole = r },
                                    label = { Text(r, fontSize = 11.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = organization,
                    onValueChange = { organization = it },
                    label = { Text("Organization / Wing (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason for Request") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = { docPicker.launch("*/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AttachFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (docUri != null) "Supporting Document Attached" else "Attach Supporting Document (Optional)")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (reason.isNotBlank()) {
                        onSubmit(selectedRole, organization, reason, docUri)
                        onDismiss()
                    }
                }
            ) {
                Text("Submit Request")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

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
    var codechef by remember { mutableStateOf(currentAccounts.codechefUrl) }
    var hackerrank by remember { mutableStateOf(currentAccounts.hackerrankUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Linked Accounts") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = github,
                    onValueChange = { github = it },
                    label = { Text("GitHub URL") },
                    leadingIcon = { Icon(Icons.Default.Code, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = linkedin,
                    onValueChange = { linkedin = it },
                    label = { Text("LinkedIn Profile URL") },
                    leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = portfolio,
                    onValueChange = { portfolio = it },
                    label = { Text("Portfolio Website") },
                    leadingIcon = { Icon(Icons.Default.Language, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = leetcode,
                    onValueChange = { leetcode = it },
                    label = { Text("LeetCode Profile URL") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = codeforces,
                    onValueChange = { codeforces = it },
                    label = { Text("Codeforces Profile URL") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = codechef,
                    onValueChange = { codechef = it },
                    label = { Text("CodeChef Profile URL") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        currentAccounts.copy(
                            githubUrl = github,
                            linkedinUrl = linkedin,
                            portfolioUrl = portfolio,
                            leetcodeUrl = leetcode,
                            codeforcesUrl = codeforces,
                            codechefUrl = codechef,
                            hackerrankUrl = hackerrank
                        )
                    )
                    onDismiss()
                }
            ) {
                Text("Save Accounts")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
