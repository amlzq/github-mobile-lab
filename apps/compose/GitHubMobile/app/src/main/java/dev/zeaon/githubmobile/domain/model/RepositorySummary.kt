package dev.zeaon.githubmobile.domain.model

/**
 * Application-facing summary of a GitHub repository.
 *
 * Represents only the fields the search UI needs, decoupled from the
 * GitHub REST response shape.
 */
data class RepositorySummary(
    /** Full name in `owner/repo` form, e.g. `flutter/flutter`. */
    val fullName: String,
    val ownerLogin: String,
    val ownerAvatarUrl: String,
    val stargazersCount: Int,
    val description: String? = null,
    val language: String? = null,
)