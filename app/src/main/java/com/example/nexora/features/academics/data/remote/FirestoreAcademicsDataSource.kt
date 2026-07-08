package com.example.nexora.features.academics.data.remote

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject

class FirestoreAcademicsDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    // This class handles direct Firestore/Storage writes and deletes.
    // Reading will be handled via SnapshotListeners in the Repository.

    suspend fun addTimetableEntry(batchId: String, entryData: Map<String, Any>): Result<Unit> = runCatching {
        firestore.collection("timetables")
            .document(batchId)
            .collection("entries")
            .document(entryData["id"] as String)
            .set(entryData)
            .await()
    }

    suspend fun deleteTimetableEntry(batchId: String, entryId: String): Result<Unit> = runCatching {
        firestore.collection("timetables")
            .document(batchId)
            .collection("entries")
            .document(entryId)
            .delete()
            .await()
    }

    suspend fun markAttendance(batchId: String, recordData: Map<String, Any>): Result<Unit> = runCatching {
        firestore.collection("attendance")
            .document(batchId)
            .collection("records")
            .document(recordData["id"] as String)
            .set(recordData)
            .await()
    }

    suspend fun uploadAssignmentPdf(batchId: String, fileUri: Uri): Result<String> = runCatching {
        val fileName = UUID.randomUUID().toString() + ".pdf"
        val storageRef = storage.reference.child("assignments/$batchId/$fileName")
        storageRef.putFile(fileUri).await()
        return@runCatching storageRef.downloadUrl.await().toString()
    }

    suspend fun addAssignment(batchId: String, assignmentData: Map<String, Any>): Result<Unit> = runCatching {
        firestore.collection("assignments")
            .document(batchId)
            .collection("records")
            .document(assignmentData["id"] as String)
            .set(assignmentData)
            .await()
    }

    suspend fun deleteAssignment(batchId: String, assignmentId: String, fileUrl: String?): Result<Unit> = runCatching {
        // Delete from Firestore
        firestore.collection("assignments")
            .document(batchId)
            .collection("records")
            .document(assignmentId)
            .delete()
            .await()

        // Delete from Storage if exists
        if (!fileUrl.isNullOrEmpty()) {
            try {
                val storageRef = storage.getReferenceFromUrl(fileUrl)
                storageRef.delete().await()
            } catch (e: Exception) {
                // Ignore storage deletion errors for now (e.g., file not found)
            }
        }
    }
}
