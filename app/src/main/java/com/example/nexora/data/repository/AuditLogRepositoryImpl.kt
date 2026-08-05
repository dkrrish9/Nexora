package com.example.nexora.data.repository

import com.example.nexora.data.model.AuditLog
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuditLogRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : AuditLogRepository {

    private val collection = firestore.collection("auditLogs")

    override suspend fun logAction(
        userId: String,
        userName: String,
        role: String,
        action: String,
        module: String,
        oldValue: String,
        newValue: String
    ) {
        val id = UUID.randomUUID().toString()
        val log = AuditLog(
            id = id,
            userId = userId,
            userName = userName,
            role = role,
            timestamp = System.currentTimeMillis(),
            action = action,
            module = module,
            oldValue = oldValue,
            newValue = newValue
        )
        val data = mapOf(
            "id" to log.id,
            "userId" to log.userId,
            "userName" to log.userName,
            "role" to log.role,
            "timestamp" to log.timestamp,
            "action" to log.action,
            "module" to log.module,
            "oldValue" to log.oldValue,
            "newValue" to log.newValue,
            "ipAddress" to log.ipAddress
        )
        try {
            collection.document(id).set(data).await()
        } catch (e: Exception) {
            android.util.Log.e("AuditLogRepo", "Error writing audit log", e)
        }
    }

    override suspend fun getAuditLogs(limit: Int): List<AuditLog> {
        return try {
            val snap = collection.orderBy("timestamp", Query.Direction.DESCENDING).limit(limit.toLong()).get().await()
            snap.documents.mapNotNull { doc ->
                AuditLog(
                    id = doc.getString("id") ?: doc.id,
                    userId = doc.getString("userId") ?: "",
                    userName = doc.getString("userName") ?: "",
                    role = doc.getString("role") ?: "",
                    timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                    action = doc.getString("action") ?: "",
                    module = doc.getString("module") ?: "",
                    oldValue = doc.getString("oldValue") ?: "",
                    newValue = doc.getString("newValue") ?: "",
                    ipAddress = doc.getString("ipAddress") ?: "127.0.0.1"
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override fun observeAuditLogs(): Flow<List<AuditLog>> = callbackFlow {
        val listener = collection.orderBy("timestamp", Query.Direction.DESCENDING).limit(100)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val logs = snap.documents.mapNotNull { doc ->
                    AuditLog(
                        id = doc.getString("id") ?: doc.id,
                        userId = doc.getString("userId") ?: "",
                        userName = doc.getString("userName") ?: "",
                        role = doc.getString("role") ?: "",
                        timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                        action = doc.getString("action") ?: "",
                        module = doc.getString("module") ?: "",
                        oldValue = doc.getString("oldValue") ?: "",
                        newValue = doc.getString("newValue") ?: "",
                        ipAddress = doc.getString("ipAddress") ?: "127.0.0.1"
                    )
                }
                trySend(logs)
            }
        awaitClose { listener.remove() }
    }
}
