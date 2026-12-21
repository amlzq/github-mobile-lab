package dev.zeaon.githubmobile.navigation

import dev.zeaon.githubmobile.domain.model.SearchCategory
import kotlinx.serialization.Serializable

/**
 * Type-safe navigation routes.
 *
 * Routes carry stable identifiers (`owner/name`-style strings, category
 * names) rather than whole application objects, which also makes deep linking
 * easier to support later.
 *
 * The app is organized into four bottom-navigation tabs, each backed by its
 * own navigation graph so every tab keeps an independent back stack
 * (the Navigation Compose equivalent of Flutter's
 * `StatefulShellRoute.indexedStack`).
 */
sealed interface Route {

    // ------------------------------------------------------------------
    // Tab roots
    // ------------------------------------------------------------------

    /** Root tab: Home feed. */
    @Serializable
    data object Home : Route

    /** Root tab: Inbox notifications. */
    @Serializable
    data object Inbox : Route

    /** Root tab: Explore. */
    @Serializable
    data object Explore : Route

    /** Root tab: Copilot. */
    @Serializable
    data object Copilot : Route

    // ------------------------------------------------------------------
    // Tab navigation graphs
    // ------------------------------------------------------------------

    @Serializable
    data object HomeGraph : Route

    @Serializable
    data object InboxGraph : Route

    @Serializable
    data object ExploreGraph : Route

    @Serializable
    data object CopilotGraph : Route

    // ------------------------------------------------------------------
    // Home branch destinations
    // ------------------------------------------------------------------

    /**
     * Search page: query input, history, suggestions and the combined
     * results preview.
     *
     * Pushed inside the Home branch so the bottom navigation bar stays
     * visible.
     */
    @Serializable
    data object Search : Route

    /** Full result list for one category. */
    @Serializable
    data class SearchResultsCategory(
        val query: String,
        val category: SearchCategory,
    ) : Route
}