package com.example.nexora.features.document.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.nexora.features.document.domain.model.DocumentType
import com.example.nexora.features.document.domain.model.DocumentVisibility

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val documentType: String, // String representation of DocumentType
    val visibility: String,   // String representation of DocumentVisibility
    val externalUrl: String,
    
    val branch: String,
    val semester: Int,
    val subjectId: String,
    
    val uploadedByUid: String,
    val uploadedByName: String,
    val uploadedAt: Long,
    val updatedAt: Long
)
