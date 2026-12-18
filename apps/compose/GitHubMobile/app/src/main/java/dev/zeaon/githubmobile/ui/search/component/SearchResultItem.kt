package dev.zeaon.githubmobile.ui.search.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.zeaon.githubmobile.domain.model.SearchItem

/**
 * Renders one search result row of any category, mirroring the GitHub mobile
 * design per resource type.
 */
@Composable
fun SearchResultItem(
    item: SearchItem,
    modifier: Modifier = Modifier,
) {
    when (item) {
        is SearchItem.Repository -> RepositoryListItem(
            repository = item.summary,
            modifier = modifier,
        )

        is SearchItem.Code -> CodeListItem(
            item = item.summary,
            modifier = modifier,
        )

        is SearchItem.Issue -> IssueListItem(
            item = item.summary,
            modifier = modifier,
        )

        is SearchItem.Person -> PeopleListItem(
            person = item.summary,
            modifier = modifier,
        )

        is SearchItem.Organization -> OrganizationListItem(
            organization = item.summary,
            modifier = modifier,
        )
    }
}