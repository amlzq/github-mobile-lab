package dev.zeaon.githubmobile.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * REST envelope shared by all GitHub search endpoints:
 * `{ "total_count": int, "items": [ ... ] }`.
 */
@Serializable
data class SearchEnvelopeDto<T>(
    val totalCount: Int = 0,
    val items: List<T> = emptyList(),
)