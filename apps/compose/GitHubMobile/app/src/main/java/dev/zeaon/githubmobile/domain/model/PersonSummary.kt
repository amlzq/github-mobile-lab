package dev.zeaon.githubmobile.domain.model

/**
 * Application-facing summary of a GitHub user found via People search.
 */
data class PersonSummary(
    val login: String,
    val avatarUrl: String,
    /** Display name from the user profile, when available. */
    val name: String? = null,
    /** Profile bio, when available. */
    val bio: String? = null,
) {
    val displayName: String
        get() = if (name.isNullOrEmpty()) login else name
}