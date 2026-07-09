package com.example.nexora.features.document.domain.model

enum class DocumentType {
    TIMETABLE,
    SYLLABUS,
    EXAM_SCHEDULE,
    ASSIGNMENT,
    RESOURCE,
    NOTES
}

enum class DocumentVisibility {
    PUBLIC,
    BRANCH_ONLY,
    SEMESTER_ONLY,
    SUBJECT_ONLY
}

data class Document(
    val id: String = "",
    val title: String = "",
    val documentType: DocumentType = DocumentType.RESOURCE,
    val visibility: DocumentVisibility = DocumentVisibility.PUBLIC,
    val externalUrl: String = "",
    
    // Metadata tags
    val branch: String = "",
    val semester: Int = 0,
    val subjectId: String = "",
    
    // Audit
    val uploadedByUid: String = "",
    val uploadedByName: String = "",
    val uploadedAt: Long = 0L,
    val updatedAt: Long = 0L
)
