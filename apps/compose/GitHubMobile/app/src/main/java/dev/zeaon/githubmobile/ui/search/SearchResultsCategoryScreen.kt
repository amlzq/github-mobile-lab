package dev.zeaon.githubmobile.ui.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import dev.zeaon.githubmobile.R
import dev.zeaon.githubmobile.core.error.asString
import dev.zeaon.githubmobile.core.error.toUiText
import dev.zeaon.githubmobile.domain.model.IssueStateFilter
import dev.zeaon.githubmobile.domain.model.RepoSort
import dev.zeaon.githubmobile.domain.model.SearchCategory
import dev.zeaon.githubmobile.domain.model.SearchFilters
import dev.zeaon.githubmobile.domain.model.SearchItem
import dev.zeaon.githubmobile.ui.core.component.InlineLoadingIndicator
import dev.zeaon.githubmobile.ui.core.component.LoadingView
import dev.zeaon.githubmobile.ui.core.component.MessageView
import dev.zeaon.githubmobile.ui.search.component.SearchResultItem

/**
 * Category results page entry point: owns the ViewModel wiring and forwards
 * filter changes. Results are paged via Paging 3, so the list loads more
 * pages automatically while scrolling.
 */
@Composable
fun SearchResultsCategoryRoute(
    onNavigateBack: () -> Unit,
    viewModel: CategoryResultViewModel = hiltViewModel(),
) {
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val items = viewModel.items.collectAsLazyPagingItems()

    SearchResultsCategoryScreen(
        query = viewModel.query,
        category = viewModel.category,
        filters = filters,
        items = items,
        onRepoSortChange = viewModel::setRepoSort,
        onIssueStateChange = viewModel::setIssueState,
        onNavigateBack = onNavigateBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultsCategoryScreen(
    query: String,
    category: SearchCategory,
    filters: SearchFilters,
    items: LazyPagingItems<SearchItem>,
    onRepoSortChange: (RepoSort) -> Unit,
    onIssueStateChange: (IssueStateFilter) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = category.suggestionFor(query),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.search_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            CategoryFilterBar(
                category = category,
                filters = filters,
                onRepoSortChange = onRepoSortChange,
                onIssueStateChange = onIssueStateChange,
            )
            Box(modifier = Modifier.fillMaxSize()) {
                val refreshState = items.loadState.refresh
                when {
                    refreshState is LoadState.Loading -> LoadingView()

                    refreshState is LoadState.Error -> MessageView(
                        icon = Icons.Outlined.ErrorOutline,
                        title = stringResource(R.string.category_error_title),
                        message = refreshState.error.toUiText().asString(),
                        action = {
                            FilledTonalButton(onClick = { items.retry() }) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.search_retry))
                            }
                        },
                    )

                    items.itemCount == 0 && refreshState is LoadState.NotLoading ->
                        MessageView(
                            icon = Icons.Outlined.SearchOff,
                            title = stringResource(R.string.category_no_results_title),
                            message = stringResource(
                                R.string.category_no_results_message,
                                query,
                            ),
                        )

                    else -> PullToRefreshBox(
                        isRefreshing = refreshState is LoadState.Loading,
                        onRefresh = { items.refresh() },
                    ) {
                        LazyResultsList(items = items)
                    }
                }
            }
        }
    }
}

/**
 * Paginated result list with a footer that surfaces the append load state:
 * a spinner while loading more, a retry affordance on failure and an
 * end-of-list marker.
 */
@Composable
private fun LazyResultsList(items: LazyPagingItems<SearchItem>) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(
            count = items.itemCount,
            key = items.itemKey { item ->
                when (item) {
                    is SearchItem.Repository -> "repo:${item.summary.fullName}"
                    is SearchItem.Code -> "code:${item.summary.repoFullName}:${item.summary.path}"
                    is SearchItem.Issue -> "issue:${item.summary.repoFullName.orEmpty()}:${item.summary.number}"
                    is SearchItem.Person -> "user:${item.summary.login}"
                    is SearchItem.Organization -> "org:${item.summary.login}"
                }
            },
        ) { index ->
            val item = items[index]
            if (item != null) {
                SearchResultItem(item = item)
            }
        }
        item {
            ResultsFooter(
                appendState = items.loadState.append,
                onRetry = { items.retry() },
            )
        }
    }
}

@Composable
private fun ResultsFooter(
    appendState: LoadState,
    onRetry: () -> Unit,
) {
    when (appendState) {
        is LoadState.Loading -> InlineLoadingIndicator()

        is LoadState.Error -> Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = appendState.error.toUiText().asString(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(8.dp))
            FilledTonalButton(onClick = onRetry) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.search_retry))
            }
        }

        is LoadState.NotLoading -> if (appendState.endOfPaginationReached) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.category_no_more_results),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Category-specific filter bar: a sort dropdown for repository-like
 * categories, open/closed chips for issue-like ones.
 */
@Composable
private fun CategoryFilterBar(
    category: SearchCategory,
    filters: SearchFilters,
    onRepoSortChange: (RepoSort) -> Unit,
    onIssueStateChange: (IssueStateFilter) -> Unit,
) {
    when {
        category.isRepositoryLike -> SortBar(
            current = filters.repoSort,
            onSelect = onRepoSortChange,
        )

        category.isIssueLike -> IssueStateFilterBar(
            current = filters.issueState,
            onSelect = onIssueStateChange,
        )
    }
}

@Composable
private fun SortBar(
    current: RepoSort,
    onSelect: (RepoSort) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier
                .clickable { expanded = true }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Sort,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.category_sort, current.label),
                style = MaterialTheme.typography.bodyMedium,
            )
            Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = null,
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            RepoSort.entries.forEach { sort ->
                DropdownMenuItem(
                    text = { Text(sort.label) },
                    onClick = {
                        expanded = false
                        onSelect(sort)
                    },
                )
            }
        }
    }
}

@Composable
private fun IssueStateFilterBar(
    current: IssueStateFilter,
    onSelect: (IssueStateFilter) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IssueStateFilter.entries.forEach { filter ->
            FilterChip(
                selected = filter == current,
                onClick = { onSelect(filter) },
                label = { Text(filter.label) },
            )
        }
    }
}