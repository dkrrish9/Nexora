package com.example.nexora.features.dashboard.presentation.profile.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nexora.R
import com.example.nexora.data.model.User
import com.example.nexora.features.dashboard.domain.model.LinkedAccounts
import com.example.nexora.features.dashboard.domain.model.RoleRequest
import com.example.nexora.features.dashboard.domain.model.Skill

@Composable
fun PersonalInformationCard(
    user: User,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
    isOwnProfile: Boolean = true,
    privacySettings: com.example.nexora.features.dashboard.domain.model.PrivacySettings? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Personal Information",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (isOwnProfile) {
                    IconButton(onClick = onEditClick, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Personal Information",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            PersonalInfoRow(Icons.Default.Person, "Full Name", user.name)
            PersonalInfoRow(Icons.Default.Badge, "Roll Number", user.rollNumber)
            
            PersonalInfoRow(Icons.Default.Email, "Institute Email", user.email)
            val showEmail = isOwnProfile || privacySettings?.showEmail != false
            if (showEmail) {
                PersonalInfoRow(Icons.Default.MailOutline, "Personal Email", if (user.personalEmail.isBlank()) "Not Added" else user.personalEmail)
            } else {
                PersonalInfoRow(Icons.Default.MailOutline, "Personal Email", "Hidden")
            }
            
            val showPhone = isOwnProfile || privacySettings?.showPhoneNumber != false
            if (showPhone) {
                PersonalInfoRow(Icons.Default.Phone, "Phone Number", if (user.phoneNumber.isBlank()) "Not Added" else user.phoneNumber)
            } else {
                PersonalInfoRow(Icons.Default.Phone, "Phone Number", "Hidden")
            }
            
            PersonalInfoRow(Icons.Default.Wc, "Gender", if (user.gender.isBlank()) "Not Added" else user.gender)
            PersonalInfoRow(Icons.Default.Cake, "Date of Birth", if (user.dob.isBlank()) "Not Added" else user.dob)
            
            val hostelInfo = if (user.hostelStatus == "Day Scholar") {
                "Day Scholar"
            } else if (user.hostelName.isNotBlank() || user.roomNumber.isNotBlank()) {
                "${user.hostelName} - Room ${user.roomNumber}"
            } else {
                "Not Added"
            }
            PersonalInfoRow(Icons.Default.Home, "Hostel / Room", hostelInfo)
        }
    }
}

@Composable
private fun PersonalInfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = if (value == "Not Added") MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun RoleRequestsCard(
    requests: List<RoleRequest>,
    userRoles: List<String> = emptyList(),
    onApplyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Role Requests",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(onClick = onApplyClick) {
                    Text("Apply for Role")
                }
            }

            val validRoles = listOf("CR", "CLASS_REPRESENTATIVE", "MESS_COMMITTEE", "EVENT_MANAGER", "SENIOR_EVENT_MANAGER", "PLACEMENT_CELL")
            val normUserRoles = remember(userRoles) { userRoles.map { it.lowercase().trim() } }

            val displayRequests = remember(requests, normUserRoles) {
                requests
                    .filter { req ->
                        val rKey = req.requestedRole.uppercase().trim().replace(" ", "_")
                        validRoles.any { v -> rKey.contains(v) || v.contains(rKey) }
                    }
                    .sortedByDescending { it.createdAt }
                    .distinctBy { it.requestedRole.lowercase().trim() }
            }

            if (displayRequests.isEmpty()) {
                Text(
                    text = "No role requests submitted yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                displayRequests.forEach { request ->
                    val reqKey = request.requestedRole.lowercase().trim().replace(" ", "_")
                    val isApprovedInUser = normUserRoles.any { r ->
                        r == reqKey ||
                        (reqKey.contains("cr") && (r == "cr" || r == "class_representative")) ||
                        (reqKey.contains("mess") && r.contains("mess")) ||
                        (reqKey.contains("senior_event") && r.contains("senior_event")) ||
                        (reqKey.contains("event") && !reqKey.contains("senior") && r == "event_manager") ||
                        (reqKey.contains("placement") && r.contains("placement"))
                    }

                    val effectiveStatusStr = if (isApprovedInUser) "APPROVED" else request.status.name.uppercase()

                    val roleTitle = when (request.requestedRole.uppercase().trim()) {
                        "CR", "CLASS_REPRESENTATIVE", "CLASS REPRESENTATIVE (CR)" -> "Class Representative (CR)"
                        "MESS_COMMITTEE", "MESS COMMITTEE" -> "Mess Committee"
                        "EVENT_MANAGER", "EVENT MANAGER" -> "Event Manager"
                        "SENIOR_EVENT_MANAGER", "SENIOR EVENT MANAGER" -> "Senior Event Manager"
                        "PLACEMENT_CELL", "PLACEMENT CELL" -> "Placement Cell"
                        else -> request.requestedRole.replace("_", " ").lowercase().split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = roleTitle,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${request.organization} • ${java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date(request.createdAt))}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        // Status Badge
                        val (containerColor, contentColor, statusText) = when (effectiveStatusStr) {
                            "APPROVED" -> Triple(androidx.compose.ui.graphics.Color(0xFFE8F5E9), androidx.compose.ui.graphics.Color(0xFF2E7D32), "✓ APPROVED")
                            "REJECTED" -> Triple(androidx.compose.ui.graphics.Color(0xFFFFEBEE), androidx.compose.ui.graphics.Color(0xFFC62828), "✕ REJECTED")
                            else -> Triple(androidx.compose.ui.graphics.Color(0xFFFFF8E1), androidx.compose.ui.graphics.Color(0xFFF57F17), "⏳ PENDING")
                        }
                        
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = containerColor,
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = contentColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (request != displayRequests.last()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsSection(
    skills: List<Skill>,
    onAddClick: () -> Unit,
    onDeleteSkill: (String) -> Unit,
    onViewAllClick: () -> Unit,
    modifier: Modifier = Modifier,
    isOwnProfile: Boolean = true
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Skills",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (isOwnProfile) {
                    Row {
                        IconButton(onClick = onAddClick) {
                            Icon(Icons.Default.Add, contentDescription = "Add Skill", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))

            if (skills.isEmpty()) {
                Text(
                    text = "No skills added yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    skills.forEach { skill ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                                Text(
                                    text = skill.name,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                if (isOwnProfile) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Delete Skill",
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(16.dp).clickable { onDeleteSkill(skill.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LinkedAccountsSection(
    linkedAccounts: LinkedAccounts,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
    isOwnProfile: Boolean = true
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Linked Accounts",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (isOwnProfile) {
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Linked Accounts", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            
            var hasLinks = false

            if (linkedAccounts.githubUrl.isNotBlank()) {
                hasLinks = true
                LinkedAccountRowVector(R.drawable.ic_github, "GitHub", linkedAccounts.githubUrl)
            }
            if (linkedAccounts.linkedinUrl.isNotBlank()) {
                hasLinks = true
                LinkedAccountRowVector(R.drawable.ic_linkedin, "LinkedIn", linkedAccounts.linkedinUrl)
            }
            if (linkedAccounts.portfolioUrl.isNotBlank()) {
                hasLinks = true
                LinkedAccountRowVector(R.drawable.ic_portfolio, "Portfolio Website", linkedAccounts.portfolioUrl)
            }
            if (linkedAccounts.leetcodeUrl.isNotBlank()) {
                hasLinks = true
                LinkedAccountRowVector(R.drawable.ic_leetcode, "LeetCode", linkedAccounts.leetcodeUrl)
            }
            if (linkedAccounts.codechefUrl.isNotBlank()) {
                hasLinks = true
                LinkedAccountRowVector(R.drawable.ic_codechef, "CodeChef", linkedAccounts.codechefUrl)
            }
            if (linkedAccounts.codeforcesUrl.isNotBlank()) {
                hasLinks = true
                LinkedAccountRowVector(R.drawable.ic_codeforces, "Codeforces", linkedAccounts.codeforcesUrl)
            }

            if (!hasLinks) {
                Text(
                    text = "No accounts linked yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun LinkedAccountRowVector(iconRes: Int, platform: String, url: String) {
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { uriHandler.openUri(url) }.padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = platform,
            tint = androidx.compose.ui.graphics.Color.Unspecified, // Keep original SVG colors
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = platform,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = url.substringAfter("://").removeSuffix("/"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Open Link",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
