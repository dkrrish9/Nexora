package com.example.nexora.features.document.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocuments(documents: List<DocumentEntity>)

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun deleteDocument(id: String)

    @Query("SELECT * FROM documents WHERE documentType = :type")
    fun getDocumentsByType(type: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE documentType = :type AND (visibility = 'PUBLIC' OR (branch = :branch AND semester = :semester))")
    fun getDocumentsByBranchAndSemester(type: String, branch: String, semester: Int): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE documentType = :type AND subjectId = :subjectId")
    fun getDocumentsBySubject(type: String, subjectId: String): Flow<List<DocumentEntity>>
}
