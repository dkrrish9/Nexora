package com.example.nexora.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val rollNumber: String = "",
    val branch: String = "",
    val year: String = "",
    val semester: Int = 1,
    val hostelStatus: String = "",   // e.g. "Hostel-A" or "Day Scholar"
    val batchId: String = "",        // keeping this just in case, but won't be used for academics
    val joinedClubIds: List<String> = emptyList(),
    val pendingRoleRequests: List<String> = emptyList(),
    val roles: List<String> = listOf("Student")
)
