package dev.zeaon.githubmobile.ui.search.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.zeaon.githubmobile.R
import dev.zeaon.githubmobile.domain.model.RepositorySummary
import dev.zeaon.githubmobile.ui.core.component.UserAvatar
import dev.zeaon.githubmobile.ui.core.formatCompactCount
import dev.zeaon.githubmobile.ui.core.languageColor

/**
 * Repository result row, mirroring the GitHub mobile design:
 * owner header, bold name, description, stars + language.
 */
@Composable
fun RepositoryListItem(
    repository: RepositorySummary,
    modifier: Modifier = Modifier,
) {
    val subtle = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            UserAvatar(
                url = repository.ownerAvatarUrl,
                size = 20.dp,
                contentDescription = stringResource(R.string.a11y_owner_avatar),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = repository.ownerLogin,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
                color = subtle,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = repository.fullName.substringAfterLast('/'),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
        )
        val description = repository.description
        if (!description.isNullOrEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = description,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = StarYellow,
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = formatCompactCount(repository.stargazersCount),
                style = MaterialTheme.typography.bodySmall,
                color = subtle,
            )
            val language = repository.language
            if (!language.isNullOrEmpty()) {
                Spacer(Modifier.width(16.dp))
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(color = languageColor(language), shape = CircleShape),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = language,
                    style = MaterialTheme.typography.bodySmall,
                    color = subtle,
                )
            }
        }
    }
}

/** Star icon color used across result rows. */
val StarYellow = Color(0xFFE2B93B)