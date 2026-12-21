package dev.zeaon.githubmobile.ui.explore

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.zeaon.githubmobile.R

/**
 * Explore tab: search and discover repositories, code, issues, PRs, people,
 * and organizations.
 *
 * Page content is a placeholder for now.
 */
@Composable
fun ExploreScreen(modifier: Modifier = Modifier) {
    // TODO(explore): replace with the real Explore feature content.
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(stringResource(R.string.explore_placeholder))
    }
}