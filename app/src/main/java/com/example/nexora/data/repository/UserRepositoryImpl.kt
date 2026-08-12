package com.example.nexora.data.repository

import com.example.nexora.core.security.InputValidator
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
    private val userDao: UserDao,
    private val inputValidator: InputValidator
) : UserRepository {

    override suspend fun saveUser(user: User) {
        // Validate basic inputs
        inputValidator.validateNonEmpty(user.name, "Name").getOrThrow()
        inputValidator.validateNonEmpty(user.email, "Email").getOrThrow()
        inputValidator.validateUrl(user.githubUrl, "GitHub URL").getOrThrow()
        inputValidator.validateUrl(user.linkedinUrl, "LinkedIn URL").getOrThrow()

        val sanitizedUser = user.copy(
            name = inputValidator.sanitizeText(user.name),
            bio = inputValidator.sanitizeText(user.bio)
        )

        // 1. Save to Firestore (source of truth for multi-device)
        firestoreDataSource.saveUser(sanitizedUser)
        // 2. Cache locally in Room
        userDao.upsertUser(sanitizedUser.toEntity())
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
        val localUser = userDao.getUserById(uid)
        if (localUser != null && localUser.name.isNotBlank() && localUser.rollNumber.isNotBlank()) {
            return true
        }
        val remoteUser = firestoreDataSource.getUser(uid)
        return remoteUser != null && remoteUser.name.isNotBlank() && remoteUser.rollNumber.isNotBlank()
    }

    override suspend fun getAllUsers(): List<User> {
        return firestoreDataSource.getAllUsers()
    }

    override suspend fun getUsersByRoles(roles: List<String>): List<User> {
        return firestoreDataSource.getUsersByRoles(roles)
    }

    override suspend fun updateUserRolesAndRequests(uid: String, roles: List<String>, pendingRoleRequests: List<String>) {
        firestoreDataSource.updateUserRolesAndRequests(uid, roles, pendingRoleRequests)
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
