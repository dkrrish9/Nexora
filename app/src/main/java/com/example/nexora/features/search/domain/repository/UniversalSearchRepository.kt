package com.example.nexora.features.search.domain.repository

import com.example.nexora.features.search.domain.model.SearchCategory
import com.example.nexora.features.search.domain.model.SearchHistory
import com.example.nexora.features.search.domain.model.SearchResult
import kotlinx.coroutines.flow.Flow

interface UniversalSearchRepository {
    /**
     * Instantly queries local cached flows and merges them based on the category.
     * Also manages fetching missing modules in the background if they haven't been indexed.
     */
    fun search(query: String, category: SearchCategory? = null): Flow<List<SearchResult>>

    fun observeRecentSearches(): Flow<List<SearchHistory>>
    suspend fun addRecentSearch(query: String)
    suspend fun clearRecentSearches()
    suspend fun deleteRecentSearch(query: String)
}
