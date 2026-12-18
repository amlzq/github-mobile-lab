package dev.zeaon.githubmobile.ui.search

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CallMerge
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector
import dev.zeaon.githubmobile.domain.model.SearchCategory

/**
 * Icon per search category.
 *
 * Kept in the UI layer so [SearchCategory] stays free of Compose types.
 */
val SearchCategory.icon: ImageVector
    get() = when (this) {
        SearchCategory.Code -> Icons.Outlined.Code
        SearchCategory.Repositories -> Icons.AutoMirrored.Outlined.MenuBook
        SearchCategory.Issues -> Icons.Outlined.BugReport
        SearchCategory.PullRequests -> Icons.AutoMirrored.Outlined.CallMerge
        SearchCategory.People -> Icons.Outlined.Person
        SearchCategory.Organizations -> Icons.Outlined.Groups
        SearchCategory.JumpTo -> Icons.Outlined.NorthEast
    }