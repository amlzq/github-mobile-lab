package dev.zeaon.githubmobile.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * REST representation of an Issue / Pull Request search item.
 */
@Serializable
data class IssueDto(
    val title: String = "",
    val number: Int = 0,
    val state: String = "",
    val user: IssueUserDto? = null,
    /** Present (an object) only for pull requests. */
    @SerialName("pull_request") val pullRequest: Boolean? = null,
    /** API URL, e.g. `https://api.github.com/repos/owner/repo`. */
    @SerialName("repository_url") val repositoryUrl: String? = null,
    val comments: Int = 0,
    @SerialName("created_at") val createdAt: String? = null,
    val labels: List<IssueLabelDto> = emptyList(),
)

@Serializable
data class IssueUserDto(
    val login: String = "",
    @SerialName("avatar_url") val avatarUrl: String = "",
)

@Serializable
data class IssueLabelDto(
    val name: String = "",
    /** 6-digit hex, with or without `#`. */
    val color: String = "",
)