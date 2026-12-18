package dev.zeaon.githubmobile.ui.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.zeaon.githubmobile.data.repository.SearchPagingSource
import dev.zeaon.githubmobile.data.repository.SearchRepository
import dev.zeaon.githubmobile.domain.model.IssueStateFilter
import dev.zeaon.githubmobile.domain.model.RepoSort
import dev.zeaon.githubmobile.domain.model.SearchCategory
import dev.zeaon.githubmobile.domain.model.SearchFilters
import dev.zeaon.githubmobile.domain.model.SearchItem
import dev.zeaon.githubmobile.navigation.Route
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject

/**
 * ViewModel of the paginated category results screen.
 *
 * Results are exposed as [PagingData] from Paging 3: the list auto-loads pages
 * while scrolling, and changing a filter restarts pagination from page 1.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CategoryResultViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val searchRepository: SearchRepository,
) : ViewModel() {

    private val args: Route.SearchResultsCategory = savedStateHandle.toRoute()

    val query: String = args.query

    val category: SearchCategory = args.category

    private val _filters = MutableStateFlow(SearchFilters())

    val filters: StateFlow<SearchFilters> = _filters.asStateFlow()

    val items: Flow<PagingData<SearchItem>> = _filters
        .flatMapLatest { filters ->
            Pager(
                config = PagingConfig(
                    pageSize = PAGE_SIZE,
                    initialLoadSize = PAGE_SIZE,
                ),
                pagingSourceFactory = {
                    SearchPagingSource(
                        query = query,
                        category = category,
                        filters = filters,
                        repository = searchRepository,
                    )
                },
            ).flow
        }
        .cachedIn(viewModelScope)

    fun setRepoSort(sort: RepoSort) {
        _filters.value = _filters.value.copy(repoSort = sort)
    }

    fun setIssueState(state: IssueStateFilter) {
        _filters.value = _filters.value.copy(issueState = state)
    }

    companion object {
        const val PAGE_SIZE = 20
    }
}