package dev.zeaon.githubmobile.domain.model

/**
 * A label attached to an Issue or Pull Request.
 */
data class IssueLabel(
    val name: String,
    /** Label color as 6-digit hex without `#`, e.g. `d4c5f9`. */
    val colorHex: String,
)

/**
 * Application-facing summary of an Issue or Pull Request.
 *
 * Issues and Pull Requests share the GitHub search endpoint; [isPullRequest]
 * distinguishes them.
 */
data class IssueSummary(
    val title: String,
    val number: Int,
    /** `open` or `closed`. */
    val state: String,
    val ownerLogin: String,
    val ownerAvatarUrl: String,
    val isPullRequest: Boolean,
    /** Repository the item belongs to, in `owner/repo` form, when known. */
    val repoFullName: String? = null,
    val commentsCount: Int = 0,
    /** Creation time as epoch milliseconds. */
    val createdAt: Long? = null,
    val labels: List<IssueLabel> = emptyList(),
) {
    val stateLabel: String
        get() = if (state.isEmpty()) state else state[0].uppercase() + state.substring(1)
}