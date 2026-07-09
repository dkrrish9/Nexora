package com.example.nexora.features.resources.data.remote

import com.example.nexora.features.resources.data.mapper.toFirestoreMap
import com.example.nexora.features.resources.data.mapper.toResource
import com.example.nexora.features.resources.domain.model.Resource
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreResourceDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val collection = firestore.collection("resources")

    suspend fun saveResource(resource: Resource) {
        collection.document(resource.resourceId).set(resource.toFirestoreMap()).await()
    }

    suspend fun deleteResource(resourceId: String) {
        collection.document(resourceId).delete().await()
    }

    suspend fun getResourceById(resourceId: String): Resource? {
        val snapshot = collection.document(resourceId).get().await()
        return if (snapshot.exists()) snapshot.toResource() else null
    }

    fun observeResourcesByClass(branch: String, semester: Int): Flow<List<Resource>> = callbackFlow {
        val listener = collection
            .whereEqualTo("branch", branch)
            .whereEqualTo("semester", semester)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val resources = snapshot?.documents?.mapNotNull { it.toResource() } ?: emptyList()
                trySend(resources)
            }
            
        awaitClose { listener.remove() }
    }
}
