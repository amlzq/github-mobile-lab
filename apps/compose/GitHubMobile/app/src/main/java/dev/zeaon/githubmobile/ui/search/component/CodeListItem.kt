package dev.zeaon.githubmobile.ui.search.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.zeaon.githubmobile.domain.model.CodeSummary
import dev.zeaon.githubmobile.domain.model.CodeTextMatch
import dev.zeaon.githubmobile.ui.core.component.UserAvatar

/**
 * Code result card, mirroring the GitHub mobile design: owner/repo header,
 * file name, and a bordered snippet box with language pill and highlighted
 * query matches.
 */
@Composable
fun CodeListItem(
    item: CodeSummary,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            UserAvatar(url = item.ownerAvatarUrl, size = 18.dp)
            Spacer(Modifier.width(6.dp))
            Text(
                text = item.repoFullName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = item.fileName,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(8.dp),
                )
                .padding(10.dp),
        ) {
            val language = item.language
            if (!language.isNullOrEmpty()) {
                Row(
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = RoundedCornerShape(10.dp),
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                color = MaterialTheme.colorScheme.outline,
                                shape = CircleShape,
                            ),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = language,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            item.textMatches.take(2).forEach { match ->
                Spacer(Modifier.height(8.dp))
                CodeFragment(match = match)
            }
        }
    }
}

/**
 * Monospace snippet with a yellow highlight on matched segments.
 */
@Composable
private fun CodeFragment(match: CodeTextMatch) {
    val baseStyle = MaterialTheme.typography.bodySmall.copy(
        fontFamily = FontFamily.Monospace,
        fontSize = 12.sp,
        lineHeight = 17.sp,
    )
    val annotated = buildAnnotatedString {
        match.segments.forEach { segment ->
            val start = length
            append(segment.text)
            if (segment.highlighted) {
                addStyle(
                    style = SpanStyle(background = HighlightYellow),
                    start = start,
                    end = length,
                )
            }
        }
    }
    Text(
        text = annotated,
        style = baseStyle,
        maxLines = 8,
        overflow = TextOverflow.Ellipsis,
    )
}

private val HighlightYellow = Color(0xFFFFF1A6)