package com.example.nexora.features.dashboard.presentation.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.data.model.User
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import com.example.nexora.features.community.domain.repository.CommunityRepository
import com.example.nexora.features.dashboard.domain.model.*
import com.example.nexora.features.dashboard.domain.repository.ProfileRepository
import com.example.nexora.features.events.domain.model.Event
import com.example.nexora.features.events.domain.repository.EventsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.example.nexora.features.academics.domain.model.PersonalActivity
import com.example.nexora.features.academics.domain.model.PersonalAttendanceRecord
import com.example.nexora.features.academics.domain.repository.PersonalAttendanceRepository

data class ProfileUiState(
    val user: User? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val skills: List<Skill> = emptyList(),
    val achievements: List<Achievement> = emptyList(),
    val roleRequests: List<RoleRequest> = emptyList(),
    val privacySettings: PrivacySettings = PrivacySettings(),
    val notificationPreferences: NotificationPreferences = NotificationPreferences(),
    val linkedAccounts: LinkedAccounts = LinkedAccounts(),
    val completeness: ProfileCompleteness = ProfileCompleteness(),
    val attendancePercentage: Float = 0f,
    val attendanceRecords: List<com.example.nexora.features.academics.domain.model.AttendanceRecord> = emptyList(),
    val personalActivities: List<PersonalActivity> = emptyList(),
    val personalRecords: List<PersonalAttendanceRecord> = emptyList(),
    val registeredEvents: List<Event> = emptyList(),
    val communityStats: Map<String, Int> = emptyMap()
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val profileRepository: ProfileRepository,
    private val academicsRepository: AcademicsRepository,
    private val eventsRepository: EventsRepository,
    private val communityRepository: CommunityRepository,
    private val personalAttendanceRepository: PersonalAttendanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfileData()
    }

    fun loadProfileData() {
        val currentUid = authRepository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            // 1. Observe User details reactively
            launch {
                userRepository.observeUser(currentUid).collect { user ->
                    if (user != null) {
                        _uiState.update { state ->
                            val updated = state.copy(user = user)
                            updated.copy(completeness = calculateCompleteness(updated))
                        }
                    }
                }
            }

            try {
                userRepository.getUser(currentUid)
                val remoteAccounts = profileRepository.getLinkedAccountsRemote(currentUid).getOrNull()
                if (remoteAccounts != null) {
                    profileRepository.updateLinkedAccounts(remoteAccounts)
                }
            } catch (e: Exception) {
                // Ignore silent sync errors
            }

            // 2. Observe Skills
            launch {
                profileRepository.observeSkills(currentUid).collect { skillsList ->
                    _uiState.update { state ->
                        val updatedState = state.copy(skills = skillsList)
                        updatedState.copy(completeness = calculateCompleteness(updatedState))
                    }
                }
            }

            // 3. Observe Achievements
            launch {
                profileRepository.observeAchievements(currentUid).collect { achList ->
                    _uiState.update { state ->
                        val distinctAchievements = achList.distinctBy { it.title.trim().lowercase() }
                        val updatedState = state.copy(achievements = distinctAchievements)
                        updatedState.copy(completeness = calculateCompleteness(updatedState))
                    }
                }
            }

            // 4. Observe Role Requests
            launch {
                profileRepository.observeRoleRequests(currentUid).collect { reqList ->
                    _uiState.update { it.copy(roleRequests = reqList) }
                }
            }

            // 5. Observe Privacy Settings
            launch {
                profileRepository.observePrivacySettings(currentUid).collect { priv ->
                    _uiState.update { it.copy(privacySettings = priv) }
                }
            }

            // 6. Observe Notification Preferences
            launch {
                profileRepository.observeNotificationPreferences(currentUid).collect { notif ->
                    _uiState.update { it.copy(notificationPreferences = notif) }
                }
            }

            // 7. Observe Linked Accounts
            launch {
                profileRepository.observeLinkedAccounts(currentUid).collect { accounts ->
                    _uiState.update { state ->
                        val updatedState = state.copy(linkedAccounts = accounts)
                        updatedState.copy(completeness = calculateCompleteness(updatedState))
                    }
                }
            }

            // 9. Observe Registered Events
            launch {
                eventsRepository.observeEvents().collect { allEvents ->
                    _uiState.update { it.copy(registeredEvents = allEvents.take(4)) }
                }
            }

            // 10. Observe Community Stats
            launch {
                kotlinx.coroutines.flow.combine(
                    communityRepository.getDiscussions(),
                    communityRepository.getLostFoundItems(),
                    communityRepository.getMarketplaceListings(),
                    communityRepository.getTeams(),
                    communityRepository.getCommentsByUser(currentUid)
                ) { discussions, lostFounds, marketplace, teams, comments ->
                    val myPosts = discussions.count { it.authorId == currentUid }
                    val myMarketplace = marketplace.count { it.sellerId == currentUid }
                    val myTeams = teams.count { it.leaderId == currentUid }
                    val myLostFound = lostFounds.count { it.reporterId == currentUid }
                    val myReplies = comments.size
                    
                    mapOf(
                        "posts" to myPosts,
                        "replies" to myReplies,
                        "marketplace" to myMarketplace,
                        "teamFinder" to myTeams,
                        "lostFound" to myLostFound
                    )
                }.collect { stats ->
                    _uiState.update { it.copy(communityStats = stats) }
                }
            }

            // 10. Academics calculation (Attendance)
            launch {
                val userFlow = userRepository.observeUser(currentUid)
                userFlow.collect { user ->
                    if (user != null) {
                        kotlinx.coroutines.flow.combine(
                            academicsRepository.observeSubjects(user.branch, user.semester),
                            academicsRepository.observeAttendance(currentUid)
                        ) { subjects, records ->
                            subjects.map { subject ->
                                val record = records.find { it.subjectName == subject.subjectName }
                                record ?: com.example.nexora.features.academics.domain.model.AttendanceRecord(
                                    id = "empty_${subject.id}",
                                    subjectName = subject.subjectName,
                                    classesAttended = 0,
                                    totalClasses = 0,
                                    branch = user.branch,
                                    semester = user.semester,
                                    studentId = user.rollNumber
                                )
                            }
                        }.collect { allRecords ->
                            val totalClasses = allRecords.sumOf { it.totalClasses }
                            val attendedClasses = allRecords.sumOf { it.classesAttended }
                            val pct = if (totalClasses > 0) (attendedClasses.toFloat() / totalClasses.toFloat()) * 100f else 0f
                            
                            _uiState.update { it.copy(
                                attendancePercentage = pct,
                                attendanceRecords = allRecords
                            ) }
                        }
                    }
                }
            }

            launch {
                personalAttendanceRepository.observeActivities(currentUid).collect { activities ->
                    _uiState.update { it.copy(personalActivities = activities) }
                }
            }

            launch {
                personalAttendanceRepository.observeAllAttendanceRecords(currentUid).collect { records ->
                    _uiState.update { it.copy(personalRecords = records) }
                }
            }

            // Remote sync
            try {
                profileRepository.refreshSkills(currentUid)
                profileRepository.refreshAchievements(currentUid)
            } catch (e: Exception) {
                // Ignore silent sync errors
            }

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    completeness = calculateCompleteness(state)
                )
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            loadProfileData()
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    private fun calculateCompleteness(state: ProfileUiState): ProfileCompleteness {
        var score = 0
        val missing = mutableListOf<String>()

        val u = state.user
        if (u?.profilePicUrl?.isNotBlank() == true) {
            score += 15
        } else {
            missing.add("Profile Picture")
        }

        if (u?.bio?.isNotBlank() == true) {
            score += 10
        } else {
            missing.add("Bio / About Me")
        }

        if (state.skills.isNotEmpty()) {
            score += 15
        } else {
            missing.add("Skills")
        }

        if (state.achievements.isNotEmpty()) {
            score += 10
        } else {
            missing.add("Achievements")
        }

        val acc = state.linkedAccounts
        if (acc.githubUrl.isNotBlank() || acc.linkedinUrl.isNotBlank() || acc.portfolioUrl.isNotBlank()) {
            score += 10
        } else {
            missing.add("Linked Accounts")
        }

        if (u?.personalEmail?.isNotBlank() == true && u.phoneNumber.isNotBlank()) {
            score += 40
        } else {
            missing.add("Contact Information")
        }

        return ProfileCompleteness(percentage = score.coerceAtMost(100), missingItems = missing)
    }

    fun updatePersonalDetails(
        personalEmail: String,
        phoneNumber: String,
        gender: String,
        dob: String,
        hostelStatus: String,
        hostelName: String,
        roomNumber: String,
        bio: String
    ) {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = profileRepository.updatePersonalDetails(
                user = currentUser,
                personalEmail = personalEmail,
                phoneNumber = phoneNumber,
                gender = gender,
                dob = dob,
                hostelStatus = hostelStatus,
                hostelName = hostelName,
                roomNumber = roomNumber,
                bio = bio
            )
            if (res.isSuccess) {
                // Also sync with Campus Network Directory
                try {
                    val skillNames = _uiState.value.skills.map { it.name }
                    communityRepository.updateProfile(
                        uid = currentUser.uid,
                        bio = bio,
                        skills = skillNames,
                        interests = currentUser.interests,
                        techStack = currentUser.techStack,
                        githubUrl = _uiState.value.linkedAccounts.githubUrl,
                        linkedinUrl = _uiState.value.linkedAccounts.linkedinUrl,
                        projects = currentUser.projects
                    )
                } catch (e: Exception) {
                    // Ignore directory sync error if offline
                }

                _uiState.update { it.copy(successMessage = "Personal details updated successfully!") }
                loadProfileData()
            } else {
                _uiState.update { it.copy(errorMessage = res.exceptionOrNull()?.message ?: "Failed to update profile") }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun uploadProfilePicture(uri: Uri) {
        val uid = authRepository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = profileRepository.uploadProfilePicture(uid, uri)
            if (res.isSuccess) {
                _uiState.update { it.copy(successMessage = "Profile picture updated successfully!") }
                loadProfileData()
            } else {
                _uiState.update { it.copy(errorMessage = "Failed to upload picture") }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun uploadBannerPicture(uri: Uri) {
        val uid = authRepository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = profileRepository.uploadBannerPicture(uid, uri)
            if (res.isSuccess) {
                _uiState.update { it.copy(successMessage = "Banner updated successfully!") }
                loadProfileData()
            } else {
                _uiState.update { it.copy(errorMessage = "Failed to upload banner") }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun addSkill(name: String, category: SkillCategory, proficiency: SkillProficiency) {
        val uid = authRepository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            val skill = Skill(id = java.util.UUID.randomUUID().toString(), userId = uid, name = name, category = category, proficiency = proficiency)
            val res = profileRepository.saveSkill(skill)
            if (res.isSuccess) {
                _uiState.update { it.copy(successMessage = "Skill added!") }
            } else {
                _uiState.update { it.copy(errorMessage = "Failed to add skill") }
            }
        }
    }

    fun deleteSkill(skillId: String) {
        val uid = authRepository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            profileRepository.deleteSkill(uid, skillId)
        }
    }

    fun addAchievement(
        title: String,
        category: AchievementCategory,
        description: String,
        date: String,
        issuedBy: String,
        imageUri: Uri?,
        pdfUri: Uri?
    ) {
        val uid = authRepository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val achievement = Achievement(
                id = java.util.UUID.randomUUID().toString(),
                userId = uid,
                title = title,
                category = category,
                description = description,
                date = date,
                issuedBy = issuedBy
            )
            val res = profileRepository.saveAchievement(achievement, imageUri, pdfUri)
            if (res.isSuccess) {
                _uiState.update { it.copy(successMessage = "Achievement added successfully!") }
            } else {
                _uiState.update { it.copy(errorMessage = "Failed to add achievement") }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun updateAchievement(
        achievement: Achievement
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = profileRepository.saveAchievement(achievement, null, null)
            if (res.isSuccess) {
                _uiState.update { it.copy(successMessage = "Achievement updated successfully!") }
            } else {
                _uiState.update { it.copy(errorMessage = "Failed to update achievement") }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun deleteAchievement(achievementId: String) {
        val uid = authRepository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            profileRepository.deleteAchievement(uid, achievementId)
        }
    }

    fun submitRoleRequest(requestedRole: String, organization: String, reason: String, docUri: Uri?) {
        val uid = authRepository.getCurrentUser()?.uid ?: return
        val userName = _uiState.value.user?.name ?: "Student"
        
        val existingPendingOrApproved = _uiState.value.roleRequests.find { 
            (it.requestedRole.equals(requestedRole, ignoreCase = true) || 
            (requestedRole.equals("CR", ignoreCase = true) && (it.requestedRole.equals("Class Representative", ignoreCase = true) || it.requestedRole.equals("CR", ignoreCase = true)))) &&
            (it.status == com.example.nexora.features.dashboard.domain.model.RoleRequestStatus.PENDING || it.status == com.example.nexora.features.dashboard.domain.model.RoleRequestStatus.APPROVED)
        }
        val userRoles = _uiState.value.user?.roles ?: emptyList()
        val alreadyPossessed = userRoles.any { r -> 
            r.equals(requestedRole, ignoreCase = true) || (requestedRole.equals("CR", ignoreCase = true) && (r.equals("cr", ignoreCase = true) || r.equals("class_representative", ignoreCase = true)))
        }

        if (alreadyPossessed || existingPendingOrApproved != null) {
            _uiState.update { it.copy(errorMessage = "A pending or approved request for this role already exists.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val req = RoleRequest(
                userId = uid,
                userName = userName,
                requestedRole = requestedRole,
                organization = organization,
                reason = reason
            )
            val res = profileRepository.submitRoleRequest(req, docUri)
            if (res.isSuccess) {
                _uiState.update { it.copy(successMessage = "Role request submitted successfully!") }
            } else {
                _uiState.update { it.copy(errorMessage = res.exceptionOrNull()?.message ?: "Failed to submit role request") }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun updatePrivacySettings(settings: PrivacySettings) {
        viewModelScope.launch {
            profileRepository.updatePrivacySettings(settings)
        }
    }

    fun updateNotificationPreferences(prefs: NotificationPreferences) {
        viewModelScope.launch {
            profileRepository.updateNotificationPreferences(prefs)
        }
    }

    fun updateLinkedAccounts(accounts: LinkedAccounts) {
        viewModelScope.launch {
            val res = profileRepository.updateLinkedAccounts(accounts)
            if (res.isSuccess) {
                _uiState.update { it.copy(successMessage = "Linked accounts updated!") }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun logout() {
        authRepository.logout()
    }

    fun exportData(context: android.content.Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val state = _uiState.value
                val jsonString = """
                    {
                        "Export Details": {
                            "Generated On": "${java.util.Date()}",
                            "Platform": "Nexora Android App"
                        },
                        "Personal Information": {
                            "Name": "${state.user?.name ?: "N/A"}",
                            "Email": "${state.user?.email ?: "N/A"}",
                            "Branch": "${state.user?.branch ?: "N/A"}",
                            "Semester": "${state.user?.semester ?: "N/A"}",
                            "Bio": "${state.user?.bio ?: "N/A"}"
                        },
                        "Academic Status": {
                            "Subject-wise Attendance": {
                                ${state.attendanceRecords.joinToString(",\n                                ") { "\"${it.subjectName}\": \"${it.classesAttended}/${it.totalClasses} (${if(it.totalClasses > 0) (it.classesAttended.toFloat()/it.totalClasses)*100 else 0}%)\"" }}
                            },
                            "Personal Tracker": {
                                ${state.personalActivities.joinToString(",\n                                ") { activity ->
                                    val recordsForActivity = state.personalRecords.filter { it.activityId == activity.id }
                                    val total = recordsForActivity.size
                                    val attended = recordsForActivity.count { it.isPresent }
                                    "\"${activity.activityName}\": \"$attended/$total (${if (total > 0) (attended.toFloat() / total) * 100 else 0}%)\""
                                }}
                            }
                        },
                        "Community Engagement": {
                            "Discussions Posted": "${state.communityStats["posts"] ?: 0}",
                            "Replies Given": "${state.communityStats["replies"] ?: 0}",
                            "Items in Marketplace": "${state.communityStats["marketplace"] ?: 0}",
                            "Teams Created": "${state.communityStats["teamFinder"] ?: 0}",
                            "Lost & Found Reports": "${state.communityStats["lostFound"] ?: 0}"
                        },
                        "Privacy Settings": {
                            "Show Email": ${state.privacySettings.showEmail},
                            "Show Phone Number": ${state.privacySettings.showPhoneNumber},
                            "Show Skills": ${state.privacySettings.showSkills},
                            "Show Achievements": ${state.privacySettings.showAchievements},
                            "Show Community Profile": ${state.privacySettings.showCommunityProfile}
                        },
                        "Registered Events": [
                            ${state.registeredEvents.joinToString(",\n                            ") { "\"${it.title} (Date: ${it.startDate})\"" }}
                        ]
                    }
                """.trimIndent()
                
                val fileName = "nexora_data_export_${System.currentTimeMillis()}.json"
                val file = java.io.File(context.cacheDir, fileName)
                file.writeText(jsonString)
                
                val uri = androidx.core.content.FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                
                val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(android.content.Intent.EXTRA_STREAM, uri)
                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                
                context.startActivity(android.content.Intent.createChooser(intent, "Export Data"))
                _uiState.update { it.copy(successMessage = "Data exported successfully!") }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Failed to export data: ${e.message}") }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                // Ideally this calls authRepository.deleteAccount() which also cleans up Firestore
                // For now, we'll just log them out as a placeholder if deleteAccount is not implemented in AuthRepository.
                authRepository.logout()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Failed to delete account: ${e.message}") }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
