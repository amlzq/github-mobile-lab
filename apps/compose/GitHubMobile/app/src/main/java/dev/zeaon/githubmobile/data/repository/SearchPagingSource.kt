package dev.zeaon.githubmobile.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import dev.zeaon.githubmobile.domain.model.SearchCategory
import dev.zeaon.githubmobile.domain.model.SearchFilters
import dev.zeaon.githubmobile.domain.model.SearchItem
import kotlinx.coroutines.CancellationException

/**
 * Pages through one search category via [SearchRepository.search].
 *
 * GitHub reports `total_count`, so the next key is derived from the page size
 * and the total: pagination stops once all matches are loaded.
 */
class SearchPagingSource(
    private val query: String,
    private val category: SearchCategory,
    private val filters: SearchFilters,
    private val repository: SearchRepository,
) : PagingSource<Int, SearchItem>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, SearchItem> {
        val page = params.key ?: FIRST_PAGE
        return try {
            val outcome = repository.search(
                category = category,
                query = query,
                filters = filters,
                page = page,
                perPage = params.loadSize,
            )
            LoadResult.Page(
                data = outcome.items,
                prevKey = if (page <= FIRST_PAGE) null else page - 1,
                nextKey = if (outcome.items.isEmpty() ||
                    page * params.loadSize >= outcome.totalCount
                ) {
                    null
                } else {
                    page + 1
                },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    /** Refresh restarts from the page around the current anchor position. */
    override fun getRefreshKey(state: PagingState<Int, SearchItem>): Int? {
        val anchorPosition = state.anchorPosition ?: return null
        val anchorPage = state.closestPageToPosition(anchorPosition) ?: return null
        return anchorPage.prevKey?.plus(1) ?: anchorPage.nextKey?.minus(1)
    }

    companion object {
        const val FIRST_PAGE = 1
    }
}