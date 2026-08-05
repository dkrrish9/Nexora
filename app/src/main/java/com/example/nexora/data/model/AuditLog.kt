package com.example.nexora.data.model

data class AuditLog(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val role: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val action: String = "",
    val module: String = "",
    val oldValue: String = "",
    val newValue: String = "",
    val ipAddress: String = "127.0.0.1"
)
