package com.example.nexora.core.seed

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SeedManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firestore: FirebaseFirestore
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("nexora_seed_prefs", Context.MODE_PRIVATE)

    suspend fun seedDatabaseIfNeeded(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val isSeeded = prefs.getBoolean("is_firestore_seeded_v1", false)
            if (isSeeded) return@withContext Result.success(Unit)

            // Seed Placement Drives if empty
            val drivesSnap = firestore.collection("placement_drives").get().await()
            if (drivesSnap.isEmpty) {
                val defaultDrives = listOf(
                    mapOf(
                        "id" to "drive_1",
                        "companyName" to "Google",
                        "role" to "Software Engineer",
                        "ctc" to "45 LPA",
                        "eligibleBranches" to "CSE, IT, ECE",
                        "date" to "2026-08-15",
                        "status" to "ACTIVE"
                    ),
                    mapOf(
                        "id" to "drive_2",
                        "companyName" to "Microsoft",
                        "role" to "SDE-1",
                        "ctc" to "42 LPA",
                        "eligibleBranches" to "CSE, IT",
                        "date" to "2026-08-20",
                        "status" to "UPCOMING"
                    )
                )
                defaultDrives.forEach { drive ->
                    firestore.collection("placement_drives").document(drive["id"] as String).set(drive).await()
                }
            }

            // Seed Library Books if empty
            val booksSnap = firestore.collection("library_books").get().await()
            if (booksSnap.isEmpty) {
                val defaultBooks = listOf(
                    mapOf(
                        "isbn" to "978-0131103627",
                        "title" to "The C Programming Language",
                        "author" to "Brian W. Kernighan",
                        "category" to "Computer Science",
                        "availableCopies" to 3,
                        "totalCopies" to 5
                    ),
                    mapOf(
                        "isbn" to "978-0262033848",
                        "title" to "Introduction to Algorithms (CLRS)",
                        "author" to "Thomas H. Cormen",
                        "category" to "Computer Science",
                        "availableCopies" to 2,
                        "totalCopies" to 8
                    )
                )
                defaultBooks.forEach { book ->
                    firestore.collection("library_books").document(book["isbn"] as String).set(book).await()
                }
            }

            // Seed Class Announcements if empty
            val classAnnSnap = firestore.collection("class_announcements").get().await()
            if (classAnnSnap.isEmpty) {
                val defaultAnn = mapOf(
                    "id" to "ann_1",
                    "title" to "Welcome to Autumn Semester 2026",
                    "content" to "Classes resume according to the published timetable. Check your student dashboard for details.",
                    "isPinned" to true,
                    "date" to "2026-08-05",
                    "author" to "Academic Section"
                )
                firestore.collection("class_announcements").document("ann_1").set(defaultAnn).await()
            }

            prefs.edit().putBoolean("is_firestore_seeded_v1", true).apply()
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("SeedManager", "Seeding failed", e)
            Result.failure(e)
        }
    }
}
