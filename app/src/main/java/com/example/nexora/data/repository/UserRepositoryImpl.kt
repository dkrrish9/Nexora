package com.example.nexora.data.repository

import com.example.nexora.data.local.UserDao
import com.example.nexora.data.local.UserEntity
import com.example.nexora.data.model.User
import com.example.nexora.data.remote.FirestoreUserDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val firestoreDataSource: FirestoreUserDataSource,
    private val userDao: UserDao
) : UserRepository {

    override suspend fun saveUser(user: User) {
        // 1. Save to Firestore (source of truth for multi-device)
        firestoreDataSource.saveUser(user)
        // 2. Cache locally in Room
        userDao.upsertUser(user.toEntity())
    }

    override suspend fun getUser(uid: String): User? {
        return try {
            val remote = firestoreDataSource.getUser(uid)
            if (remote != null) {
                userDao.upsertUser(remote.toEntity())
                remote
            } else {
                userDao.getUserById(uid)?.toDomain()
            }
        } catch (e: Exception) {
            userDao.getUserById(uid)?.toDomain()
        }
    }

    override fun observeUser(uid: String): Flow<User?> {
        return userDao.observeUserById(uid).map { entity -> entity?.toDomain() }
    }

    override suspend fun userProfileExists(uid: String): Boolean {
        // Check local cache first
        if (userDao.getUserById(uid) != null) return true
        // Then Firestore
        return firestoreDataSource.userExists(uid)
    }

    override suspend fun getAllUsers(): List<User> {
        return firestoreDataSource.getAllUsers()
    }

    override suspend fun getUsersByRoles(roles: List<String>): List<User> {
        return firestoreDataSource.getUsersByRoles(roles)
    }

    override suspend fun updateUserRolesAndRequests(uid: String, roles: List<String>, pendingRoleRequests: List<String>) {
        firestoreDataSource.updateUserRolesAndRequests(uid, roles, pendingRoleRequests)
        // Also update local cache if user exists
        val localUser = userDao.getUserById(uid)
        if (localUser != null) {
            val updatedUser = localUser.copy(roles = roles, pendingRoleRequests = pendingRoleRequests)
            userDao.upsertUser(updatedUser)
        }
    }
}

// --- Extension mappers ---

fun User.toEntity() = UserEntity(
    uid = uid,
    name = name,
    email = email,
    personalEmail = personalEmail,
    phoneNumber = phoneNumber,
    rollNumber = rollNumber,
    branch = branch,
    year = year,
    semester = semester,
    section = section,
    hostelStatus = hostelStatus,
    hostelName = hostelName,
    roomNumber = roomNumber,
    gender = gender,
    dob = dob,
    profilePicUrl = profilePicUrl,
    bannerPicUrl = bannerPicUrl,
    batchId = batchId,
    joinedClubIds = joinedClubIds,
    pendingRoleRequests = pendingRoleRequests,
    roles = roles,
    bio = bio,
    skills = skills,
    interests = interests,
    techStack = techStack,
    githubUrl = githubUrl,
    linkedinUrl = linkedinUrl,
    contributionScore = contributionScore,
    communityReputation = communityReputation,
    badges = badges,
    projects = projects
)

fun UserEntity.toDomain() = User(
    uid = uid,
    name = name,
    email = email,
    personalEmail = personalEmail,
    phoneNumber = phoneNumber,
    rollNumber = rollNumber,
    branch = branch,
    year = year,
    semester = semester,
    section = section,
    hostelStatus = hostelStatus,
    hostelName = hostelName,
    roomNumber = roomNumber,
    gender = gender,
    dob = dob,
    profilePicUrl = profilePicUrl,
    bannerPicUrl = bannerPicUrl,
    batchId = batchId,
    joinedClubIds = joinedClubIds,
    pendingRoleRequests = pendingRoleRequests,
    roles = roles,
    bio = bio,
    skills = skills,
    interests = interests,
    techStack = techStack,
    githubUrl = githubUrl,
    linkedinUrl = linkedinUrl,
    contributionScore = contributionScore,
    communityReputation = communityReputation,
    badges = badges,
    projects = projects
)
