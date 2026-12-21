package dev.zeaon.githubmobile.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.zeaon.githubmobile.R
import dev.zeaon.githubmobile.navigation.GithubMobileNavHost
import dev.zeaon.githubmobile.navigation.Route

/**
 * Bottom-navigation tabs of the app shell.
 *
 * Each tab is backed by a navigation graph so it keeps its own back stack,
 * mirroring the Flutter `AppShell` destinations.
 */
enum class AppTab(
    @StringRes val labelRes: Int,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val graphRoute: Route,
) {
    Home(
        labelRes = R.string.tab_home,
        icon = Icons.Outlined.Home,
        selectedIcon = Icons.Filled.Home,
        graphRoute = Route.HomeGraph,
    ),
    Inbox(
        labelRes = R.string.tab_inbox,
        icon = Icons.Outlined.Inbox,
        selectedIcon = Icons.Filled.Inbox,
        graphRoute = Route.InboxGraph,
    ),
    Explore(
        labelRes = R.string.tab_explore,
        icon = Icons.Outlined.Explore,
        selectedIcon = Icons.Filled.Explore,
        graphRoute = Route.ExploreGraph,
    ),
    Copilot(
        labelRes = R.string.tab_copilot,
        icon = Icons.Outlined.AutoAwesome,
        selectedIcon = Icons.Filled.AutoAwesome,
        graphRoute = Route.CopilotGraph,
    ),
}

/**
 * Root shell of the app: hosts the tab page content and the bottom
 * navigation bar with four items (Home / Inbox / Explore / Copilot).
 *
 * Each tab owns a navigation graph visited through saveState/restoreState, so
 * switching tabs preserves their navigation stacks independently. Tapping the
 * already-selected tab returns that branch to its root.
 */
@Composable
fun AppShell(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        modifier = modifier,
        bottomBar = {
            AppNavigationBar(
                currentDestination = currentDestination,
                onTabClick = { tab ->
                    if (currentDestination.isInTab(tab)) {
                        // Re-tapping the selected tab pops its branch to root.
                        navController.popBackStack(tab.graphRoute, inclusive = false)
                    } else {
                        navController.navigate(tab.graphRoute) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        GithubMobileNavHost(
            navController = navController,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        )
    }
}

@Composable
private fun AppNavigationBar(
    currentDestination: NavDestination?,
    onTabClick: (AppTab) -> Unit,
) {
    NavigationBar {
        AppTab.entries.forEach { tab ->
            val selected = currentDestination.isInTab(tab)
            NavigationBarItem(
                selected = selected,
                onClick = { onTabClick(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.icon,
                        contentDescription = null,
                    )
                },
                label = { Text(stringResource(tab.labelRes)) },
            )
        }
    }
}

/** True when [this] destination lives anywhere inside [tab]'s graph. */
private fun NavDestination?.isInTab(tab: AppTab): Boolean =
    this?.hierarchy?.any { it.hasRoute(tab.graphRoute::class) } == true