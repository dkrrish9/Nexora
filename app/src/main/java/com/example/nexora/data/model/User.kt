package com.example.nexora.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val rollNumber: String = "",
    val branch: String = "",
    val year: String = "",
    val section: String = "",
    val hostelStatus: String = "",   // e.g. "Hostel-A" or "Day Scholar"
    val batchId: String = "",        // e.g. "2026-IT-A"
    val joinedClubIds: List<String> = emptyList(),
    val pendingRoleRequests: List<String> = emptyList(),
    val roles: List<String> = listOf("student")
)
