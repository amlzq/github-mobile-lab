package dev.zeaon.githubmobile.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * REST representation of a code search item.
 *
 * Requires the `application/vnd.github.text-match+json` Accept header to
 * receive [textMatches].
 */
@Serializable
data class CodeDto(
    val name: String = "",
    val path: String = "",
    val repository: CodeRepositoryDto? = null,
    val language: String? = null,
    @SerialName("text_matches") val textMatches: List<CodeTextMatchDto> = emptyList(),
)

@Serializable
data class CodeRepositoryDto(
    @SerialName("full_name") val fullName: String = "",
    val owner: RepositoryOwnerDto? = null,
)

@Serializable
data class CodeTextMatchDto(
    /** Snippet fragment with `<em>` tags around query matches. */
    val fragment: String = "",
)