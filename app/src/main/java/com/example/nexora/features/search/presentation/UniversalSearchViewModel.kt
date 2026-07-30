package com.example.nexora.features.search.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.search.domain.model.SearchCategory
import com.example.nexora.features.search.domain.model.SearchHistory
import com.example.nexora.features.search.domain.model.SearchResult
import com.example.nexora.features.search.domain.repository.UniversalSearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class UniversalSearchViewModel @Inject constructor(
    private val searchRepository: UniversalSearchRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(SearchCategory.ALL)
    val selectedCategory = _selectedCategory.asStateFlow()

    val recentSearches: StateFlow<List<SearchHistory>> = searchRepository.observeRecentSearches()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val searchResults: StateFlow<Map<SearchCategory, List<SearchResult>>> = _searchQuery
        .debounce(300L) // Wait 300ms before processing query
        .combine(_selectedCategory) { query, category ->
            Pair(query, category)
        }
        .flatMapLatest { (query, category) ->
            if (query.trim().isEmpty()) {
                flowOf(emptyMap())
            } else {
                searchRepository.search(query, category)
                    .map { results ->
                        // Group by category to display in sections
                        results.groupBy { it.category }
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    fun onQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelect(category: SearchCategory) {
        _selectedCategory.value = category
    }

    fun onSearchSubmit(query: String) {
        if (query.isNotBlank()) {
            viewModelScope.launch {
                searchRepository.addRecentSearch(query)
            }
        }
    }

    fun deleteRecentSearch(query: String) {
        viewModelScope.launch {
            searchRepository.deleteRecentSearch(query)
        }
    }

    fun clearAllRecentSearches() {
        viewModelScope.launch {
            searchRepository.clearRecentSearches()
        }
    }
}
