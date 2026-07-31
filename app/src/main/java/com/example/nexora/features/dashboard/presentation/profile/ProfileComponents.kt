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

// --- Role Badge Formatting Helper ---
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
            // Handle raw strings like senior_member_axios_appdev
            cleaned.split("_")
                .joinToString(" ") { word ->
                    word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                }
                .replace("Appdev", "App Dev")
                .replace("Webdev", "Web Dev")
        }
    }
}

// --- Generic Empty State Component ---
@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.size(56.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        if (actionLabel != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onActionClick,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(actionLabel, fontSize = 12.sp)
            }
        }
    }
}

// --- Hero Header Card ---
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HeroHeaderCard(
    user: User?,
    completenessPct: Int,
    onEditPicClick: () -> Unit,
    onEditDetailsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Gradient Banner Cover
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary,
                                MaterialTheme.colorScheme.tertiary
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 45.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile Avatar with Camera Edit FAB
                Box(
                    modifier = Modifier.size(108.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Surface(
                        modifier = Modifier
                            .size(104.dp)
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
                                    modifier = Modifier.size(56.dp),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    // Cloudinary Picture Edit FAB
                    SmallFloatingActionButton(
                        onClick = onEditPicClick,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = CircleShape,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Edit Photo",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Name & Edit Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = user?.name?.ifBlank { "Student User" } ?: "Student User",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = onEditDetailsClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Profile",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Subtitle (Roll No • Branch • Sem)
                Text(
                    text = listOfNotNull(
                        user?.rollNumber?.takeIf { it.isNotBlank() } ?: "2024CS101",
                        user?.branch?.takeIf { it.isNotBlank() } ?: "Computer Science",
                        "${user?.year ?: "2nd Year"} • Sem ${user?.semester ?: 4}"
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Compact Profile Completion Progress Line
                Surface(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Profile Completion",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        LinearProgressIndicator(
                            progress = { completenessPct / 100f },
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$completenessPct%",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Humanized Wrapping Role Badges
                FlowRow(
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val roles = user?.roles?.ifEmpty { listOf("Student") } ?: listOf("Student")
                    roles.forEach { rawRole ->
                        AssistChip(
                            onClick = {},
                            label = {
                                Text(
                                    text = formatRoleBadge(rawRole),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.padding(horizontal = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- Quick Stats Responsive Grid ---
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
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard(
                title = "Attendance",
                value = "${String.format("%.1f", attendancePct)}%",
                subtitle = "Academic",
                icon = Icons.Default.CheckCircle,
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.weight(1f)
            )

            StatCard(
                title = "CGPA",
                value = String.format("%.2f", cgpa),
                subtitle = "Score",
                icon = Icons.Default.Star,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.weight(1f)
            )

            StatCard(
                title = "Clubs",
                value = joinedClubsCount.toString(),
                subtitle = "Societies",
                icon = Icons.Default.Groups,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.weight(1f)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                subtitle = "Honors",
                icon = Icons.Default.EmojiEvents,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.weight(1f)
            )

            StatCard(
                title = "Reputation",
                value = reputation.toString(),
                subtitle = "Points",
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
                .padding(10.dp)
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
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// --- Personal Details Dialog ---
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
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Read-Only Fields Notice
                OutlinedTextField(
                    value = user?.name ?: "",
                    onValueChange = {},
                    label = { Text("Full Name (Institute Control)") },
                    readOnly = true,
                    enabled = false,
                    trailingIcon = { Icon(Icons.Default.Lock, contentDescription = "Read Only") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = user?.rollNumber ?: "",
                    onValueChange = {},
                    label = { Text("Roll Number (Read-Only)") },
                    readOnly = true,
                    enabled = false,
                    trailingIcon = { Icon(Icons.Default.Lock, contentDescription = "Read Only") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = user?.email ?: "",
                    onValueChange = {},
                    label = { Text("Institute Email (Read-Only)") },
                    readOnly = true,
                    enabled = false,
                    trailingIcon = { Icon(Icons.Default.Lock, contentDescription = "Read Only") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Editable Fields
                OutlinedTextField(
                    value = personalEmail,
                    onValueChange = { personalEmail = it },
                    label = { Text("Personal Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = gender,
                        onValueChange = { gender = it },
                        label = { Text("Gender") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dob,
                        onValueChange = { dob = it },
                        label = { Text("Date of Birth") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Residence:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = hostelStatus == "Day Scholar",
                        onClick = { hostelStatus = "Day Scholar" },
                        label = { Text("Day Scholar", fontSize = 12.sp) }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    FilterChip(
                        selected = hostelStatus == "Hostel",
                        onClick = { hostelStatus = "Hostel" },
                        label = { Text("Hostel", fontSize = 12.sp) }
                    )
                }

                AnimatedVisibility(visible = hostelStatus == "Hostel") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = hostelName,
                            onValueChange = { hostelName = it },
                            label = { Text("Hostel Name") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = roomNumber,
                            onValueChange = { roomNumber = it },
                            label = { Text("Room No") },
                            singleLine = true,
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
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// --- Skill Add Dialog ---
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
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = skillName,
                    onValueChange = { skillName = it },
                    label = { Text("Skill Name (e.g. Kotlin, React, Docker)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Category", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                ScrollableTabRow(selectedTabIndex = selectedCategory.ordinal, edgePadding = 0.dp) {
                    SkillCategory.values().forEach { cat ->
                        Tab(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            text = { Text(cat.displayName, fontSize = 11.sp) }
                        )
                    }
                }

                Text("Proficiency Level", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SkillProficiency.values().forEach { prof ->
                        FilterChip(
                            selected = selectedProficiency == prof,
                            onClick = { selectedProficiency = prof },
                            label = { Text(prof.displayName, fontSize = 10.sp) },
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

// --- Achievement Add Dialog ---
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

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> imageUri = uri }
    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> pdfUri = uri }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Achievement", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (e.g. Smart India Hackathon Winner)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = issuedBy,
                    onValueChange = { issuedBy = it },
                    label = { Text("Issued By (e.g. Ministry of Education)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date (e.g. Aug 2024)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Certificate Attachments", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { imagePicker.launch("image/*") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (imageUri != null) "Photo Set" else "Add Photo", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = { pdfPicker.launch("application/pdf") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (pdfUri != null) "PDF Set" else "Add PDF", fontSize = 11.sp)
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

// --- Role Request Dialog ---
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
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Target Role", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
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
                    singleLine = true,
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
                    Text(if (docUri != null) "Document Attached" else "Attach Document (Optional)")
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

// --- Linked Accounts Dialog ---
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
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = github,
                    onValueChange = { github = it },
                    label = { Text("GitHub Profile URL") },
                    leadingIcon = { Icon(Icons.Default.Code, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = linkedin,
                    onValueChange = { linkedin = it },
                    label = { Text("LinkedIn Profile URL") },
                    leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = portfolio,
                    onValueChange = { portfolio = it },
                    label = { Text("Portfolio Website URL") },
                    leadingIcon = { Icon(Icons.Default.Language, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = leetcode,
                    onValueChange = { leetcode = it },
                    label = { Text("LeetCode Profile URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = codeforces,
                    onValueChange = { codeforces = it },
                    label = { Text("Codeforces Profile URL") },
                    singleLine = true,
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
                            codeforcesUrl = codeforces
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
