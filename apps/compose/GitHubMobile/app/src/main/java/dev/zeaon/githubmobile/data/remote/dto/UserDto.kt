package dev.zeaon.githubmobile.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * REST representation of a user search item (People / Organizations search).
 *
 * The search endpoint returns a limited field set; [name] and [bio] are only
 * populated via the dedicated `/users/{login}` endpoint.
 */
@Serializable
data class UserDto(
    val login: String = "",
    @SerialName("avatar_url") val avatarUrl: String = "",
    val name: String? = null,
    val bio: String? = null,
)