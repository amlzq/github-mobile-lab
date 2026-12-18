package dev.zeaon.githubmobile.data.repository

import dev.zeaon.githubmobile.core.error.GitHubApiException
import dev.zeaon.githubmobile.data.remote.dto.CodeDto
import dev.zeaon.githubmobile.data.remote.dto.CodeRepositoryDto
import dev.zeaon.githubmobile.data.remote.dto.CodeTextMatchDto
import dev.zeaon.githubmobile.data.remote.dto.IssueDto
import dev.zeaon.githubmobile.data.remote.dto.IssueLabelDto
import dev.zeaon.githubmobile.data.remote.dto.IssueUserDto
import dev.zeaon.githubmobile.data.remote.dto.RepositoryDto
import dev.zeaon.githubmobile.data.remote.dto.RepositoryOwnerDto
import dev.zeaon.githubmobile.data.remote.dto.SearchEnvelopeDto
import dev.zeaon.githubmobile.data.remote.dto.UserDto
import dev.zeaon.githubmobile.domain.model.CodeFragmentSegment
import dev.zeaon.githubmobile.domain.model.IssueStateFilter
import dev.zeaon.githubmobile.domain.model.RepoSort
import dev.zeaon.githubmobile.domain.model.SearchCategory
import dev.zeaon.githubmobile.domain.model.SearchFilters
import dev.zeaon.githubmobile.domain.model.SearchItem
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class SearchRepositoryTest {

    private val api = FakeGitHubApiService()
    private val repository = SearchRepository(api)

    // ------------------------------------------------------------------
    // Query building
    // ------------------------------------------------------------------

    @Test
    fun `repository search forwards sort params and maps items`() = runTest {
        api.repositoriesResult = envelope(
            RepositoryDto(
                fullName = "flutter/flutter",
                owner = RepositoryOwnerDto(login = "flutter", avatarUrl = "https://avatar"),
                stargazersCount = 172_000,
                description = "Flutter SDK",
                language = "Dart",
            ),
        )

        val outcome = repository.searchRepositories("flutter", sort = RepoSort.MostStars)

        assertEquals("flutter", api.repositoryQueries.single()["q"])
        assertEquals("stars", api.repositoryQueries.single()["sort"])
        assertEquals("desc", api.repositoryQueries.single()["order"])
        assertEquals(1, outcome.items.size)
        val item = outcome.items.single() as SearchItem.Repository
        assertEquals("flutter/flutter", item.summary.fullName)
        assertEquals("flutter", item.summary.ownerLogin)
        assertEquals(172_000, item.summary.stargazersCount)
        assertEquals("Dart", item.summary.language)
    }

    @Test
    fun `best match keeps default relevance ranking`() = runTest {
        repository.searchRepositories("flutter", sort = RepoSort.BestMatch)
        assertNull(api.repositoryQueries.single()["sort"])
        assertNull(api.repositoryQueries.single()["order"])
    }

    @Test
    fun `issue search qualifies type and state`() = runTest {
        repository.searchIssues("bug", pullRequests = true, stateFilter = IssueStateFilter.Open)
        assertEquals(
            "bug type:pr state:open",
            api.issueQueries.single()["q"],
        )
    }

    @Test
    fun `issue search without state filter omits qualifier`() = runTest {
        repository.searchIssues("bug", pullRequests = false)
        assertEquals("bug type:issue", api.issueQueries.single()["q"])
    }

    @Test
    fun `people and organizations search qualify type`() = runTest {
        repository.searchPeople("ada")
        assertEquals("ada type:user", api.userQueries[0]["q"])

        repository.searchOrganizations("google")
        assertEquals("google type:org", api.userQueries[1]["q"])
    }

    @Test
    fun `issue items are flagged as pull requests by qualifier`() = runTest {
        api.issuesResult = envelope(
            IssueDto(
                title = "Fix crash",
                number = 42,
                state = "open",
                user = IssueUserDto(login = "octocat", avatarUrl = "https://avatar"),
                repositoryUrl = "https://api.github.com/repos/flutter/flutter",
                comments = 7,
                createdAt = "2024-01-15T10:30:00Z",
                labels = listOf(IssueLabelDto(name = "bug", color = "#d4c5f9")),
            ),
        )

        val outcome = repository.searchIssues("crash", pullRequests = true)
        val item = outcome.items.single() as SearchItem.Issue
        assertTrue(item.summary.isPullRequest)
        assertEquals("flutter/flutter", item.summary.repoFullName)
        assertEquals("bug", item.summary.labels.single().name)
        assertEquals("d4c5f9", item.summary.labels.single().colorHex)
        assertEquals("Open", item.summary.stateLabel)
    }

    // ------------------------------------------------------------------
    // Code search fragment parsing
    // ------------------------------------------------------------------

    @Test
    fun `code search parses highlighted fragments`() = runTest {
        api.codeResult = envelope(
            CodeDto(
                name = "main.dart",
                path = "lib/main.dart",
                repository = CodeRepositoryDto(
                    fullName = "flutter/flutter",
                    owner = RepositoryOwnerDto(login = "flutter", avatarUrl = "https://avatar"),
                ),
                language = "Dart",
                textMatches = listOf(
                    CodeTextMatchDto("void <em>main</em>() {"),
                ),
            ),
        )

        val outcome = repository.searchCode("main")
        val item = outcome.items.single() as SearchItem.Code
        assertEquals("main.dart", item.summary.fileName)
        assertEquals("lib/main.dart", item.summary.path)
        assertEquals("flutter/flutter", item.summary.repoFullName)
        val segments = item.summary.textMatches.single().segments
        assertEquals(
            listOf(
                CodeFragmentSegment("void "),
                CodeFragmentSegment("main", highlighted = true),
                CodeFragmentSegment("() {"),
            ),
            segments,
        )
    }

    // ------------------------------------------------------------------
    // Profile hydration
    // ------------------------------------------------------------------

    @Test
    fun `only the first profiles are hydrated with name and bio`() = runTest {
        api.usersResult = envelope(
            UserDto(login = "user1", avatarUrl = "a1"),
            UserDto(login = "user2", avatarUrl = "a2"),
            UserDto(login = "user3", avatarUrl = "a3"),
            UserDto(login = "user4", avatarUrl = "a4"),
        )
        api.userResult = UserDto(login = "user1", avatarUrl = "a1", name = "User One", bio = "bio")

        val outcome = repository.searchPeople("user")

        // getUser is only called for the first DETAIL_LIMIT profiles.
        assertEquals(listOf("user1", "user2", "user3"), api.getUserCalls)
        val first = (outcome.items[0] as SearchItem.Person).summary
        assertEquals("User One", first.name)
        assertEquals("bio", first.bio)
        val fourth = (outcome.items[3] as SearchItem.Person).summary
        assertNull(fourth.name)
    }

    @Test
    fun `profile hydration failures keep the search item`() = runTest {
        api.usersResult = envelope(UserDto(login = "ghost", avatarUrl = "a"))
        api.getUserFailure = IOException("profile lookup failed")

        val outcome = repository.searchPeople("ghost")

        assertEquals(1, outcome.items.size)
        val person = (outcome.items.single() as SearchItem.Person).summary
        assertEquals("ghost", person.login)
        assertNull(person.name)
        assertNull(person.bio)
    }

    // ------------------------------------------------------------------
    // Error mapping
    // ------------------------------------------------------------------

    @Test
    fun `http 401 maps to authentication required message`() = runTest {
        api.failure = FakeGitHubApiService.httpException(401)

        val error = runCatching { repository.searchRepositories("flutter") }.exceptionOrNull()

        assertTrue(error is GitHubApiException)
        assertEquals(
            "Repository search failed: authentication required (HTTP 401)",
            (error as GitHubApiException).userMessage,
        )
    }

    @Test
    fun `http 403 maps to rate limit message`() = runTest {
        api.failure = FakeGitHubApiService.httpException(403)

        val error = runCatching { repository.searchCode("flutter") }.exceptionOrNull()

        assertTrue(error is GitHubApiException)
        assertTrue((error as GitHubApiException).userMessage.contains("rate limit"))
    }

    @Test
    fun `io errors map to network error message`() = runTest {
        api.failure = IOException("socket closed")

        val error = runCatching { repository.searchIssues("bug", pullRequests = false) }
            .exceptionOrNull()

        assertTrue(error is GitHubApiException)
        assertEquals(
            "Issue search failed: network error",
            (error as GitHubApiException).userMessage,
        )
    }

    // ------------------------------------------------------------------
    // Category dispatch (paging entry point)
    // ------------------------------------------------------------------

    @Test
    fun `search dispatches by category`() = runTest {
        repository.search(SearchCategory.Repositories, "q", SearchFilters(), page = 2, perPage = 20)
        repository.search(SearchCategory.Issues, "q", SearchFilters(), page = 1, perPage = 20)
        repository.search(SearchCategory.PullRequests, "q", SearchFilters(), page = 1, perPage = 20)
        repository.search(SearchCategory.Code, "q", SearchFilters(), page = 1, perPage = 20)
        repository.search(SearchCategory.People, "q", SearchFilters(), page = 1, perPage = 20)
        repository.search(
            SearchCategory.Organizations,
            "q",
            SearchFilters(),
            page = 1,
            perPage = 20
        )

        assertEquals(2, api.repositoryQueries.single()["page"])
        assertEquals("q type:issue", api.issueQueries[0]["q"])
        assertEquals("q type:pr", api.issueQueries[1]["q"])
        assertEquals(1, api.codeQueries.size)
        assertEquals("q type:user", api.userQueries[0]["q"])
        assertEquals("q type:org", api.userQueries[1]["q"])
    }

    // ------------------------------------------------------------------
    // Jump to
    // ------------------------------------------------------------------

    @Test
    fun `jump to resolves owner repo`() = runTest {
        api.repositoryResult = RepositoryDto(
            fullName = "flutter/flutter",
            owner = RepositoryOwnerDto(login = "flutter", avatarUrl = "a"),
            stargazersCount = 1,
        )

        val outcome = repository.jumpTo("flutter/flutter")

        assertEquals(listOf("flutter/flutter"), api.getRepositoryCalls)
        assertEquals(
            "flutter/flutter",
            (outcome.items.single() as SearchItem.Repository).summary.fullName
        )
    }

    @Test
    fun `jump to resolves a login to a user`() = runTest {
        api.userResult = UserDto(login = "octocat", avatarUrl = "a")

        val outcome = repository.jumpTo("octocat")

        assertTrue(outcome.items.single() is SearchItem.Person)
    }

    @Test
    fun `jump to falls back to repository search`() = runTest {
        repository.jumpTo("some random query")

        assertEquals("some random query", api.repositoryQueries.single()["q"])
    }

    private fun <T> envelope(vararg items: T) =
        SearchEnvelopeDto<T>(totalCount = items.size, items = items.toList())
}