package com.example.nexora.features.document.domain.repository

import com.example.nexora.features.document.domain.model.Document
import com.example.nexora.features.document.domain.model.DocumentType
import kotlinx.coroutines.flow.Flow

interface DocumentRepository {
    suspend fun saveDocument(document: Document)
    suspend fun deleteDocument(documentId: String)
    fun observeDocuments(type: DocumentType, branch: String? = null, semester: Int? = null, subjectId: String? = null): Flow<List<Document>>
}
