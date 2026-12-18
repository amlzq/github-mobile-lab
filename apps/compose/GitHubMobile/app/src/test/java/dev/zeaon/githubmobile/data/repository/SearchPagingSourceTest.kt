package dev.zeaon.githubmobile.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingSource.LoadParams
import dev.zeaon.githubmobile.data.remote.dto.RepositoryDto
import dev.zeaon.githubmobile.data.remote.dto.RepositoryOwnerDto
import dev.zeaon.githubmobile.data.remote.dto.SearchEnvelopeDto
import dev.zeaon.githubmobile.domain.model.SearchCategory
import dev.zeaon.githubmobile.domain.model.SearchFilters
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchPagingSourceTest {

    private val api = FakeGitHubApiService()
    private val repository = SearchRepository(api)

    private fun pagingSource() = SearchPagingSource(
        query = "flutter",
        category = SearchCategory.Repositories,
        filters = SearchFilters(),
        repository = repository,
    )

    private fun repo(name: String) = RepositoryDto(
        fullName = name,
        owner = RepositoryOwnerDto(login = name.substringBefore('/'), avatarUrl = "a"),
        stargazersCount = 1,
    )

    @Test
    fun `first page has no prev key and a next key while matches remain`() = runTest {
        api.repositoriesResult = SearchEnvelopeDto(
            totalCount = 100,
            items = (1..20).map { repo("flutter/repo$it") },
        )

        val result = pagingSource().load(
            LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false),
        )

        assertTrue(result is PagingSource.LoadResult.Page)
        val page = result as PagingSource.LoadResult.Page
        assertEquals(20, page.data.size)
        assertNull(page.prevKey)
        assertEquals(2, page.nextKey)
    }

    @Test
    fun `last page has no next key`() = runTest {
        api.repositoriesResult = SearchEnvelopeDto(
            totalCount = 25,
            items = (21..25).map { repo("flutter/repo$it") },
        )

        val result = pagingSource().load(
            LoadParams.Append(key = 2, loadSize = 20, placeholdersEnabled = false),
        )

        val page = result as PagingSource.LoadResult.Page
        assertEquals(5, page.data.size)
        assertEquals(1, page.prevKey)
        assertNull(page.nextKey)
    }

    @Test
    fun `api failure surfaces as load error`() = runTest {
        api.failure = FakeGitHubApiService.httpException(403)

        val result = pagingSource().load(
            LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false),
        )

        assertTrue(result is PagingSource.LoadResult.Error)
    }

    @Test
    fun `page number and page size are forwarded to the repository`() = runTest {
        api.repositoriesResult = SearchEnvelopeDto(
            totalCount = 3,
            items = listOf(repo("flutter/a")),
        )

        pagingSource().load(
            LoadParams.Append(key = 3, loadSize = 20, placeholdersEnabled = false),
        )

        val query = api.repositoryQueries.single()
        assertEquals("flutter", query["q"])
        assertEquals(3, query["page"])
        assertEquals(20, query["perPage"])
    }
}