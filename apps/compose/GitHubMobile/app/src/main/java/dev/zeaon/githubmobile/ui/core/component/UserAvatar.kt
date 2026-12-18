package dev.zeaon.githubmobile.ui.core.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import dev.zeaon.githubmobile.R

/**
 * Circular avatar backed by a remote image URL.
 *
 * Shows a neutral placeholder background while loading or when [url] is
 * blank; failed loads degrade to the placeholder instead of crashing.
 */
@Composable
fun UserAvatar(
    url: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    contentDescription: String? = null,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        if (url.isNotEmpty()) {
            AsyncImage(
                model = url,
                contentDescription = contentDescription ?: stringResource(R.string.a11y_avatar),
                modifier = Modifier.size(size),
                contentScale = ContentScale.Crop,
            )
        }
    }
}