package dev.zeaon.githubmobile.ui.search.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.zeaon.githubmobile.R
import dev.zeaon.githubmobile.core.error.asString
import dev.zeaon.githubmobile.domain.model.SearchCategory
import dev.zeaon.githubmobile.domain.model.SearchOutcome
import dev.zeaon.githubmobile.ui.core.formatCompactCount
import dev.zeaon.githubmobile.ui.search.SearchSectionState

/**
 * A single category block on the combined results page: title, up to three
 * result rows and a `See N more X` footer linking to the full list.
 *
 * @param onSeeMore opens the full result list for this category
 */
@Composable
fun SearchSection(
    category: SearchCategory,
    state: SearchSectionState,
    onRetry: () -> Unit,
    onSeeMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        SearchSectionState.Loading -> SectionLoading(modifier)

        // Empty sections are hidden entirely, like on GitHub mobile.
        SearchSectionState.Empty -> Unit

        is SearchSectionState.Error -> SectionError(
            noun = category.moreNoun,
            message = state.message.asString(),
            onRetry = onRetry,
            modifier = modifier,
        )

        is SearchSectionState.Success -> SectionSuccess(
            category = category,
            outcome = state.outcome,
            onSeeMore = onSeeMore,
            modifier = modifier,
        )
    }
}

@Composable
private fun SectionLoading(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(22.dp),
            strokeWidth = 2.dp,
        )
    }
}

@Composable
private fun SectionError(
    noun: String,
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(all = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onRetry) {
            Text(stringResource(R.string.search_retry))
        }
    }
}

@Composable
private fun SectionSuccess(
    category: SearchCategory,
    outcome: SearchOutcome,
    onSeeMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = category.label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp),
        )
        outcome.items.forEach { item ->
            SearchResultItem(item = item)
        }
        if (outcome.totalCount > outcome.items.size) {
            SeeMoreFooter(
                label = stringResource(
                    R.string.search_see_more,
                    formatCompactCount(outcome.totalCount - outcome.items.size),
                    category.moreNoun,
                ),
                onClick = onSeeMore,
            )
        }
    }
}

@Composable
private fun SeeMoreFooter(
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}