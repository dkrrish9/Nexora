package com.example.nexora.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result =
                firebaseAuth
                    .signInWithEmailAndPassword(email,password)
                    .await()

            val user = result.user ?: return Result.failure(Exception("Login failed: user is null"))
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun loginWithGoogle(idToken: String): Result<FirebaseUser> {
        return try {

            val credential = com.google.firebase.auth.GoogleAuthProvider
                .getCredential(idToken, null)

            val result =
                firebaseAuth
                .signInWithCredential(credential)
                .await()

            val user = result.user ?: return Result.failure(Exception("Google login failed: user is null"))
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(email: String, password: String): Result<FirebaseUser> {
        return try {

            val result =
                firebaseAuth
                .createUserWithEmailAndPassword(email, password)
                .await()

            val user = result.user ?: return Result.failure(Exception("Registration failed: user is null"))
            Result.success(user)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> {
        return try {
            firebaseAuth
                .sendPasswordResetEmail(email)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun logout() {
        firebaseAuth.signOut()
    }

    override fun getCurrentUser(): FirebaseUser? = firebaseAuth.currentUser
}
