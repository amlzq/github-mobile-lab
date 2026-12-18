package dev.zeaon.githubmobile.data.repository

import dev.zeaon.githubmobile.core.error.GitHubApiException
import dev.zeaon.githubmobile.data.remote.api.GitHubApiService
import dev.zeaon.githubmobile.data.remote.dto.CodeDto
import dev.zeaon.githubmobile.data.remote.dto.IssueDto
import dev.zeaon.githubmobile.data.remote.dto.RepositoryDto
import dev.zeaon.githubmobile.domain.model.CodeFragmentSegment
import dev.zeaon.githubmobile.domain.model.CodeSummary
import dev.zeaon.githubmobile.domain.model.CodeTextMatch
import dev.zeaon.githubmobile.domain.model.IssueLabel
import dev.zeaon.githubmobile.domain.model.IssueStateFilter
import dev.zeaon.githubmobile.domain.model.IssueSummary
import dev.zeaon.githubmobile.domain.model.OrganizationSummary
import dev.zeaon.githubmobile.domain.model.PersonSummary
import dev.zeaon.githubmobile.domain.model.RepoSort
import dev.zeaon.githubmobile.domain.model.RepositorySummary
import dev.zeaon.githubmobile.domain.model.SearchCategory
import dev.zeaon.githubmobile.domain.model.SearchFilters
import dev.zeaon.githubmobile.domain.model.SearchItem
import dev.zeaon.githubmobile.domain.model.SearchOutcome
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository-facing abstraction over GitHub search.
 *
 * Converts REST DTOs into application models and centralizes error mapping so
 * upper layers only ever see [GitHubApiException] with a user-facing message.
 */
@Singleton
class SearchRepository @Inject constructor(
    private val api: GitHubApiService,
) {

    /** Number of profiles hydrated with name/bio per People/Org section. */
    private val detailLimit = 3

    private val ownerRepoPattern = Regex("^[\\w.-]+/[\\w.-]+$")

    /** GitHub logins: alphanumeric or single hyphens, max 39 chars. */
    private val loginPattern = Regex("^[a-zA-Z0-9](?:[a-zA-Z0-9]|-(?=[a-zA-Z0-9])){0,38}$")

    // ---------------------------------------------------------------------
    // Category searches
    // ---------------------------------------------------------------------

    suspend fun searchRepositories(
        query: String,
        sort: RepoSort = RepoSort.BestMatch,
        page: Int = 1,
        perPage: Int = DEFAULT_PER_PAGE,
    ): SearchOutcome = apiCall("Repository search") {
        val envelope = api.searchRepositories(
            query = query,
            page = page,
            perPage = perPage,
            sort = sort.sortParam,
            order = sort.orderParam,
        )
        SearchOutcome(
            totalCount = envelope.totalCount,
            items = envelope.items.map { SearchItem.Repository(it.toSummary()) },
        )
    }

    suspend fun searchCode(
        query: String,
        page: Int = 1,
        perPage: Int = DEFAULT_PER_PAGE,
    ): SearchOutcome = apiCall("Code search") {
        val envelope = api.searchCode(query = query, page = page, perPage = perPage)
        SearchOutcome(
            totalCount = envelope.totalCount,
            items = envelope.items.map { SearchItem.Code(it.toSummary()) },
        )
    }

    suspend fun searchIssues(
        query: String,
        pullRequests: Boolean,
        stateFilter: IssueStateFilter = IssueStateFilter.All,
        page: Int = 1,
        perPage: Int = DEFAULT_PER_PAGE,
    ): SearchOutcome = apiCall(if (pullRequests) "Pull request search" else "Issue search") {
        val qualified = withQualifiers(
            query,
            listOf(
                if (pullRequests) "type:pr" else "type:issue",
                stateFilter.stateParam?.let { "state:$it" },
            ),
        )
        val envelope = api.searchIssues(query = qualified, page = page, perPage = perPage)
        SearchOutcome(
            totalCount = envelope.totalCount,
            items = envelope.items.map { dto ->
                SearchItem.Issue(
                    dto.toSummary().copy(
                        isPullRequest = dto.pullRequest != null || pullRequests,
                    ),
                )
            },
        )
    }

    suspend fun searchPeople(
        query: String,
        page: Int = 1,
        perPage: Int = DEFAULT_PER_PAGE,
    ): SearchOutcome = apiCall("People search") {
        val envelope = api.searchUsers(
            query = withQualifiers(query, listOf("type:user")),
            page = page,
            perPage = perPage,
        )
        val people = envelope.items.map { dto ->
            PersonSummary(login = dto.login, avatarUrl = dto.avatarUrl)
        }
        SearchOutcome(
            totalCount = envelope.totalCount,
            items = hydrateProfiles(people).map { SearchItem.Person(it) },
        )
    }

    suspend fun searchOrganizations(
        query: String,
        page: Int = 1,
        perPage: Int = DEFAULT_PER_PAGE,
    ): SearchOutcome = apiCall("Organization search") {
        val envelope = api.searchUsers(
            query = withQualifiers(query, listOf("type:org")),
            page = page,
            perPage = perPage,
        )
        val organizations = envelope.items.map { dto ->
            OrganizationSummary(login = dto.login, avatarUrl = dto.avatarUrl)
        }
        SearchOutcome(
            totalCount = envelope.totalCount,
            items = hydrateOrgProfiles(organizations).map { SearchItem.Organization(it) },
        )
    }

    /**
     * Single entry point used by the paginated category list: dispatches to
     * the category-specific search above.
     */
    suspend fun search(
        category: SearchCategory,
        query: String,
        filters: SearchFilters,
        page: Int,
        perPage: Int,
    ): SearchOutcome = when (category) {
        SearchCategory.Repositories -> searchRepositories(
            query = query,
            sort = filters.repoSort,
            page = page,
            perPage = perPage,
        )

        SearchCategory.Issues -> searchIssues(
            query = query,
            pullRequests = false,
            stateFilter = filters.issueState,
            page = page,
            perPage = perPage,
        )

        SearchCategory.PullRequests -> searchIssues(
            query = query,
            pullRequests = true,
            stateFilter = filters.issueState,
            page = page,
            perPage = perPage,
        )

        SearchCategory.Code -> searchCode(query = query, page = page, perPage = perPage)
        SearchCategory.People -> searchPeople(query = query, page = page, perPage = perPage)
        SearchCategory.Organizations -> searchOrganizations(
            query = query,
            page = page,
            perPage = perPage,
        )
        // Jump to resolves to a repository lookup, same as the suggestions row.
        SearchCategory.JumpTo -> jumpTo(query)
    }

    // ---------------------------------------------------------------------
    // Jump to
    // ---------------------------------------------------------------------

    /**
     * Smarter Jump to:
     * - `owner/repo` goes straight to that repository;
     * - a single login-looking token goes straight to that user;
     * - anything else falls back to a repository search.
     */
    suspend fun jumpTo(query: String): SearchOutcome {
        if (ownerRepoPattern.matches(query)) {
            val parts = query.split("/")
            val repository = apiCall("Repository lookup") {
                runCatching { api.getRepository(parts[0], parts[1]) }.getOrNull()
            }
            if (repository == null) {
                return SearchOutcome(totalCount = 0, items = emptyList())
            }
            return SearchOutcome(
                totalCount = 1,
                items = listOf(SearchItem.Repository(repository.toSummary())),
            )
        }

        if (loginPattern.matches(query)) {
            val user = apiCall("User lookup") {
                runCatching { api.getUser(query) }.getOrNull()
            }
            if (user != null) {
                return SearchOutcome(
                    totalCount = 1,
                    items = listOf(
                        SearchItem.Person(
                            PersonSummary(login = user.login, avatarUrl = user.avatarUrl),
                        ),
                    ),
                )
            }
        }

        return searchRepositories(query)
    }

    // ---------------------------------------------------------------------
    // Mapping helpers
    // ---------------------------------------------------------------------

    private suspend fun hydrateProfiles(people: List<PersonSummary>): List<PersonSummary> =
        people.mapIndexed { index, person ->
            if (index >= detailLimit) {
                person
            } else {
                val details = fetchProfileDetails(person.login)
                person.copy(name = details.first, bio = details.second)
            }
        }

    private suspend fun hydrateOrgProfiles(
        organizations: List<OrganizationSummary>,
    ): List<OrganizationSummary> = organizations.mapIndexed { index, organization ->
        if (index >= detailLimit) {
            organization
        } else {
            val details = fetchProfileDetails(organization.login)
            organization.copy(name = details.first, bio = details.second)
        }
    }

    /**
     * Fetches name/bio for a profile; the search endpoint does not return
     * these fields. Failures are ignored: profile details are optional
     * decoration.
     */
    private suspend fun fetchProfileDetails(login: String): Pair<String?, String?> = try {
        val user = api.getUser(login)
        user.name to user.bio
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null to null
    }

    private fun RepositoryDto.toSummary() = RepositorySummary(
        fullName = fullName,
        ownerLogin = owner?.login.orEmpty(),
        ownerAvatarUrl = owner?.avatarUrl.orEmpty(),
        stargazersCount = stargazersCount,
        description = description,
        language = language,
    )

    private fun IssueDto.toSummary() = IssueSummary(
        title = title,
        number = number,
        state = state,
        ownerLogin = user?.login.orEmpty(),
        ownerAvatarUrl = user?.avatarUrl.orEmpty(),
        isPullRequest = pullRequest != null,
        repoFullName = repoFullNameFromApiUrl(repositoryUrl),
        commentsCount = comments,
        createdAt = parseIsoInstant(createdAt),
        labels = labels
            .filter { it.name.isNotEmpty() }
            .map { IssueLabel(name = it.name, colorHex = it.color.removePrefix("#")) },
    )

    private fun repoFullNameFromApiUrl(url: String?): String? {
        if (url == null) return null
        val marker = "/repos/"
        val index = url.indexOf(marker)
        if (index < 0) return null
        return url.substring(index + marker.length)
    }

    private fun CodeDto.toSummary() = CodeSummary(
        fileName = name,
        repoFullName = repository?.fullName.orEmpty(),
        path = path,
        ownerAvatarUrl = repository?.owner?.avatarUrl.orEmpty(),
        language = language,
        textMatches = textMatches.map { match ->
            CodeTextMatch(segments = parseFragment(match.fragment))
        },
    )

    /**
     * Splits a text-match fragment on its `<em>` emphasis tags into
     * plain/highlighted segments.
     */
    private fun parseFragment(fragment: String): List<CodeFragmentSegment> {
        val segments = mutableListOf<CodeFragmentSegment>()
        val emphasis = Regex("<em>(.*?)</em>", RegexOption.DOT_MATCHES_ALL)
        var cursor = 0
        for (match in emphasis.findAll(fragment)) {
            if (match.range.first > cursor) {
                segments += CodeFragmentSegment(
                    text = fragment.substring(cursor, match.range.first),
                )
            }
            segments += CodeFragmentSegment(
                text = match.groupValues[1],
                highlighted = true,
            )
            cursor = match.range.last + 1
        }
        if (cursor < fragment.length) {
            segments += CodeFragmentSegment(text = fragment.substring(cursor))
        }
        return segments
    }

    private fun parseIsoInstant(value: String?): Long? {
        if (value.isNullOrBlank()) return null
        return try {
            isoFormat.parse(value)?.time
        } catch (e: ParseException) {
            null
        }
    }

    // ---------------------------------------------------------------------
    // Error mapping
    // ---------------------------------------------------------------------

    /**
     * Runs [block] and converts transport/serialization failures into a
     * [GitHubApiException] with a user-facing message.
     */
    private suspend fun <T> apiCall(
        context: String,
        block: suspend () -> T,
    ): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: GitHubApiException) {
        throw e
    } catch (e: HttpException) {
        throw GitHubApiException("$context failed: ${statusDescription(e.code())}", e)
    } catch (e: IOException) {
        throw GitHubApiException("$context failed: network error", e)
    } catch (e: SerializationException) {
        throw GitHubApiException("$context failed: unexpected response format", e)
    }

    private fun statusDescription(code: Int): String = when (code) {
        401 -> "authentication required (HTTP 401)"
        403 -> "rate limit likely exceeded (HTTP 403)"
        else -> "(HTTP $code)"
    }

    companion object {
        const val DEFAULT_PER_PAGE = 20

        private val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }

        /** Builds a search query with space-separated qualifiers. */
        fun withQualifiers(query: String, qualifiers: List<String?>): String =
            (listOf(query) + qualifiers.filterNotNull())
                .filter { it.isNotEmpty() }
                .joinToString(" ")
    }
}