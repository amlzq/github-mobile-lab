package dev.zeaon.githubmobile.ui.copilot

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.zeaon.githubmobile.R

/**
 * Copilot tab: GitHub Copilot chat and AI assistance.
 *
 * Page content is a placeholder for now.
 */
@Composable
fun CopilotScreen(modifier: Modifier = Modifier) {
    // TODO(copilot): replace with the real Copilot feature content.
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(stringResource(R.string.copilot_placeholder))
    }
}