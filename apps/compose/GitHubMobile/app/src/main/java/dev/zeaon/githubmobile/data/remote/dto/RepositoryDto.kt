package dev.zeaon.githubmobile.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * REST representation of a GitHub repository (search item).
 */
@Serializable
data class RepositoryDto(
    @SerialName("full_name") val fullName: String = "",
    val owner: RepositoryOwnerDto? = null,
    @SerialName("stargazers_count") val stargazersCount: Int = 0,
    val description: String? = null,
    val language: String? = null,
)

/**
 * Owner sub-object shared by repository and code search items.
 */
@Serializable
data class RepositoryOwnerDto(
    val login: String = "",
    @SerialName("avatar_url") val avatarUrl: String = "",
)