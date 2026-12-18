package dev.zeaon.githubmobile.navigation

import dev.zeaon.githubmobile.domain.model.SearchCategory
import kotlinx.serialization.Serializable

/**
 * Type-safe navigation routes.
 *
 * Routes carry stable identifiers (`owner/name`-style strings, category
 * names) rather than whole application objects, which also makes deep linking
 * easier to support later.
 */
sealed interface Route {

    /** Search page: query input, history, suggestions and the combined
     * results preview. */
    @Serializable
    data object Search : Route

    /** Full result list for one category. */
    @Serializable
    data class SearchResultsCategory(
        val query: String,
        val category: SearchCategory,
    ) : Route
}