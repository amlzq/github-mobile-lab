package dev.zeaon.githubmobile.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persists recent search queries.
 *
 * Entries are stored most-recent-first, deduplicated and capped to
 * [MAX_RECENT].
 */
@Singleton
class SearchHistoryRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {

    val recentSearches: Flow<List<String>> =
        dataStore.data.map { prefs -> decode(prefs[RECENT_KEY]) }

    suspend fun addRecent(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        dataStore.edit { prefs ->
            val current = decode(prefs[RECENT_KEY]).toMutableList()
            current.remove(trimmed)
            current.add(0, trimmed)
            prefs[RECENT_KEY] = encode(current.take(MAX_RECENT))
        }
    }

    suspend fun removeRecent(query: String) {
        dataStore.edit { prefs ->
            val current = decode(prefs[RECENT_KEY]).toMutableList()
            current.remove(query)
            prefs[RECENT_KEY] = encode(current)
        }
    }

    suspend fun clearRecent() {
        dataStore.edit { prefs -> prefs[RECENT_KEY] = encode(emptyList()) }
    }

    private fun encode(queries: List<String>): String =
        json.encodeToString(ListSerializer(String.serializer()), queries)

    private fun decode(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            json.decodeFromString(ListSerializer(String.serializer()), raw)
        } catch (e: Exception) {
            emptyList()
        }
    }

    companion object {
        val RECENT_KEY = stringPreferencesKey("search.recent_queries")
        const val MAX_RECENT = 10

        private val json = Json { ignoreUnknownKeys = true }
    }
}