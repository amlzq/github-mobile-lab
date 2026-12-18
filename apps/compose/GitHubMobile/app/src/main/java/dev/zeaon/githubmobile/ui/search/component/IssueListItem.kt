package dev.zeaon.githubmobile.ui.search.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CallMerge
import androidx.compose.material.icons.automirrored.outlined.Comment
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.zeaon.githubmobile.domain.model.IssueLabel
import dev.zeaon.githubmobile.domain.model.IssueSummary
import dev.zeaon.githubmobile.ui.core.colorFromHex
import dev.zeaon.githubmobile.ui.core.contrastOn
import dev.zeaon.githubmobile.ui.core.timeAgo

/**
 * Issue / Pull Request result row: state icon, `owner/repo #n` header with
 * relative time, title, label chips and a comment count chip.
 */
@Composable
fun IssueListItem(
    item: IssueSummary,
    modifier: Modifier = Modifier,
) {
    val subtle = MaterialTheme.colorScheme.onSurfaceVariant
    val repository = item.repoFullName

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 12.dp),
    ) {
        Icon(
            imageVector = if (item.isPullRequest) {
                Icons.AutoMirrored.Outlined.CallMerge
            } else {
                Icons.Filled.Circle
            },
            contentDescription = null,
            modifier = Modifier
                .padding(top = 3.dp)
                .size(if (item.isPullRequest) 18.dp else 10.dp),
            tint = stateColor(item),
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (repository.isNullOrEmpty()) {
                        "#${item.number}"
                    } else {
                        "$repository #${item.number}"
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = subtle,
                    modifier = Modifier.weight(1f, fill = false),
                )
                val createdAt = item.createdAt
                if (createdAt != null) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = timeAgo(createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = subtle,
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.title,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge,
            )
            if (item.labels.isNotEmpty() || item.commentsCount > 0) {
                Spacer(Modifier.height(6.dp))
                LabelAndCommentChips(item = item)
            }
        }
    }
}

/**
 * Label chips plus the comment count chip.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LabelAndCommentChips(item: IssueSummary) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        item.labels.forEach { label -> LabelChip(label = label) }
        if (item.commentsCount > 0) {
            CommentChip(count = item.commentsCount)
        }
    }
}

@Composable
private fun LabelChip(label: IssueLabel) {
    val background = colorFromHex(label.colorHex)
    Text(
        text = label.name,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = contrastOn(background),
        modifier = Modifier
            .background(color = background, shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Composable
private fun CommentChip(count: Int) {
    val subtle = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.Comment,
            contentDescription = null,
            modifier = Modifier.size(13.dp),
            tint = subtle,
        )
        Spacer(Modifier.width(4.dp))
        Text(text = "$count", style = MaterialTheme.typography.labelSmall)
    }
}

/**
 * State color: open issues are green, closed pull requests red and closed
 * issues purple, mirroring GitHub.
 */
private fun stateColor(item: IssueSummary): Color = when {
    item.state == "open" -> OpenGreen
    item.isPullRequest -> ClosedPullRed
    else -> ClosedIssuePurple
}

private val OpenGreen = Color(0xFF1A7F37)
private val ClosedPullRed = Color(0xFFCF222E)
private val ClosedIssuePurple = Color(0xFF8250DF)