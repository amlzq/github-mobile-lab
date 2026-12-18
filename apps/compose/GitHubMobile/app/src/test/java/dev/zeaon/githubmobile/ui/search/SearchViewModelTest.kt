package dev.zeaon.githubmobile.ui.search

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import dev.zeaon.githubmobile.MainDispatcherRule
import dev.zeaon.githubmobile.data.remote.dto.CodeDto
import dev.zeaon.githubmobile.data.remote.dto.CodeRepositoryDto
import dev.zeaon.githubmobile.data.remote.dto.IssueDto
import dev.zeaon.githubmobile.data.remote.dto.IssueUserDto
import dev.zeaon.githubmobile.data.remote.dto.RepositoryDto
import dev.zeaon.githubmobile.data.remote.dto.RepositoryOwnerDto
import dev.zeaon.githubmobile.data.remote.dto.SearchEnvelopeDto
import dev.zeaon.githubmobile.data.remote.dto.UserDto
import dev.zeaon.githubmobile.data.repository.FakeGitHubApiService
import dev.zeaon.githubmobile.data.repository.SearchHistoryRepository
import dev.zeaon.githubmobile.data.repository.SearchRepository
import dev.zeaon.githubmobile.domain.model.SearchCategory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toCollection
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val api = FakeGitHubApiService()

    private lateinit var viewModel: SearchViewModel

    /** Collected UI states; keeps the WhileSubscribed flow active. */
    private val states = mutableListOf<SearchUiState>()

    private fun newViewModel() {
        // An unconfined scope makes DataStore reads/writes synchronous inside
        // the test, keeping state assertions deterministic.
        val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
            scope = CoroutineScope(Dispatchers.Unconfined),
            produceFile = { File(temporaryFolder.newFolder(), "history.preferences_pb") },
        )
        viewModel = SearchViewModel(
            searchRepository = SearchRepository(api),
            historyRepository = SearchHistoryRepository(dataStore),
        )
    }

    /**
     * Runs [block] against a fresh ViewModel with a background collector
     * attached, so state updates are deterministic. The latest collected
     * state is available as [lastState].
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun searchTest(block: suspend () -> Unit) = runTest {
        newViewModel()
        states.clear()
        val collector = backgroundScope.launch(Dispatchers.Unconfined) {
            viewModel.uiState.toCollection(states)
        }
        try {
            block()
            advanceUntilIdle()
        } finally {
            collector.cancel()
        }
    }

    private val lastState: SearchUiState
        get() = states.last()

    private fun seedSuccessfulSearch() {
        api.repositoriesResult = envelope(
            RepositoryDto(
                fullName = "flutter/flutter",
                owner = RepositoryOwnerDto(login = "flutter", avatarUrl = "a"),
                stargazersCount = 100,
            ),
        )
        api.issuesResult = envelope(
            IssueDto(
                title = "A bug",
                number = 7,
                state = "open",
                user = IssueUserDto(login = "octocat", avatarUrl = "a"),
            ),
        )
        api.codeResult = envelope(
            CodeDto(
                name = "main.dart",
                path = "lib/main.dart",
                repository = CodeRepositoryDto(
                    fullName = "flutter/flutter",
                    owner = RepositoryOwnerDto(login = "flutter", avatarUrl = "a"),
                ),
            ),
        )
        api.usersResult = envelope(
            UserDto(login = "flutterdev", avatarUrl = "a"),
        )
    }

    @Test
    fun `submitSearch records history and loads every section`() = searchTest {
        seedSuccessfulSearch()

        viewModel.submitSearch("flutter")

        assertEquals("flutter", lastState.overview.query)
        assertEquals(listOf("flutter"), lastState.recentSearches)
        assertTrue(lastState.overview.sections.values.all { it is SearchSectionState.Success })
    }

    @Test
    fun `a failing section does not break the others`() = searchTest {
        seedSuccessfulSearch()
        // Code search requires authentication; anonymous calls fail with 401.
        api.searchCodeFailure = FakeGitHubApiService.httpException(401)

        viewModel.submitSearch("flutter")

        val sections = lastState.overview.sections
        assertTrue(sections[SearchCategory.Code] is SearchSectionState.Error)
        assertTrue(sections[SearchCategory.Repositories] is SearchSectionState.Success)
        assertTrue(sections[SearchCategory.Issues] is SearchSectionState.Success)
    }

    @Test
    fun `retrySection recovers a failed section`() = searchTest {
        seedSuccessfulSearch()
        api.searchCodeFailure = FakeGitHubApiService.httpException(401)

        viewModel.submitSearch("flutter")
        assertTrue(
            lastState.overview.sections[SearchCategory.Code] is SearchSectionState.Error,
        )

        api.searchCodeFailure = null
        viewModel.retrySection(SearchCategory.Code)

        assertTrue(
            lastState.overview.sections[SearchCategory.Code] is SearchSectionState.Success,
        )
    }

    @Test
    fun `empty sections render as Empty state`() = searchTest {
        // All endpoints return zero matches.
        viewModel.submitSearch("nothingmatchesthis")

        assertTrue(lastState.overview.sections.values.all { it is SearchSectionState.Empty })
    }

    @Test
    fun `resubmitting the same query keeps the cached overview`() = searchTest {
        seedSuccessfulSearch()

        viewModel.submitSearch("flutter")
        val repositoryCallsAfterFirstLoad = api.repositoryQueries.size

        viewModel.submitSearch("flutter")

        assertEquals(repositoryCallsAfterFirstLoad, api.repositoryQueries.size)
    }

    @Test
    fun `refresh reloads the same query`() = searchTest {
        seedSuccessfulSearch()

        viewModel.submitSearch("flutter")
        val repositoryCallsAfterFirstLoad = api.repositoryQueries.size

        viewModel.loadOverview("flutter", force = true)

        assertTrue(api.repositoryQueries.size > repositoryCallsAfterFirstLoad)
    }

    @Test
    fun `clearQuery resets the overview`() = searchTest {
        seedSuccessfulSearch()

        viewModel.submitSearch("flutter")
        viewModel.clearQuery()

        assertEquals("", lastState.query)
        assertEquals("", lastState.overview.query)
        assertTrue(lastState.overview.sections.isEmpty())
    }

    @Test
    fun `history entries can be removed and cleared`() = searchTest {
        viewModel.submitSearch("flutter")
        viewModel.submitSearch("kotlin")
        assertEquals(listOf("kotlin", "flutter"), lastState.recentSearches)

        viewModel.removeRecent("flutter")
        assertEquals(listOf("kotlin"), lastState.recentSearches)

        viewModel.clearRecent()
        assertTrue(lastState.recentSearches.isEmpty())
    }

    @Test
    fun `onQueryChange updates the input state`() = searchTest {
        viewModel.onQueryChange("flut")

        assertEquals("flut", lastState.query)
    }

    @Test
    fun `blank queries are ignored`() = searchTest {
        viewModel.submitSearch("   ")

        assertTrue(lastState.overview.sections.isEmpty())
        assertTrue(api.repositoryQueries.isEmpty())
    }

    private fun <T> envelope(vararg items: T) =
        SearchEnvelopeDto<T>(totalCount = items.size, items = items.toList())
}