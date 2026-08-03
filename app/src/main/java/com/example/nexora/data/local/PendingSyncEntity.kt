package com.example.nexora.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "pending_sync_actions")
data class PendingSyncEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val actionType: String,
    val serializedData: String,
    val createdAt: Long = System.currentTimeMillis()
)
