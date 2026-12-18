package dev.zeaon.githubmobile.domain.model

/**
 * A single search result row, regardless of resource type.
 *
 * The combined results preview and the paginated category list both render
 * these uniformly.
 */
sealed interface SearchItem {
    data class Repository(val summary: RepositorySummary) : SearchItem
    data class Code(val summary: CodeSummary) : SearchItem
    data class Issue(val summary: IssueSummary) : SearchItem
    data class Person(val summary: PersonSummary) : SearchItem
    data class Organization(val summary: OrganizationSummary) : SearchItem
}

/**
 * Result of one search category request.
 *
 * @property totalCount total matches reported by GitHub
 * @property items the page of results carried in this outcome
 */
data class SearchOutcome(
    val totalCount: Int,
    val items: List<SearchItem>,
) {
    val isEmpty: Boolean get() = items.isEmpty()
}