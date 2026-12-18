package dev.zeaon.githubmobile.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.zeaon.githubmobile.core.error.UiText
import dev.zeaon.githubmobile.core.error.toUiText
import dev.zeaon.githubmobile.data.repository.SearchHistoryRepository
import dev.zeaon.githubmobile.data.repository.SearchRepository
import dev.zeaon.githubmobile.domain.model.SearchCategory
import dev.zeaon.githubmobile.domain.model.SearchFilters
import dev.zeaon.githubmobile.domain.model.SearchOutcome
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state of the search page.
 *
 * @property query current search input text
 * @property recentSearches locally persisted search history
 * @property overview combined 6-category results preview
 */
data class SearchUiState(
    val query: String = "",
    val recentSearches: List<String> = emptyList(),
    val overview: SearchOverviewState = SearchOverviewState(),
)

/**
 * Combined results page: every category loads independently, so one failing
 * section (e.g. code search without authentication) does not break the rest
 * of the page.
 */
data class SearchOverviewState(
    val query: String = "",
    val sections: Map<SearchCategory, SearchSectionState> = emptyMap(),
)

/**
 * State of one category section on the combined results page.
 */
sealed interface SearchSectionState {
    data object Loading : SearchSectionState
    data class Success(val outcome: SearchOutcome) : SearchSectionState
    data object Empty : SearchSectionState
    data class Error(val message: UiText) : SearchSectionState
}

/**
 * ViewModel of the search page.
 *
 * Owns the query text, the persisted history and the combined overview; each
 * overview section loads in its own coroutine so sections fail and retry
 * independently.
 */
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository,
    private val historyRepository: SearchHistoryRepository,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _overview = MutableStateFlow(SearchOverviewState())

    val uiState: StateFlow<SearchUiState> =
        combine(_query, _overview, historyRepository.recentSearches) { query, overview, recent ->
            SearchUiState(query = query, recentSearches = recent, overview = overview)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = SearchUiState(),
        )

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun clearQuery() {
        _query.value = ""
        _overview.value = SearchOverviewState()
    }

    fun recordSearch(query: String) {
        viewModelScope.launch { historyRepository.addRecent(query) }
    }

    fun removeRecent(query: String) {
        viewModelScope.launch { historyRepository.removeRecent(query) }
    }

    fun clearRecent() {
        viewModelScope.launch { historyRepository.clearRecent() }
    }

    /** Enters the combined results preview for [query]. */
    fun submitSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        recordSearch(trimmed)
        loadOverview(trimmed)
    }

    /**
     * Loads a small result set for every category of the combined preview.
     * Reloading the same query keeps the cached sections unless [force].
     */
    fun loadOverview(query: String, force: Boolean = false) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        if (!force && _overview.value.query == trimmed) return
        viewModelScope.launch {
            _overview.value = SearchOverviewState(
                query = trimmed,
                sections = SearchCategory.displayOrder.associateWith { SearchSectionState.Loading },
            )
            coroutineScope {
                SearchCategory.displayOrder
                    .map { category -> async { loadSection(category) } }
                    .forEach { it.await() }
            }
        }
    }

    /** Reloads a single failed section. */
    fun retrySection(category: SearchCategory) {
        viewModelScope.launch { loadSection(category) }
    }

    private suspend fun loadSection(category: SearchCategory) {
        val query = _overview.value.query
        updateSection(category, SearchSectionState.Loading)
        val outcome = try {
            searchRepository.search(
                category = category,
                query = query,
                filters = SearchFilters(),
                page = FIRST_PAGE,
                perPage = ITEMS_PER_SECTION,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            updateSection(category, SearchSectionState.Error(e.toUiText()))
            return
        }
        updateSection(
            category,
            if (outcome.isEmpty) {
                SearchSectionState.Empty
            } else {
                SearchSectionState.Success(outcome)
            },
        )
    }

    private fun updateSection(category: SearchCategory, section: SearchSectionState) {
        _overview.update { current ->
            SearchOverviewState(
                query = current.query,
                sections = current.sections + (category to section),
            )
        }
    }

    companion object {
        private const val ITEMS_PER_SECTION = 3
        private const val FIRST_PAGE = 1
        private const val STOP_TIMEOUT_MS = 5_000L
    }
}