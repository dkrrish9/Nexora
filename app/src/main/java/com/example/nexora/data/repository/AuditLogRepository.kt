package com.example.nexora.data.repository

import com.example.nexora.data.model.AuditLog
import kotlinx.coroutines.flow.Flow

interface AuditLogRepository {
    suspend fun logAction(
        userId: String,
        userName: String,
        role: String,
        action: String,
        module: String,
        oldValue: String = "",
        newValue: String = ""
    )
    
    suspend fun getAuditLogs(limit: Int = 100): List<AuditLog>
    fun observeAuditLogs(): Flow<List<AuditLog>>
}
