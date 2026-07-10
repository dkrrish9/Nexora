package com.example.nexora.features.document.data.repository

import com.example.nexora.features.document.data.local.DocumentDao
import com.example.nexora.features.document.data.local.DocumentEntity
import com.example.nexora.features.document.domain.model.Document
import com.example.nexora.features.document.domain.model.DocumentType
import com.example.nexora.features.document.domain.model.DocumentVisibility
import com.example.nexora.features.document.domain.repository.DocumentRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DocumentRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val documentDao: DocumentDao
) : DocumentRepository {

    private val documentsCollection = firestore.collection("documents")

    override suspend fun saveDocument(document: Document) {
        val data = hashMapOf(
            "id" to document.id,
            "title" to document.title,
            "documentType" to document.documentType.name,
            "visibility" to document.visibility.name,
            "externalUrl" to document.externalUrl,
            "branch" to document.branch,
            "semester" to document.semester,
            "subjectId" to document.subjectId,
            "uploadedByUid" to document.uploadedByUid,
            "uploadedByName" to document.uploadedByName,
            "uploadedAt" to document.uploadedAt,
            "updatedAt" to document.updatedAt
        )
        
        // Save to Firestore
        documentsCollection.document(document.id).set(data).await()
        
        // Save to local Room cache
        documentDao.insertDocuments(listOf(document.toEntity()))
    }

    override suspend fun deleteDocument(documentId: String) {
        documentsCollection.document(documentId).delete().await()
        documentDao.deleteDocument(documentId)
    }

    override fun observeDocuments(
        type: DocumentType,
        branch: String?,
        semester: Int?,
        subjectId: String?
    ): Flow<List<Document>> {
        // Sync from Firestore in the background
        syncDocuments(type, branch, semester, subjectId)
        
        // Return local flow
        val flow = if (branch != null && semester != null) {
            documentDao.getDocumentsByBranchAndSemester(type.name, branch, semester)
        } else if (subjectId != null) {
            documentDao.getDocumentsBySubject(type.name, subjectId)
        } else {
            documentDao.getDocumentsByType(type.name)
        }
        
        return flow.map { list -> list.map { it.toDomain() } }
    }

    private fun syncDocuments(type: DocumentType, branch: String?, semester: Int?, subjectId: String?) {
        var query = documentsCollection.whereEqualTo("documentType", type.name)
        if (branch != null && semester != null) {
            query = query.where(
                com.google.firebase.firestore.Filter.or(
                    com.google.firebase.firestore.Filter.equalTo("visibility", DocumentVisibility.PUBLIC.name),
                    com.google.firebase.firestore.Filter.and(
                        com.google.firebase.firestore.Filter.equalTo("branch", branch),
                        com.google.firebase.firestore.Filter.equalTo("semester", semester)
                    )
                )
            )
        } else if (subjectId != null) {
            query = query.whereEqualTo("subjectId", subjectId)
        }

        query.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            
            val documents = snapshot.documents.mapNotNull { doc ->
                try {
                    DocumentEntity(
                        id = doc.getString("id") ?: "",
                        title = doc.getString("title") ?: "",
                        documentType = doc.getString("documentType") ?: DocumentType.RESOURCE.name,
                        visibility = doc.getString("visibility") ?: DocumentVisibility.PUBLIC.name,
                        externalUrl = doc.getString("externalUrl") ?: "",
                        branch = doc.getString("branch") ?: "",
                        semester = doc.getLong("semester")?.toInt() ?: 0,
                        subjectId = doc.getString("subjectId") ?: "",
                        uploadedByUid = doc.getString("uploadedByUid") ?: "",
                        uploadedByName = doc.getString("uploadedByName") ?: "",
                        uploadedAt = doc.getLong("uploadedAt") ?: 0L,
                        updatedAt = doc.getLong("updatedAt") ?: 0L
                    )
                } catch (e: Exception) {
                    null
                }
            }
            
            // Insert into Room
            if (documents.isNotEmpty()) {
                CoroutineScope(Dispatchers.IO).launch {
                    documentDao.insertDocuments(documents)
                }
            }
        }
    }
}

// Extension Functions
fun Document.toEntity() = DocumentEntity(
    id = id,
    title = title,
    documentType = documentType.name,
    visibility = visibility.name,
    externalUrl = externalUrl,
    branch = branch,
    semester = semester,
    subjectId = subjectId,
    uploadedByUid = uploadedByUid,
    uploadedByName = uploadedByName,
    uploadedAt = uploadedAt,
    updatedAt = updatedAt
)

fun DocumentEntity.toDomain() = Document(
    id = id,
    title = title,
    documentType = DocumentType.valueOf(documentType),
    visibility = DocumentVisibility.valueOf(visibility),
    externalUrl = externalUrl,
    branch = branch,
    semester = semester,
    subjectId = subjectId,
    uploadedByUid = uploadedByUid,
    uploadedByName = uploadedByName,
    uploadedAt = uploadedAt,
    updatedAt = updatedAt
)
