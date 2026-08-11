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

    suspend fun addTimetableEntry(entryData: Map<String, Any>): Result<Unit> = runCatching {
        firestore.collection("timetables")
            .document(entryData["id"] as String)
            .set(entryData)
            .await()
    }

    suspend fun deleteTimetableEntry(entryId: String): Result<Unit> = runCatching {
        firestore.collection("timetables")
            .document(entryId)
            .delete()
            .await()
    }

    suspend fun markAttendance(recordData: Map<String, Any>): Result<Unit> = runCatching {
        firestore.collection("attendance")
            .document(recordData["id"] as String)
            .set(recordData)
            .await()
    }

    suspend fun uploadAssignmentPdf(branch: String, semester: Int, fileUri: Uri): Result<String> = runCatching {
        val fileName = UUID.randomUUID().toString() + ".pdf"
        val storageRef = storage.reference.child("assignments/${branch}_${semester}/$fileName")
        storageRef.putFile(fileUri).await()
        return@runCatching storageRef.downloadUrl.await().toString()
    }

    suspend fun addAssignment(assignmentData: Map<String, Any>): Result<Unit> = runCatching {
        firestore.collection("assignments")
            .document(assignmentData["id"] as String)
            .set(assignmentData)
            .await()
    }

    suspend fun deleteAssignment(assignmentId: String, fileUrl: String?): Result<Unit> = runCatching {
        // Delete from Firestore
        firestore.collection("assignments")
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

    suspend fun submitBulkAttendance(sessionData: Map<String, Any>, recordsData: List<Map<String, Any>>): Result<Unit> = runCatching {
        val batch = firestore.batch()
        
        // 1. Save the attendance session
        val sessionRef = firestore.collection("attendance_sessions").document(sessionData["id"] as String)
        batch.set(sessionRef, sessionData)
        
        // 2. Update all individual records
        for (recordData in recordsData) {
            val docRef = firestore.collection("attendance").document(recordData["id"] as String)
            batch.set(docRef, recordData)
        }
        batch.commit().await()
    }

    suspend fun addSubject(subjectData: Map<String, Any>): Result<Unit> = runCatching {
        firestore.collection("subjects")
            .document(subjectData["id"] as String)
            .set(subjectData)
            .await()
    }

    suspend fun updateSubject(subjectData: Map<String, Any>): Result<Unit> = runCatching {
        firestore.collection("subjects")
            .document(subjectData["id"] as String)
            .set(subjectData)
            .await()
    }

    suspend fun postClassAnnouncement(announcementData: Map<String, Any>): Result<Unit> = runCatching {
        firestore.collection("class_announcements")
            .document(announcementData["id"] as String)
            .set(announcementData)
            .await()
    }
}
