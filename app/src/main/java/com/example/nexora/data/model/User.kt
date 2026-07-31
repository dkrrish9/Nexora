package com.example.nexora.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val personalEmail: String = "",
    val phoneNumber: String = "",
    val rollNumber: String = "",
    val branch: String = "",
    val year: String = "",
    val semester: Int = 3,
    val section: String = "",
    val hostelStatus: String = "Day Scholar",   // "Hostel" or "Day Scholar"
    val hostelName: String = "",
    val roomNumber: String = "",
    val gender: String = "",
    val dob: String = "",
    val profilePicUrl: String = "",
    val batchId: String = "",
    val joinedClubIds: List<String> = emptyList(),
    val pendingRoleRequests: List<String> = emptyList(),
    val roles: List<String> = listOf("Student"),
    val bio: String = "",
    val skills: List<String> = emptyList(),
    val interests: List<String> = emptyList(),
    val techStack: List<String> = emptyList(),
    val githubUrl: String = "",
    val linkedinUrl: String = "",
    val contributionScore: Int = 0,
    val communityReputation: Int = 0,
    val badges: List<String> = emptyList(),
    val projects: List<String> = emptyList()
)
