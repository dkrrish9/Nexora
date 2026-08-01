package com.example.nexora.features.dashboard.presentation.profile

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.nexora.features.clubs.domain.model.Organization
import com.example.nexora.features.dashboard.domain.model.*
import com.example.nexora.features.events.domain.model.Event

// ═══════════════════════════════════════════════════════════════
//  PROFILE COVER HEADER
//  240dp cover (gradient or image) + overlapping avatar + name
// ═══════════════════════════════════════════════════════════════

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileCoverHeader(
    user: User?,
    completenessPct: Int,
    isOwnProfile: Boolean,
    onEditPicClick: () -> Unit = {},
    onEditBannerClick: () -> Unit = {},
    onEditDetailsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.background

    Column(modifier = modifier.fillMaxWidth()) {
        // Cover photo area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
        ) {
            // Cover image or gradient
            if (user?.bannerPicUrl?.isNotBlank() == true) {
                AsyncImage(
                    model = user.bannerPicUrl,
                    contentDescription = "Cover Photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f),
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)
                                )
                            )
                        )
                )
            }

            // Fade to background at bottom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, bg)
                        )
                    )
            )

            // Edit banner button (own profile only)
            if (isOwnProfile) {
                FilledTonalIconButton(
                    onClick = onEditBannerClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(36.dp)
                ) {
                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = "Change Cover",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Avatar + Identity (overlaps cover by pulling up)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-52).dp)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar
            Box(contentAlignment = Alignment.BottomEnd) {
                Surface(
                    modifier = Modifier
                        .size(104.dp)
                        .border(4.dp, MaterialTheme.colorScheme.background, CircleShape),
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
                                Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(52.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                if (isOwnProfile) {
                    SmallFloatingActionButton(
                        onClick = onEditPicClick,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = CircleShape,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Change Photo", modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Name + edit
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = user?.name?.ifBlank { "Student" } ?: "Student",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isOwnProfile) {
                    IconButton(onClick = onEditDetailsClick, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Subtitle: Branch . Semester
            Text(
                text = listOfNotNull(
                    user?.branch?.takeIf { it.isNotBlank() },
                    "Semester ${user?.semester ?: 3}"
                ).joinToString(" \u2022 "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Role badges
            val roles = user?.roles?.ifEmpty { listOf("Student") } ?: listOf("Student")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                roles.forEach { rawRole ->
                    SuggestionChip(
                        onClick = {},
                        label = {
                            Text(
                                text = formatRoleBadge(rawRole),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                        },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            // Profile completion (own profile only)
            if (isOwnProfile && completenessPct < 100) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Profile Completion",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(10.dp))
                        LinearProgressIndicator(
                            progress = { completenessPct / 100f },
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "$completenessPct%",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}


// ═══════════════════════════════════════════════════════════════
//  STATS ROW — 6-cell colorful grid
// ═══════════════════════════════════════════════════════════════

private val StatGreen = Color(0xFF4CAF50)
private val StatPurple = Color(0xFF9C27B0)
private val StatBlue = Color(0xFF2196F3)
private val StatAmber = Color(0xFFFF9800)
private val StatGold = Color(0xFFFFD700)
private val StatTeal = Color(0xFF009688)

@Composable
fun ProfileStatsRow(
    attendancePct: Float,
    cgpa: Float,
    clubsCount: Int,
    eventsCount: Int,
    achievementsCount: Int,
    reputation: Int,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniStatCard("Attendance", "${String.format("%.0f", attendancePct)}%", Icons.Outlined.CheckCircle, StatGreen, Modifier.weight(1f))
            MiniStatCard("CGPA", String.format("%.1f", cgpa), Icons.Outlined.Star, StatPurple, Modifier.weight(1f))
            MiniStatCard("Clubs", clubsCount.toString(), Icons.Outlined.Groups, StatBlue, Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniStatCard("Events", eventsCount.toString(), Icons.Outlined.Event, StatAmber, Modifier.weight(1f))
            MiniStatCard("Achievements", achievementsCount.toString(), Icons.Outlined.EmojiEvents, StatGold, Modifier.weight(1f))
            MiniStatCard("Reputation", reputation.toString(), Icons.Outlined.Verified, StatTeal, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MiniStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.08f),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, accent.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = accent)
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 10.sp
            )
        }
    }
}


// ═══════════════════════════════════════════════════════════════
//  TAB ROW — Overview / Portfolio / Activity
// ═══════════════════════════════════════════════════════════════

enum class ProfileTab(val title: String) {
    OVERVIEW("Overview"),
    PORTFOLIO("Portfolio"),
    ACTIVITY("Activity")
}

@Composable
fun ProfileTabRow(
    selectedTab: ProfileTab,
    onTabSelected: (ProfileTab) -> Unit,
    modifier: Modifier = Modifier
) {
    TabRow(
        selectedTabIndex = selectedTab.ordinal,
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.4f),
        contentColor = MaterialTheme.colorScheme.primary,
        divider = {}
    ) {
        ProfileTab.entries.forEach { tab ->
            Tab(
                selected = selectedTab == tab,
                onClick = { onTabSelected(tab) },
                text = {
                    Text(
                        tab.title,
                        fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 13.sp
                    )
                }
            )
        }
    }
}


// ═══════════════════════════════════════════════════════════════
//  SECTION HEADER — reusable title with icon + optional action
// ═══════════════════════════════════════════════════════════════

@Composable
fun SectionHeader(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    trailingAction: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.weight(1f)
        )
        trailingAction?.invoke()
    }
}


// ═══════════════════════════════════════════════════════════════
//  ABOUT ME SECTION
// ═══════════════════════════════════════════════════════════════

@Composable
fun AboutMeSection(
    bio: String?,
    isOwnProfile: Boolean = false,
    onEditClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val displayBio = bio?.takeIf { it.isNotBlank() }
    if (displayBio != null || isOwnProfile) {
        Column(modifier = modifier.fillMaxWidth()) {
            SectionHeader(
                title = "About",
                icon = Icons.Outlined.Info,
                trailingAction = if (isOwnProfile) {
                    { IconButton(onClick = onEditClick, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary) } }
                } else null
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = displayBio ?: "No bio added yet. Tap edit to tell others about yourself.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (displayBio != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                lineHeight = 22.sp
            )
        }
    }
}


// ═══════════════════════════════════════════════════════════════
//  PERSONAL INFO — icon-labeled rows (Material Icons, no emojis)
// ═══════════════════════════════════════════════════════════════

@Composable
fun PersonalInfoSection(
    user: User?,
    showEmail: Boolean = true,
    showPhone: Boolean = true,
    isOwnProfile: Boolean = false,
    onEditClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(
            title = "Personal Information",
            icon = Icons.Outlined.Person,
            trailingAction = if (isOwnProfile) {
                { IconButton(onClick = onEditClick, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary) } }
            } else null
        )
        Spacer(Modifier.height(8.dp))

        InfoRow(Icons.Outlined.Badge, "Full Name", user?.name?.ifBlank { "Student" } ?: "Student")
        InfoRow(Icons.Outlined.School, "Roll Number", user?.rollNumber?.ifBlank { "N/A" } ?: "N/A")

        if (showEmail) {
            InfoRow(Icons.Outlined.Email, "Institute Email", user?.email?.ifBlank { "N/A" } ?: "N/A")
            if (isOwnProfile && user?.personalEmail?.isNotBlank() == true) {
                InfoRow(Icons.Outlined.AlternateEmail, "Personal Email", user.personalEmail)
            }
        }

        if (showPhone && (isOwnProfile || user?.phoneNumber?.isNotBlank() == true)) {
            InfoRow(Icons.Outlined.Phone, "Phone", user?.phoneNumber?.ifBlank { "Not provided" } ?: "Not provided")
        }

        if (isOwnProfile) {
            InfoRow(Icons.Outlined.Wc, "Gender / DOB", "${user?.gender?.ifBlank { "Unspecified" } ?: "Unspecified"} \u2022 ${user?.dob?.ifBlank { "Unspecified" } ?: "Unspecified"}")
        }

        InfoRow(
            Icons.Outlined.Home,
            "Residence",
            if (user?.hostelStatus == "Hostel") "Hostel (${user.hostelName} - ${user.roomNumber})" else "Day Scholar"
        )
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


// ═══════════════════════════════════════════════════════════════
//  ACADEMIC SNAPSHOT
// ═══════════════════════════════════════════════════════════════

@Composable
fun AcademicSnapshotSection(
    user: User?,
    attendancePct: Float,
    cgpa: Float,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(title = "Academic Snapshot", icon = Icons.Outlined.School)
        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(Modifier.weight(1f)) {
                InfoRow(Icons.Outlined.AccountTree, "Branch", user?.branch?.ifBlank { "N/A" } ?: "N/A")
                InfoRow(Icons.Outlined.CalendarMonth, "Semester", "Semester ${user?.semester ?: 3}")
                InfoRow(Icons.Outlined.ViewModule, "Section", user?.section?.ifBlank { "N/A" } ?: "N/A")
            }
            Column(Modifier.weight(1f)) {
                InfoRow(Icons.Outlined.Star, "CGPA", String.format("%.2f", cgpa))
                InfoRow(Icons.Outlined.CheckCircle, "Attendance", "${String.format("%.1f", attendancePct)}%")
                InfoRow(Icons.Outlined.DateRange, "Year", user?.year?.ifBlank { "N/A" } ?: "N/A")
            }
        }
    }
}


// ═══════════════════════════════════════════════════════════════
//  SKILLS BY CATEGORY
// ═══════════════════════════════════════════════════════════════

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsByCategorySection(
    skills: List<Skill>,
    isOwnProfile: Boolean = false,
    onAddSkillClick: () -> Unit = {},
    onDeleteSkill: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().animateContentSize()) {
        SectionHeader(
            title = "Skills",
            icon = Icons.Outlined.Psychology,
            trailingAction = if (isOwnProfile) {
                {
                    FilledTonalButton(
                        onClick = onAddSkillClick,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add", fontSize = 12.sp)
                    }
                }
            } else null
        )
        Spacer(Modifier.height(8.dp))

        if (skills.isEmpty()) {
            EmptyHint(
                if (isOwnProfile) "No skills added yet. Showcase your programming languages, frameworks, and tools."
                else "No skills listed."
            )
        } else {
            // Group by category
            val grouped = skills.groupBy { it.category }
            grouped.forEach { (category, categorySkills) ->
                Text(
                    category.displayName,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categorySkills.forEach { skill ->
                        if (isOwnProfile) {
                            InputChip(
                                selected = false,
                                onClick = {},
                                label = { Text(skill.name, fontSize = 12.sp) },
                                trailingIcon = {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Remove",
                                        modifier = Modifier.size(14.dp).clickable { onDeleteSkill(skill.id) }
                                    )
                                }
                            )
                        } else {
                            SuggestionChip(onClick = {}, label = { Text(skill.name, fontSize = 12.sp) })
                        }
                    }
                }
            }
        }
    }
}


// ═══════════════════════════════════════════════════════════════
//  ACHIEVEMENTS LIST
// ═══════════════════════════════════════════════════════════════

@Composable
fun AchievementsList(
    achievements: List<Achievement>,
    isOwnProfile: Boolean = false,
    onAddClick: () -> Unit = {},
    onDeleteClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().animateContentSize()) {
        SectionHeader(
            title = "Achievements",
            icon = Icons.Outlined.EmojiEvents,
            trailingAction = if (isOwnProfile) {
                {
                    FilledTonalButton(
                        onClick = onAddClick,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add", fontSize = 12.sp)
                    }
                }
            } else null
        )
        Spacer(Modifier.height(8.dp))

        if (achievements.isEmpty()) {
            EmptyHint(
                if (isOwnProfile) "No achievements recorded. Add hackathons, coding awards, and certificates."
                else "No achievements listed."
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                achievements.forEach { ach ->
                    AchievementRow(ach, isOwnProfile, onDeleteClick)
                }
            }
        }
    }
}

@Composable
private fun AchievementRow(
    achievement: Achievement,
    isOwnProfile: Boolean,
    onDelete: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Text(
                achievement.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${achievement.category.displayName} \u2022 ${achievement.issuedBy} (${achievement.date})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (achievement.description.isNotBlank()) {
                Text(
                    achievement.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (isOwnProfile) {
            IconButton(onClick = { onDelete(achievement.id) }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
            }
        }
    }
}


// ═══════════════════════════════════════════════════════════════
//  CLUBS LIST
// ═══════════════════════════════════════════════════════════════

@Composable
fun ClubsList(
    clubs: List<Organization>,
    isOwnProfile: Boolean = false,
    onClubClick: (String) -> Unit = {},
    onExploreClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(
            title = "Clubs & Societies",
            icon = Icons.Outlined.Groups,
            trailingAction = if (isOwnProfile && clubs.isEmpty()) {
                {
                    TextButton(onClick = onExploreClick) {
                        Text("Explore", fontSize = 12.sp)
                    }
                }
            } else null
        )
        Spacer(Modifier.height(8.dp))

        if (clubs.isEmpty()) {
            EmptyHint(
                if (isOwnProfile) "No clubs joined yet. Explore campus clubs and societies."
                else "Not a member of any clubs."
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(clubs) { club ->
                    Surface(
                        modifier = Modifier
                            .width(140.dp)
                            .clickable { onClubClick(club.organizationId) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f),
                        border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Icon(Icons.Default.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(club.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(club.category.name, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}


// ═══════════════════════════════════════════════════════════════
//  EVENTS LIST
// ═══════════════════════════════════════════════════════════════

@Composable
fun EventsList(
    events: List<Event>,
    onEventClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(title = "Events", icon = Icons.Outlined.Event)
        Spacer(Modifier.height(8.dp))

        if (events.isEmpty()) {
            EmptyHint("No events registered.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                events.forEach { ev ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onEventClick(ev.eventId) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Event, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(ev.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(ev.venue, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}


// ═══════════════════════════════════════════════════════════════
//  COMMUNITY STATS
// ═══════════════════════════════════════════════════════════════

@Composable
fun CommunityStatsSection(
    user: User?,
    stats: Map<String, Int>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(title = "Community", icon = Icons.Outlined.Forum)
        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            CommunityStatItem("Posts", stats["posts"] ?: 0)
            CommunityStatItem("Replies", stats["replies"] ?: 0)
            CommunityStatItem("Listings", stats["marketplace"] ?: 0)
            CommunityStatItem("Reputation", user?.communityReputation ?: 0, highlight = true)
        }
    }
}

@Composable
private fun CommunityStatItem(label: String, value: Int, highlight: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value.toString(),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}


// ═══════════════════════════════════════════════════════════════
//  LINKED ACCOUNTS
// ═══════════════════════════════════════════════════════════════

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LinkedAccountChips(
    linkedAccounts: LinkedAccounts,
    isOwnProfile: Boolean = false,
    onEditClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    val hasAny = linkedAccounts.githubUrl.isNotBlank() || linkedAccounts.linkedinUrl.isNotBlank() ||
            linkedAccounts.portfolioUrl.isNotBlank() || linkedAccounts.leetcodeUrl.isNotBlank() ||
            linkedAccounts.codeforcesUrl.isNotBlank()

    if (hasAny || isOwnProfile) {
        Column(modifier = modifier.fillMaxWidth()) {
            SectionHeader(
                title = "Linked Accounts",
                icon = Icons.Outlined.Link,
                trailingAction = if (isOwnProfile) {
                    { IconButton(onClick = onEditClick, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Edit, contentDescription = "Edit Links", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary) } }
                } else null
            )
            Spacer(Modifier.height(8.dp))

            if (!hasAny) {
                EmptyHint("No linked accounts. Add your GitHub, LinkedIn, or portfolio.")
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (linkedAccounts.githubUrl.isNotBlank()) AssistChip(onClick = { uriHandler.openUri(linkedAccounts.githubUrl) }, label = { Text("GitHub") }, leadingIcon = { Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp)) })
                    if (linkedAccounts.linkedinUrl.isNotBlank()) AssistChip(onClick = { uriHandler.openUri(linkedAccounts.linkedinUrl) }, label = { Text("LinkedIn") }, leadingIcon = { Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp)) })
                    if (linkedAccounts.portfolioUrl.isNotBlank()) AssistChip(onClick = { uriHandler.openUri(linkedAccounts.portfolioUrl) }, label = { Text("Portfolio") }, leadingIcon = { Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(16.dp)) })
                    if (linkedAccounts.leetcodeUrl.isNotBlank()) AssistChip(onClick = { uriHandler.openUri(linkedAccounts.leetcodeUrl) }, label = { Text("LeetCode") })
                    if (linkedAccounts.codeforcesUrl.isNotBlank()) AssistChip(onClick = { uriHandler.openUri(linkedAccounts.codeforcesUrl) }, label = { Text("Codeforces") })
                }
            }
        }
    }
}


// ═══════════════════════════════════════════════════════════════
//  SECTION DIVIDER — subtle line between sections
// ═══════════════════════════════════════════════════════════════

@Composable
fun ProfileSectionDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(vertical = 4.dp),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    )
}


// ═══════════════════════════════════════════════════════════════
//  EMPTY HINT — subtle text for empty sections
// ═══════════════════════════════════════════════════════════════

@Composable
fun EmptyHint(message: String, modifier: Modifier = Modifier) {
    Text(
        message,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        modifier = modifier.padding(vertical = 8.dp)
    )
}
