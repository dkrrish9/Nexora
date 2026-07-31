package com.example.nexora.data.repository

import com.example.nexora.data.model.User

interface UserRepository {
    suspend fun saveUser(user: User)
    suspend fun getUser(uid: String): User?
    fun observeUser(uid: String): kotlinx.coroutines.flow.Flow<User?>
    suspend fun userProfileExists(uid: String): Boolean
    suspend fun getAllUsers(): List<User>
    suspend fun getUsersByRoles(roles: List<String>): List<User>
    suspend fun updateUserRolesAndRequests(uid: String, roles: List<String>, pendingRoleRequests: List<String>)
}
