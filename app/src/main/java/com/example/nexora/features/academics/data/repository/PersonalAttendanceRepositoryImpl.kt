package com.example.nexora.features.academics.data.repository

import com.example.nexora.features.academics.data.local.PersonalAttendanceDao
import com.example.nexora.features.academics.data.local.entities.PersonalActivityEntity
import com.example.nexora.features.academics.data.local.entities.PersonalAttendanceRecordEntity
import com.example.nexora.features.academics.domain.model.PersonalActivity
import com.example.nexora.features.academics.domain.model.PersonalAttendanceRecord
import com.example.nexora.features.academics.domain.repository.PersonalAttendanceRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PersonalAttendanceRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val dao: PersonalAttendanceDao
) : PersonalAttendanceRepository {

    private fun activitiesCollection(uid: String) =
        firestore.collection("personal_attendance").document(uid).collection("activity")

    private fun recordsCollection(uid: String, activityId: String) =
        activitiesCollection(uid).document(activityId).collection("records")

    override suspend fun addActivity(uid: String, activity: PersonalActivity) {
        val data = hashMapOf(
            "id" to activity.id,
            "activityName" to activity.activityName,
            "createdAt" to activity.createdAt
        )
        activitiesCollection(uid).document(activity.id).set(data).await()
        dao.insertActivities(listOf(activity.toEntity(uid)))
    }

    override suspend fun deleteActivity(uid: String, activityId: String) {
        activitiesCollection(uid).document(activityId).delete().await()
        dao.deleteActivity(uid, activityId)
    }

    override fun observeActivities(uid: String): Flow<List<PersonalActivity>> {
        syncActivities(uid)
        return dao.observeActivities(uid).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun addAttendanceRecord(uid: String, record: PersonalAttendanceRecord) {
        val data = hashMapOf(
            "id" to record.id,
            "activityId" to record.activityId,
            "date" to record.date,
            "isPresent" to record.isPresent,
            "remarks" to record.remarks
        )
        recordsCollection(uid, record.activityId).document(record.id).set(data).await()
        dao.insertRecords(listOf(record.toEntity(uid)))
    }

    override suspend fun deleteAttendanceRecord(uid: String, activityId: String, recordId: String) {
        recordsCollection(uid, activityId).document(recordId).delete().await()
        dao.deleteRecord(uid, activityId, recordId)
    }

    override fun observeAttendanceRecords(uid: String, activityId: String): Flow<List<PersonalAttendanceRecord>> {
        syncRecords(uid, activityId)
        return dao.observeRecords(uid, activityId).map { list -> list.map { it.toDomain() } }
    }

    override fun observeAllAttendanceRecords(uid: String): Flow<List<PersonalAttendanceRecord>> {
        // Sync is handled per activity, so we just return the local Flow.
        // Dashboard uses this and it relies on the user having previously synced or viewed these in the attendance screen.
        return dao.observeAllRecords(uid).map { list -> list.map { it.toDomain() } }
    }

    private fun syncActivities(uid: String) {
        activitiesCollection(uid).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            val entities = snapshot.documents.mapNotNull { doc ->
                try {
                    PersonalActivityEntity(
                        id = doc.getString("id") ?: "",
                        uid = uid,
                        activityName = doc.getString("activityName") ?: "",
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                } catch (e: Exception) { null }
            }
            if (entities.isNotEmpty()) {
                kotlinx.coroutines.GlobalScope.launch {
                    dao.insertActivities(entities)
                }
            }
        }
    }

    private fun syncRecords(uid: String, activityId: String) {
        recordsCollection(uid, activityId).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            val entities = snapshot.documents.mapNotNull { doc ->
                try {
                    PersonalAttendanceRecordEntity(
                        id = doc.getString("id") ?: "",
                        uid = uid,
                        activityId = doc.getString("activityId") ?: "",
                        date = doc.getLong("date") ?: 0L,
                        isPresent = doc.getBoolean("isPresent") ?: false,
                        remarks = doc.getString("remarks") ?: ""
                    )
                } catch (e: Exception) { null }
            }
            if (entities.isNotEmpty()) {
                kotlinx.coroutines.GlobalScope.launch {
                    dao.insertRecords(entities)
                }
            }
        }
    }
}

// Extension Functions
fun PersonalActivity.toEntity(uid: String) = PersonalActivityEntity(id, uid, activityName, createdAt)
fun PersonalActivityEntity.toDomain() = PersonalActivity(id, activityName, createdAt)

fun PersonalAttendanceRecord.toEntity(uid: String) = PersonalAttendanceRecordEntity(id, uid, activityId, date, isPresent, remarks)
fun PersonalAttendanceRecordEntity.toDomain() = PersonalAttendanceRecord(id, activityId, date, isPresent, remarks)
