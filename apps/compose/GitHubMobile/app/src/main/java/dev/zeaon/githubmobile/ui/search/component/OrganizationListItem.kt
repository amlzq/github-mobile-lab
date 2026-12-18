package dev.zeaon.githubmobile.ui.search.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.zeaon.githubmobile.domain.model.OrganizationSummary
import dev.zeaon.githubmobile.ui.core.component.UserAvatar

/**
 * Organization result row: avatar, display name and login.
 */
@Composable
fun OrganizationListItem(
    organization: OrganizationSummary,
    modifier: Modifier = Modifier,
) {
    val subtle = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 12.dp),
    ) {
        UserAvatar(url = organization.avatarUrl, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = organization.displayName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = organization.login,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
                color = subtle,
            )
        }
    }
}