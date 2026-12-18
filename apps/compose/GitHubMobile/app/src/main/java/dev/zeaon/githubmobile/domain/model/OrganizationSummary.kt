package dev.zeaon.githubmobile.domain.model

/**
 * Application-facing summary of a GitHub organization.
 */
data class OrganizationSummary(
    val login: String,
    val avatarUrl: String,
    /** Display name from the org profile, when available. */
    val name: String? = null,
    /** Profile description, when available. */
    val bio: String? = null,
) {
    val displayName: String
        get() = if (name.isNullOrEmpty()) login else name
}