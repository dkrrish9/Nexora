package com.example.nexora.data.repository

import com.example.nexora.data.local.UserDao
import com.example.nexora.data.local.UserEntity
import com.example.nexora.data.model.User
import com.example.nexora.data.remote.FirestoreUserDataSource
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
        // Try Room first (offline-first)
        val local = userDao.getUserById(uid)
        if (local != null) return local.toDomain()
        // Fall back to Firestore
        val remote = firestoreDataSource.getUser(uid)
        if (remote != null) userDao.upsertUser(remote.toEntity())
        return remote
    }

    override suspend fun userProfileExists(uid: String): Boolean {
        // Check local cache first
        if (userDao.getUserById(uid) != null) return true
        // Then Firestore
        return firestoreDataSource.userExists(uid)
    }
}

// --- Extension mappers ---

fun User.toEntity() = UserEntity(
    uid = uid,
    name = name,
    email = email,
    rollNumber = rollNumber,
    branch = branch,
    year = year,
    section = section,
    hostelStatus = hostelStatus,
    batchId = batchId,
    joinedClubIds = joinedClubIds,
    pendingRoleRequests = pendingRoleRequests,
    roles = roles
)

fun UserEntity.toDomain() = User(
    uid = uid,
    name = name,
    email = email,
    rollNumber = rollNumber,
    branch = branch,
    year = year,
    section = section,
    hostelStatus = hostelStatus,
    batchId = batchId,
    joinedClubIds = joinedClubIds,
    pendingRoleRequests = pendingRoleRequests,
    roles = roles
)
