package com.example.nexora.data.remote

import com.example.nexora.data.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreUserDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private fun userDoc(uid: String) = firestore.collection("users").document(uid)

    suspend fun saveUser(user: User) {
        val data = mapOf(
            "name" to user.name,
            "email" to user.email,
            "personalEmail" to user.personalEmail,
            "phoneNumber" to user.phoneNumber,
            "rollNumber" to user.rollNumber,
            "branch" to user.branch,
            "year" to user.year,
            "semester" to user.semester,
            "section" to user.section,
            "hostelStatus" to user.hostelStatus,
            "hostelName" to user.hostelName,
            "roomNumber" to user.roomNumber,
            "gender" to user.gender,
            "dob" to user.dob,
            "profilePicUrl" to user.profilePicUrl,
            "bannerPicUrl" to user.bannerPicUrl,
            "batchId" to user.batchId,
            "joinedClubIds" to user.joinedClubIds,
            "pendingRoleRequests" to user.pendingRoleRequests,
            "roles" to user.roles,
            "bio" to user.bio,
            "skills" to user.skills,
            "interests" to user.interests,
            "techStack" to user.techStack,
            "githubUrl" to user.githubUrl,
            "linkedinUrl" to user.linkedinUrl,
            "contributionScore" to user.contributionScore,
            "communityReputation" to user.communityReputation,
            "badges" to user.badges,
            "projects" to user.projects
        )
        userDoc(user.uid).set(data, com.google.firebase.firestore.SetOptions.merge()).await()
    }

    suspend fun getUser(uid: String): User? {
        val snap = userDoc(uid).get().await()
        if (!snap.exists()) return null
        return User(
            uid = uid,
            name = snap.getString("name") ?: "",
            email = snap.getString("email") ?: "",
            personalEmail = snap.getString("personalEmail") ?: "",
            phoneNumber = snap.getString("phoneNumber") ?: "",
            rollNumber = snap.getString("rollNumber") ?: "",
            branch = snap.getString("branch") ?: "",
            year = snap.getString("year") ?: "",
            semester = snap.getLong("semester")?.toInt() ?: 1,
            section = snap.getString("section") ?: "",
            hostelStatus = snap.getString("hostelStatus") ?: "Day Scholar",
            hostelName = snap.getString("hostelName") ?: "",
            roomNumber = snap.getString("roomNumber") ?: "",
            gender = snap.getString("gender") ?: "",
            dob = snap.getString("dob") ?: "",
            profilePicUrl = snap.getString("profilePicUrl") ?: "",
            bannerPicUrl = snap.getString("bannerPicUrl") ?: "",
            batchId = snap.getString("batchId") ?: "",
            joinedClubIds = (snap.get("joinedClubIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
            pendingRoleRequests = (snap.get("pendingRoleRequests") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
            roles = (snap.get("roles") as? List<*>)?.filterIsInstance<String>() ?: listOf("Student"),
            bio = snap.getString("bio") ?: "",
            skills = (snap.get("skills") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
            interests = (snap.get("interests") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
            techStack = (snap.get("techStack") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
            githubUrl = snap.getString("githubUrl") ?: "",
            linkedinUrl = snap.getString("linkedinUrl") ?: "",
            contributionScore = snap.getLong("contributionScore")?.toInt() ?: 0,
            communityReputation = snap.getLong("communityReputation")?.toInt() ?: 0,
            badges = (snap.get("badges") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
            projects = (snap.get("projects") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
        )
    }

    suspend fun userExists(uid: String): Boolean {
        return userDoc(uid).get().await().exists()
    }

    suspend fun getAllUsers(): List<User> {
        val snap = firestore.collection("users").get().await()
        return snap.documents.mapNotNull { doc ->
            val uid = doc.id
            User(
                uid = uid,
                name = doc.getString("name") ?: "",
                email = doc.getString("email") ?: "",
                rollNumber = doc.getString("rollNumber") ?: "",
                branch = doc.getString("branch") ?: "",
                year = doc.getString("year") ?: "",
                semester = doc.getLong("semester")?.toInt() ?: 1,
                hostelStatus = doc.getString("hostelStatus") ?: "",
                batchId = doc.getString("batchId") ?: "",
                bannerPicUrl = doc.getString("bannerPicUrl") ?: "",
                joinedClubIds = (doc.get("joinedClubIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                pendingRoleRequests = (doc.get("pendingRoleRequests") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                roles = (doc.get("roles") as? List<*>)?.filterIsInstance<String>() ?: listOf("Student"),
                bio = doc.getString("bio") ?: "",
                skills = (doc.get("skills") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                interests = (doc.get("interests") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                techStack = (doc.get("techStack") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                githubUrl = doc.getString("githubUrl") ?: "",
                linkedinUrl = doc.getString("linkedinUrl") ?: "",
                contributionScore = doc.getLong("contributionScore")?.toInt() ?: 0,
                communityReputation = doc.getLong("communityReputation")?.toInt() ?: 0,
                badges = (doc.get("badges") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                projects = (doc.get("projects") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            )
        }
    }

    suspend fun getUsersByRoles(roles: List<String>): List<User> {
        val snap = firestore.collection("users").whereArrayContainsAny("roles", roles).get().await()
        return snap.documents.mapNotNull { doc ->
            val uid = doc.id
            User(
                uid = uid,
                name = doc.getString("name") ?: "",
                email = doc.getString("email") ?: "",
                rollNumber = doc.getString("rollNumber") ?: "",
                branch = doc.getString("branch") ?: "",
                year = doc.getString("year") ?: "",
                semester = doc.getLong("semester")?.toInt() ?: 1,
                hostelStatus = doc.getString("hostelStatus") ?: "",
                batchId = doc.getString("batchId") ?: "",
                bannerPicUrl = doc.getString("bannerPicUrl") ?: "",
                joinedClubIds = (doc.get("joinedClubIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                pendingRoleRequests = (doc.get("pendingRoleRequests") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                roles = (doc.get("roles") as? List<*>)?.filterIsInstance<String>() ?: listOf("Student"),
                bio = doc.getString("bio") ?: "",
                skills = (doc.get("skills") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                interests = (doc.get("interests") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                techStack = (doc.get("techStack") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                githubUrl = doc.getString("githubUrl") ?: "",
                linkedinUrl = doc.getString("linkedinUrl") ?: "",
                contributionScore = doc.getLong("contributionScore")?.toInt() ?: 0,
                communityReputation = doc.getLong("communityReputation")?.toInt() ?: 0,
                badges = (doc.get("badges") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                projects = (doc.get("projects") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            )
        }
    }

    suspend fun updateUserRolesAndRequests(uid: String, roles: List<String>, pendingRoleRequests: List<String>) {
        userDoc(uid).update(
            mapOf(
                "roles" to roles,
                "pendingRoleRequests" to pendingRoleRequests
            )
        ).await()
    }
}
