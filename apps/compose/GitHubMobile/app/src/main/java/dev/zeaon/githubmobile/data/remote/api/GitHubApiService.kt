package dev.zeaon.githubmobile.data.remote.api

import dev.zeaon.githubmobile.data.remote.dto.CodeDto
import dev.zeaon.githubmobile.data.remote.dto.IssueDto
import dev.zeaon.githubmobile.data.remote.dto.RepositoryDto
import dev.zeaon.githubmobile.data.remote.dto.SearchEnvelopeDto
import dev.zeaon.githubmobile.data.remote.dto.UserDto
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Service exposing the GitHub REST search endpoints.
 *
 * See https://docs.github.com/rest/search
 */
interface GitHubApiService {

    /**
     * Searches repositories matching [query].
     *
     * [sort] and [order] map to the GitHub `sort`/`order` params; null keeps
     * the default relevance ranking.
     */
    @GET("search/repositories")
    suspend fun searchRepositories(
        @Query("q") query: String,
        @Query("page") page: Int,
        @Query("per_page") perPage: Int,
        @Query("sort") sort: String? = null,
        @Query("order") order: String? = null,
    ): SearchEnvelopeDto<RepositoryDto>

    /**
     * Searches code matching [query].
     *
     * GitHub requires authentication for code search; anonymous calls fail
     * with 401 and surface an explanatory error.
     */
    @GET("search/code")
    @Headers("Accept: application/vnd.github.text-match+json")
    suspend fun searchCode(
        @Query("q") query: String,
        @Query("page") page: Int,
        @Query("per_page") perPage: Int,
    ): SearchEnvelopeDto<CodeDto>

    /**
     * Searches Issues and Pull Requests; the caller qualifies the query with
     * `type:issue` / `type:pr`.
     */
    @GET("search/issues")
    suspend fun searchIssues(
        @Query("q") query: String,
        @Query("page") page: Int,
        @Query("per_page") perPage: Int,
    ): SearchEnvelopeDto<IssueDto>

    /**
     * Searches users; the caller qualifies the query with
     * `type:user` / `type:org`.
     */
    @GET("search/users")
    suspend fun searchUsers(
        @Query("q") query: String,
        @Query("page") page: Int,
        @Query("per_page") perPage: Int,
    ): SearchEnvelopeDto<UserDto>

    /**
     * Fetches a single user profile, used to hydrate People / Organization
     * search results with name and bio.
     */
    @GET("users/{login}")
    suspend fun getUser(
        @Path("login") login: String,
    ): UserDto

    /**
     * Fetches a single repository, used by Jump to to resolve `owner/repo`.
     */
    @GET("repos/{owner}/{repo}")
    suspend fun getRepository(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
    ): RepositoryDto
}