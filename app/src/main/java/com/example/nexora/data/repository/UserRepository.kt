package com.example.nexora.data.repository

import com.example.nexora.data.model.User

interface UserRepository {
    suspend fun saveUser(user: User)
    suspend fun getUser(uid: String): User?
    suspend fun userProfileExists(uid: String): Boolean
}
