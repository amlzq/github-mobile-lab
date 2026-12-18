package dev.zeaon.githubmobile.ui.search

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zeaon.githubmobile.R
import dev.zeaon.githubmobile.domain.model.SearchCategory
import dev.zeaon.githubmobile.ui.search.component.SearchSection

/**
 * Search page entry point: owns the ViewModel wiring and forwards
 * user intents. The combined 6-category preview is a state of this same
 * screen (the search bar stays pinned above it), reached on submit/tap.
 */
@Composable
fun SearchRoute(
    onNavigateBack: () -> Unit,
    onOpenCategory: (query: String, category: SearchCategory) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SearchScreen(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onClearQuery = viewModel::clearQuery,
        onSubmitSearch = viewModel::submitSearch,
        onRefreshOverview = { query -> viewModel.loadOverview(query, force = true) },
        onRetrySection = viewModel::retrySection,
        onRemoveRecent = viewModel::removeRecent,
        onClearRecent = viewModel::clearRecent,
        onNavigateBack = onNavigateBack,
        onOpenCategory = onOpenCategory,
    )
}

@Composable
fun SearchScreen(
    uiState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onSubmitSearch: (String) -> Unit,
    onRefreshOverview: (String) -> Unit,
    onRetrySection: (SearchCategory) -> Unit,
    onRemoveRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
    onNavigateBack: () -> Unit,
    onOpenCategory: (query: String, category: SearchCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Whether the combined results preview is shown instead of
    // history/suggestions.
    var previewActive by rememberSaveable { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val trimmed = uiState.query.trim()

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    // Back collapses the preview first, like the Flutter implementation.
    BackHandler(enabled = previewActive) { previewActive = false }

    val enterPreview: (String) -> Unit = { query ->
        if (query.trim().isNotEmpty()) {
            previewActive = true
            onSubmitSearch(query)
        }
    }

    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            SearchBarRow(
                query = uiState.query,
                previewActive = previewActive,
                focusRequester = focusRequester,
                onQueryChange = onQueryChange,
                onSubmit = { enterPreview(uiState.query) },
                onBack = {
                    if (previewActive) {
                        previewActive = false
                    } else {
                        onNavigateBack()
                    }
                },
                onClearOrExit = {
                    if (uiState.query.isEmpty() && !previewActive) {
                        onNavigateBack()
                    } else {
                        previewActive = false
                        onClearQuery()
                    }
                },
                onRefresh = {
                    if (previewActive && trimmed.isNotEmpty()) onRefreshOverview(trimmed)
                },
            )
            HorizontalDivider(thickness = 1.dp)
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    previewActive -> OverviewList(
                        overview = uiState.overview,
                        onRetrySection = onRetrySection,
                        onSeeMore = { query, category -> onOpenCategory(query, category) },
                    )

                    uiState.query.isEmpty() -> HistoryBody(
                        recentSearches = uiState.recentSearches,
                        onApplyRecent = onQueryChange,
                        onRemoveRecent = onRemoveRecent,
                        onClearRecent = onClearRecent,
                    )

                    else -> SuggestionsList(
                        query = trimmed,
                        onOpenCategory = { category ->
                            // Jump to resolves to a repository list, mirroring
                            // its repo-like treatment in the filter bar.
                            val target =
                                if (category == SearchCategory.JumpTo) {
                                    SearchCategory.Repositories
                                } else {
                                    category
                                }
                            onOpenCategory(trimmed, target)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchBarRow(
    query: String,
    previewActive: Boolean,
    focusRequester: FocusRequester,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
    onClearOrExit: () -> Unit,
    onRefresh: () -> Unit,
) {
    Row(
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.search_back),
            )
        }
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester),
            singleLine = true,
            placeholder = { Text(stringResource(R.string.search_hint)) },
            shape = RoundedCornerShape(10.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
            trailingIcon = {
                IconButton(onClick = onClearOrExit) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.search_clear),
                    )
                }
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
        )
        IconButton(onClick = onRefresh, enabled = previewActive) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = stringResource(R.string.search_refresh),
            )
        }
    }
}

@Composable
private fun OverviewList(
    overview: SearchOverviewState,
    onRetrySection: (SearchCategory) -> Unit,
    onSeeMore: (query: String, category: SearchCategory) -> Unit,
) {
    val categories = SearchCategory.displayOrder
    val dividerColor = MaterialTheme.colorScheme.surfaceContainerHighest

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        itemsIndexed(categories) { index, category ->
            if (index > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(color = dividerColor),
                )
            }
            SearchSection(
                category = category,
                state = overview.sections[category] ?: SearchSectionState.Loading,
                onRetry = { onRetrySection(category) },
                onSeeMore = { onSeeMore(overview.query, category) },
            )
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SuggestionsList(
    query: String,
    onOpenCategory: (SearchCategory) -> Unit,
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(SearchCategory.entries.toList()) { category ->
            ListItem(
                leadingContent = { Icon(imageVector = category.icon, contentDescription = null) },
                headlineContent = { Text(category.suggestionFor(query)) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                modifier = Modifier.clickable { onOpenCategory(category) },
            )
        }
    }
}

@Composable
private fun HistoryBody(
    recentSearches: List<String>,
    onApplyRecent: (String) -> Unit,
    onRemoveRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
) {
    if (recentSearches.isEmpty()) {
        SearchEmptyState()
        return
    }
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 16.dp, end = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.search_recent_title).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = onClearRecent) {
                    Text(stringResource(R.string.search_recent_clear))
                }
            }
        }
        items(recentSearches) { entry ->
            ListItem(
                leadingContent = {
                    Icon(imageVector = Icons.Filled.History, contentDescription = null)
                },
                headlineContent = { Text(entry) },
                trailingContent = {
                    IconButton(onClick = { onRemoveRecent(entry) }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.search_recent_remove),
                        )
                    }
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                modifier = Modifier.clickable { onApplyRecent(entry) },
            )
        }
    }
}

@Composable
private fun SearchEmptyState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.search_empty_title),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.search_empty_message),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}