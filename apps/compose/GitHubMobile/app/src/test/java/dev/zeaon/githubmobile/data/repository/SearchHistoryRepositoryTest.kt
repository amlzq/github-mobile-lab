package dev.zeaon.githubmobile.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SearchHistoryRepositoryTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var repository: SearchHistoryRepository

    @Before
    fun setUp() {
        dataStore = PreferenceDataStoreFactory.create(
            produceFile = { File(temporaryFolder.newFolder(), "search_history.preferences_pb") },
        )
        repository = SearchHistoryRepository(dataStore)
    }

    @Test
    fun `recent searches start empty`() = runTest {
        assertEquals(emptyList<String>(), repository.recentSearches.first())
    }

    @Test
    fun `entries are stored most recent first and deduplicated`() = runTest {
        repository.addRecent("flutter")
        repository.addRecent("kotlin")
        repository.addRecent("flutter")

        assertEquals(listOf("flutter", "kotlin"), repository.recentSearches.first())
    }

    @Test
    fun `entries are trimmed and blanks ignored`() = runTest {
        repository.addRecent("  compose  ")
        repository.addRecent("   ")

        assertEquals(listOf("compose"), repository.recentSearches.first())
    }

    @Test
    fun `remove drops a single entry`() = runTest {
        repository.addRecent("a")
        repository.addRecent("b")

        repository.removeRecent("a")

        assertEquals(listOf("b"), repository.recentSearches.first())
    }

    @Test
    fun `clear empties the history`() = runTest {
        repository.addRecent("a")
        repository.addRecent("b")

        repository.clearRecent()

        assertEquals(emptyList<String>(), repository.recentSearches.first())
    }

    @Test
    fun `history is capped to the maximum`() = runTest {
        repeat(SearchHistoryRepository.MAX_RECENT + 5) { index ->
            repository.addRecent("query-$index")
        }

        val recent = repository.recentSearches.first()
        assertEquals(SearchHistoryRepository.MAX_RECENT, recent.size)
        assertEquals("query-${SearchHistoryRepository.MAX_RECENT + 4}", recent.first())
    }
}