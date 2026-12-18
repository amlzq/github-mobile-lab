package dev.zeaon.githubmobile.core.error

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.zeaon.githubmobile.R
import java.io.IOException

/**
 * Thrown when a GitHub API request cannot be completed.
 *
 * Carries a user-facing [message] produced by the data layer, mirroring the
 * error contexts of the GitHub REST endpoints.
 */
class GitHubApiException(
    val userMessage: String,
    cause: Throwable? = null,
) : Exception(userMessage, cause)

/**
 * UI-facing text representation.
 *
 * API errors arrive as [Raw] messages; infrastructure failures map to
 * string resources so they can be localized.
 */
sealed interface UiText {
    data class Raw(val value: String) : UiText
    data class Res(@StringRes val id: Int) : UiText
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Raw -> value
    is UiText.Res -> stringResource(id)
}

/**
 * Converts a data-layer failure into a [UiText].
 */
fun Throwable.toUiText(): UiText = when (this) {
    is GitHubApiException -> UiText.Raw(userMessage)
    is IOException -> UiText.Res(R.string.error_network)
    else -> UiText.Res(R.string.error_unknown)
}
