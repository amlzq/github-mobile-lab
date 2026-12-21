package dev.zeaon.githubmobile.data.repository

import dev.zeaon.githubmobile.data.remote.api.GitHubApiService
import dev.zeaon.githubmobile.data.remote.dto.CodeDto
import dev.zeaon.githubmobile.data.remote.dto.IssueDto
import dev.zeaon.githubmobile.data.remote.dto.RepositoryDto
import dev.zeaon.githubmobile.data.remote.dto.SearchEnvelopeDto
import dev.zeaon.githubmobile.data.remote.dto.UserDto
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

/**
 * In-memory fake of the GitHub REST search endpoints.
 *
 * Records the queries it was called with so tests can assert qualifier
 * building, and can be configured to fail with transport or HTTP errors via
 * [failure].
 */
class FakeGitHubApiService : GitHubApiService {

    /** When set, every call throws this instead of returning a result. */
    var failure: Throwable? = null

    /** When set, only [getUser] throws this (profile hydration is optional). */
    var getUserFailure: Throwable? = null

    /** When set, only [searchCode] throws this (code search needs a token). */
    var searchCodeFailure: Throwable? = null

    var repositoriesResult: SearchEnvelopeDto<RepositoryDto> =
        SearchEnvelopeDto(0, emptyList())
    var codeResult: SearchEnvelopeDto<CodeDto> = SearchEnvelopeDto(0, emptyList())
    var issuesResult: SearchEnvelopeDto<IssueDto> = SearchEnvelopeDto(0, emptyList())
    var usersResult: SearchEnvelopeDto<UserDto> = SearchEnvelopeDto(0, emptyList())
    var userResult: UserDto? = null
    var repositoryResult: RepositoryDto? = null

    val repositoryQueries = mutableListOf<Map<String, Any?>>()
    val codeQueries = mutableListOf<Map<String, Any?>>()
    val issueQueries = mutableListOf<Map<String, Any?>>()
    val userQueries = mutableListOf<Map<String, Any?>>()
    val getUserCalls = mutableListOf<String>()
    val getRepositoryCalls = mutableListOf<String>()

    private fun <T> respond(value: T): T {
        failure?.let { throw it }
        return value
    }

    override suspend fun searchRepositories(
        query: String,
        page: Int,
        perPage: Int,
        sort: String?,
        order: String?,
    ): SearchEnvelopeDto<RepositoryDto> {
        repositoryQueries += mapOf(
            "q" to query,
            "page" to page,
            "perPage" to perPage,
            "sort" to sort,
            "order" to order,
        )
        return respond(repositoriesResult)
    }

    override suspend fun searchCode(
        query: String,
        page: Int,
        perPage: Int,
    ): SearchEnvelopeDto<CodeDto> {
        codeQueries += mapOf("q" to query, "page" to page, "perPage" to perPage)
        searchCodeFailure?.let { throw it }
        return respond(codeResult)
    }

    override suspend fun searchIssues(
        query: String,
        page: Int,
        perPage: Int,
    ): SearchEnvelopeDto<IssueDto> {
        issueQueries += mapOf("q" to query, "page" to page, "perPage" to perPage)
        return respond(issuesResult)
    }

    override suspend fun searchUsers(
        query: String,
        page: Int,
        perPage: Int,
    ): SearchEnvelopeDto<UserDto> {
        userQueries += mapOf("q" to query, "page" to page, "perPage" to perPage)
        return respond(usersResult)
    }

    override suspend fun getUser(login: String): UserDto {
        getUserCalls += login
        getUserFailure?.let { throw it }
        return respond(userResult ?: UserDto(login = login, avatarUrl = ""))
    }

    override suspend fun getRepository(owner: String, repo: String): RepositoryDto {
        getRepositoryCalls += "$owner/$repo"
        return respond(
            repositoryResult ?: throw httpException(404),
        )
    }

    companion object {
        fun httpException(code: Int): HttpException = HttpException(
            Response.error<Unit>(
                code,
                "{}".toResponseBody("application/json".toMediaType()),
            ),
        )
    }
}