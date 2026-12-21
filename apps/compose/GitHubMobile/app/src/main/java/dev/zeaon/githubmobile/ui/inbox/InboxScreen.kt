package dev.zeaon.githubmobile.ui.inbox

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.zeaon.githubmobile.R

/**
 * Inbox tab: notifications for mentions, review requests, assignments, and
 * other account activity.
 *
 * Page content is a placeholder for now.
 */
@Composable
fun InboxScreen(modifier: Modifier = Modifier) {
    // TODO(inbox): replace with the real Inbox feature content.
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(stringResource(R.string.inbox_placeholder))
    }
}