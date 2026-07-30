package com.example.nexora.features.search.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.nexora.features.search.domain.model.SearchHistory

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey
    val query: String,
    val timestamp: Long
) {
    fun toDomain(): SearchHistory {
        return SearchHistory(
            query = query,
            timestamp = timestamp
        )
    }
}
