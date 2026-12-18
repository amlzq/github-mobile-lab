package dev.zeaon.githubmobile.domain.model

import androidx.annotation.Keep

/**
 * Resource types the user can search for.
 *
 * Icons live in the UI layer ([dev.zeaon.githubmobile.ui.search.icon]) so the
 * domain model stays free of Compose types.
 *
 * Annotated with [Keep] because instances are (de)serialized as type-safe
 * navigation arguments and must survive minified builds.
 */
@Keep
enum class SearchCategory(val label: String) {
    Code("Code"),
    Repositories("Repositories"),
    Issues("Issues"),
    PullRequests("Pull Requests"),
    People("People"),
    Organizations("Organizations"),
    JumpTo("Jump to");

    /**
     * Suggestion title, e.g. `Repositories with "flutter"`.
     */
    fun suggestionFor(query: String): String =
        if (this == JumpTo) "Jump to \"$query\"" else "$label with \"$query\""

    /**
     * Footer noun used by the combined results preview,
     * e.g. `code results`, `pull requests`.
     */
    val moreNoun: String
        get() = when (this) {
            Code -> "code results"
            Repositories -> "repositories"
            Issues -> "issues"
            PullRequests -> "pull requests"
            People -> "people"
            Organizations -> "organizations"
            JumpTo -> "results"
        }

    /**
     * Categories whose result list is repository-like (sort dropdown applies).
     */
    val isRepositoryLike: Boolean
        get() = this == Repositories || this == JumpTo

    /**
     * Categories whose result list is issue-like (state filter applies).
     */
    val isIssueLike: Boolean
        get() = this == Issues || this == PullRequests

    companion object {
        /**
         * Section display order on the combined results page,
         * mirroring the product design.
         */
        val displayOrder: List<SearchCategory> = listOf(
            Repositories,
            Issues,
            PullRequests,
            Code,
            People,
            Organizations,
        )

        /**
         * Resolves a category from its route param name.
         */
        fun fromName(name: String?): SearchCategory =
            entries.firstOrNull { it.name == name } ?: Repositories
    }
}

/**
 * Sort options for repository search results.
 */
enum class RepoSort(val label: String, val sortParam: String?, val orderParam: String?) {
    BestMatch("Best match", null, null),
    MostStars("Most stars", "stars", "desc"),
    FewestStars("Fewest stars", "stars", "asc"),
    RecentlyUpdated("Recently updated", "updated", "desc"),
}

/**
 * Open/closed filter for Issue and Pull Request searches.
 */
enum class IssueStateFilter(val label: String, val stateParam: String?) {
    All("All", null),
    Open("Open", "open"),
    Closed("Closed", "closed"),
}

/**
 * Optional filters forwarded to the repository layer.
 */
data class SearchFilters(
    val repoSort: RepoSort = RepoSort.BestMatch,
    val issueState: IssueStateFilter = IssueStateFilter.All,
)