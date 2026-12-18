package dev.zeaon.githubmobile.domain.model

/**
 * A highlighted (or plain) segment inside a code text match.
 */
data class CodeFragmentSegment(
    val text: String,
    /** Whether this segment matched the query and should be emphasized. */
    val highlighted: Boolean = false,
)

/**
 * One `text_matches` entry of a code search hit.
 */
data class CodeTextMatch(
    val segments: List<CodeFragmentSegment>,
)

/**
 * Application-facing summary of a code search hit.
 */
data class CodeSummary(
    val fileName: String,
    /** Repository containing the file, in `owner/repo` form. */
    val repoFullName: String,
    /** Path of the file inside the repository. */
    val path: String,
    val ownerAvatarUrl: String,
    /** GitHub-reported language of the file, when known. */
    val language: String? = null,
    /** Snippets with query match highlighting, empty when the API returned
     * no text matches (e.g. missing the text-match media type). */
    val textMatches: List<CodeTextMatch> = emptyList(),
)