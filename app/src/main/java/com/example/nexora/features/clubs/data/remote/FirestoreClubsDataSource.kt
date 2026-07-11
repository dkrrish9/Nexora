package com.example.nexora.features.clubs.data.remote

import com.example.nexora.features.clubs.data.remote.dto.*
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreClubsDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun clubsCollection() = firestore.collection("clubs")
    fun announcementsCollection() = firestore.collection("clubAnnouncements")
    fun galleryCollection() = firestore.collection("clubGallery")
    fun applicationsCollection() = firestore.collection("clubApplications")
    fun membersCollection() = firestore.collection("clubMembers")
}
