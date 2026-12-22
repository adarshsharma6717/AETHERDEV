package com.sandvik.mysandvik.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
import com.sandvik.mysandvik.domain.search.SearchResults
import com.sandvik.mysandvik.domain.search.SearchUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** S1 search with no results yet, S2 results or the empty state. */
data class SearchState(
    val query: String = "",
    val results: SearchResults = SearchResults(),
    val isSearching: Boolean = false,
    val language: Language = Language.English,
) {
    private val hasQuery: Boolean get() = query.isNotBlank()
    val showsResults: Boolean get() = hasQuery && !isSearching && !results.isEmpty
    val showsEmptyState: Boolean get() = hasQuery && !isSearching && results.isEmpty
}

/** Where opening a search result leads. */
sealed interface SearchTarget {
    data class Product(val id: String) : SearchTarget
    data class Machine(val id: String) : SearchTarget
    data class Manual(val machineId: String, val id: String) : SearchTarget
    data class Part(val machineId: String, val id: String) : SearchTarget
}

sealed interface SearchEvent {
    data class QueryChanged(val value: String) : SearchEvent
    data object Clear : SearchEvent
}

class SearchViewModel(
    private val search: SearchUseCase,
    observeLanguage: ObserveLanguageUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(SearchState(language = observeLanguage().value))
    val state: StateFlow<SearchState> = _state.asStateFlow()
    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            observeLanguage().collect { language -> _state.update { it.copy(language = language) } }
        }
    }

    fun onEvent(event: SearchEvent) {
        when (event) {
            is SearchEvent.QueryChanged -> query(event.value)
            SearchEvent.Clear -> query("")
        }
    }

    private fun query(value: String) {
        searchJob?.cancel()
        if (value.isBlank()) {
            _state.update { it.copy(query = value, results = SearchResults(), isSearching = false) }
            return
        }
        _state.update { it.copy(query = value, isSearching = true) }
        searchJob = viewModelScope.launch {
            val results = search(value)
            _state.update { it.copy(results = results, isSearching = false) }
        }
    }
}
