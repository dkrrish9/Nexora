package com.example.nexora.core.sync

import android.content.Context
import android.util.Log
import com.example.nexora.core.widget.updateAllWidgets
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.nexora.data.local.PendingSyncDao
import com.example.nexora.data.local.PendingSyncEntity
import com.example.nexora.features.community.domain.model.*
import com.example.nexora.features.events.domain.model.EventRegistration
import com.example.nexora.features.calendar.domain.model.PersonalTask
import com.example.nexora.features.mess.domain.model.Feedback
import com.example.nexora.data.model.User
import com.example.nexora.features.dashboard.domain.model.Skill
import com.example.nexora.features.dashboard.domain.model.Achievement
import com.example.nexora.features.dashboard.domain.model.PrivacySettings
import com.example.nexora.features.dashboard.domain.model.NotificationPreferences
import com.example.nexora.features.dashboard.domain.model.LinkedAccounts
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.tasks.await

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val pendingSyncDao: PendingSyncDao,
    private val syncStatusManager: SyncStatusManager,
    private val firestore: FirebaseFirestore
) : CoroutineWorker(context, workerParams) {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    override suspend fun doWork(): Result {
        Log.d("SyncWorker", "SyncWorker starting execution...")
        val pendingActions = pendingSyncDao.getPendingActions()
        if (pendingActions.isEmpty()) {
            syncStatusManager.setSyncState(SyncState.SUCCESS)
            return Result.success()
        }

        syncStatusManager.setSyncState(SyncState.SYNCING)
        var hasFailed = false

        for (action in pendingActions) {
            try {
                Log.d("SyncWorker", "Processing action: ${action.actionType} (ID: ${action.id})")
                val success = processAction(action)
                if (success) {
                    pendingSyncDao.deleteAction(action)
                    Log.d("SyncWorker", "Successfully synchronized action ${action.id}")
                } else {
                    hasFailed = true
                }
            } catch (e: Exception) {
                Log.e("SyncWorker", "Failed to sync action ${action.id}", e)
                hasFailed = true
            }
        }

        return if (hasFailed) {
            syncStatusManager.setSyncState(SyncState.FAILED)
            Result.retry()
        } else {
            syncStatusManager.setSyncState(SyncState.SUCCESS)
            updateAllWidgets(context)
            Result.success()
        }
    }

    private suspend fun processAction(action: PendingSyncEntity): Boolean {
        return when (action.actionType) {
            "CREATE_DISCUSSION" -> {
                val discussion = fromJson<Discussion>(action.serializedData) ?: return false
                // Conflict resolution: prefer latest modified
                val docRef = firestore.collection("discussions").document(discussion.id)
                val existing = docRef.get().await()
                if (existing.exists()) {
                    val remoteTime = existing.getLong("timestamp") ?: 0L
                    if (remoteTime > discussion.timestamp) {
                        Log.w("SyncWorker", "Conflict: Remote discussion ${discussion.id} is newer. Keeping remote.")
                        return true // Skip overwriting
                    }
                }
                docRef.set(discussion).await()
                true
            }
            "DELETE_DISCUSSION" -> {
                val id = action.serializedData
                firestore.collection("discussions").document(id).delete().await()
                true
            }
            "TOGGLE_LIKE_DISCUSSION" -> {
                val data = fromJson<Map<String, String>>(action.serializedData) ?: return false
                val discussionId = data["discussionId"] ?: return false
                val userId = data["userId"] ?: return false
                val isLiked = data["isLiked"]?.toBoolean() ?: return false
                
                val docRef = firestore.collection("discussions").document(discussionId)
                if (isLiked) {
                    docRef.update("likes", FieldValue.arrayUnion(userId)).await()
                } else {
                    docRef.update("likes", FieldValue.arrayRemove(userId)).await()
                }
                true
            }
            "CREATE_COMMENT" -> {
                val comment = fromJson<Comment>(action.serializedData) ?: return false
                firestore.collection("comments").document(comment.id).set(comment).await()
                true
            }
            "DELETE_COMMENT" -> {
                val commentId = action.serializedData
                firestore.collection("comments").document(commentId).delete().await()
                true
            }
            "TOGGLE_LIKE_COMMENT" -> {
                val data = fromJson<Map<String, String>>(action.serializedData) ?: return false
                val commentId = data["commentId"] ?: return false
                val userId = data["userId"] ?: return false
                val isLiked = data["isLiked"]?.toBoolean() ?: return false

                val docRef = firestore.collection("comments").document(commentId)
                if (isLiked) {
                    docRef.update("likes", FieldValue.arrayUnion(userId)).await()
                } else {
                    docRef.update("likes", FieldValue.arrayRemove(userId)).await()
                }
                true
            }
            "CREATE_LOST_FOUND_ITEM" -> {
                val item = fromJson<LostFoundItem>(action.serializedData) ?: return false
                firestore.collection("lost_found").document(item.id).set(item).await()
                true
            }
            "DELETE_LOST_FOUND_ITEM" -> {
                val id = action.serializedData
                firestore.collection("lost_found").document(id).delete().await()
                true
            }
            "CREATE_TEAM" -> {
                val team = fromJson<Team>(action.serializedData) ?: return false
                firestore.collection("team_finder").document(team.id).set(team).await()
                true
            }
            "DELETE_TEAM" -> {
                val id = action.serializedData
                firestore.collection("team_finder").document(id).delete().await()
                true
            }
            "CREATE_MARKETPLACE_LISTING" -> {
                val listing = fromJson<MarketplaceListing>(action.serializedData) ?: return false
                firestore.collection("marketplace").document(listing.id).set(listing).await()
                true
            }
            "DELETE_MARKETPLACE_LISTING" -> {
                val id = action.serializedData
                firestore.collection("marketplace").document(id).delete().await()
                true
            }
            "REGISTER_EVENT" -> {
                val registration = fromJson<EventRegistration>(action.serializedData) ?: return false
                firestore.runTransaction { transaction ->
                    val eventRef = firestore.collection("events").document(registration.eventId)
                    val snapshot = transaction.get(eventRef)
                    val count = snapshot.getLong("registeredCount") ?: 0L
                    transaction.update(eventRef, "registeredCount", count + 1)
                    
                    val regRef = firestore.collection("eventRegistrations").document(registration.eventId)
                        .collection("students").document(registration.studentId)
                    transaction.set(regRef, registration)
                }.await()
                true
            }
            "CANCEL_REGISTRATION" -> {
                val data = fromJson<Map<String, String>>(action.serializedData) ?: return false
                val eventId = data["eventId"] ?: return false
                val studentId = data["studentId"] ?: return false
                firestore.runTransaction { transaction ->
                    val eventRef = firestore.collection("events").document(eventId)
                    val eventSnapshot = transaction.get(eventRef)
                    
                    val regRef = firestore.collection("eventRegistrations")
                        .document(eventId)
                        .collection("students")
                        .document(studentId)
                    
                    if (eventSnapshot.exists()) {
                        val registeredCount = eventSnapshot.getLong("registeredCount") ?: 0L
                        if (registeredCount > 0) {
                            transaction.update(eventRef, "registeredCount", registeredCount - 1)
                        }
                    }
                    transaction.delete(regRef)
                }.await()
                true
            }
            "CREATE_CALENDAR_TASK" -> {
                val task = fromJson<PersonalTask>(action.serializedData) ?: return false
                firestore.collection("personal_tasks").document(task.id).set(task).await()
                true
            }
            "DELETE_CALENDAR_TASK" -> {
                val id = action.serializedData
                firestore.collection("personal_tasks").document(id).delete().await()
                true
            }
            "SUBMIT_FEEDBACK" -> {
                val feedback = fromJson<Feedback>(action.serializedData) ?: return false
                val data = mapOf(
                    "feedbackId" to feedback.feedbackId,
                    "studentId" to feedback.studentId,
                    "studentName" to feedback.studentName,
                    "rollNumber" to feedback.rollNumber,
                    "branch" to feedback.branch,
                    "year" to feedback.year,
                    "section" to feedback.section,
                    "hostelStatus" to feedback.hostelStatus,
                    "mealName" to feedback.mealName,
                    "rating" to feedback.rating,
                    "comment" to feedback.comment,
                    "createdAt" to feedback.createdAt
                )
                firestore.collection("mess/feedback/items").document(feedback.feedbackId).set(data).await()
                true
            }
            "UPDATE_PRIVACY_SETTINGS" -> {
                val settings = fromJson<PrivacySettings>(action.serializedData) ?: return false
                val data = mapOf(
                    "isPublicProfile" to settings.isPublicProfile,
                    "showSkills" to settings.showSkills,
                    "showAchievements" to settings.showAchievements,
                    "showPhoneNumber" to settings.showPhoneNumber,
                    "showEmail" to settings.showEmail,
                    "showCommunityProfile" to settings.showCommunityProfile,
                    "showLinkedAccounts" to settings.showLinkedAccounts
                )
                firestore.collection("users").document(settings.userId).collection("settings").document("privacy").set(data, com.google.firebase.firestore.SetOptions.merge()).await()
                // Also update main user document so directory listing knows the public status
                firestore.collection("users").document(settings.userId).update("isPublicProfile", settings.isPublicProfile).await()
                true
            }
            "UPDATE_NOTIFICATION_PREFERENCES" -> {
                val prefs = fromJson<NotificationPreferences>(action.serializedData) ?: return false
                val data = mapOf(
                    "assignments" to prefs.assignments,
                    "exams" to prefs.exams,
                    "events" to prefs.events,
                    "clubs" to prefs.clubs,
                    "community" to prefs.community,
                    "marketplace" to prefs.marketplace,
                    "lostAndFound" to prefs.lostAndFound,
                    "placement" to prefs.placement,
                    "generalAnnouncements" to prefs.generalAnnouncements
                )
                firestore.collection("users").document(prefs.userId).collection("settings").document("notifications").set(data, com.google.firebase.firestore.SetOptions.merge()).await()
                true
            }
            "EDIT_PROFILE" -> {
                val user = fromJson<User>(action.serializedData) ?: return false
                firestore.collection("users").document(user.uid).set(user).await()
                true
            }
            else -> {
                Log.e("SyncWorker", "Unknown action type: ${action.actionType}")
                true // Discard unknown action types so they don't block the queue
            }
        }
    }

    private inline fun <reified T> fromJson(json: String): T? {
        return try {
            moshi.adapter(T::class.java).fromJson(json)
        } catch (e: Exception) {
            Log.e("SyncWorker", "Error deserializing action payload", e)
            null
        }
    }
}
