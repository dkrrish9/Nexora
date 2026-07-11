package com.example.nexora.features.clubs.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexora.features.clubs.domain.model.Club
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class ClubsListViewModel @Inject constructor(
    private val repository: ClubsRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory

    val clubs = repository.observeClubs()
        .combine(_searchQuery) { clubs, query ->
            if (query.isBlank()) clubs else clubs.filter { it.name.contains(query, ignoreCase = true) }
        }
        .combine(_selectedCategory) { clubs, category ->
            if (category == null) clubs else clubs.filter { it.category == category }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val categories = repository.observeClubs().map { clubs ->
        clubs.map { it.category }.distinct().sorted()
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    
    init {
        viewModelScope.launch {
            repository.checkAndSeedClubsIfNeeded()
            repository.syncClubs()
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelect(category: String?) {
        _selectedCategory.value = category
    }
}
