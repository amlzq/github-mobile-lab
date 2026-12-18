package dev.zeaon.githubmobile.ui.search.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.zeaon.githubmobile.domain.model.PersonSummary
import dev.zeaon.githubmobile.ui.core.component.UserAvatar

/**
 * People result row: avatar, display name, login and bio.
 */
@Composable
fun PeopleListItem(
    person: PersonSummary,
    modifier: Modifier = Modifier,
) {
    val subtle = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 12.dp),
    ) {
        UserAvatar(url = person.avatarUrl, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = person.displayName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = person.login,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
                color = subtle,
            )
            val bio = person.bio
            if (!bio.isNullOrEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = bio,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}