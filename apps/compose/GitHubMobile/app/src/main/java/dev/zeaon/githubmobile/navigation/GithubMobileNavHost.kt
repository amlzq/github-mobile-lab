package dev.zeaon.githubmobile.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import dev.zeaon.githubmobile.ui.copilot.CopilotScreen
import dev.zeaon.githubmobile.ui.explore.ExploreScreen
import dev.zeaon.githubmobile.ui.home.HomeScreen
import dev.zeaon.githubmobile.ui.inbox.InboxScreen
import dev.zeaon.githubmobile.ui.search.SearchResultsCategoryRoute
import dev.zeaon.githubmobile.ui.search.SearchRoute

/**
 * Application navigation graph.
 *
 * Starts in the Home tab and defines one nested graph per bottom-navigation
 * tab. The search pages belong to the Home branch, so the bottom navigation
 * bar stays visible while searching.
 */
@Composable
fun GithubMobileNavHost(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Route.HomeGraph,
        modifier = modifier,
    ) {
        navigation<Route.HomeGraph>(startDestination = Route.Home) {
            composable<Route.Home> {
                HomeScreen(onOpenSearch = { navController.navigate(Route.Search) })
            }
            composable<Route.Search> {
                SearchRoute(
                    onNavigateBack = { navController.popBackStack() },
                    onOpenCategory = { query, category ->
                        navController.navigate(Route.SearchResultsCategory(query, category))
                    },
                )
            }
            composable<Route.SearchResultsCategory> {
                SearchResultsCategoryRoute(
                    onNavigateBack = { navController.popBackStack() },
                )
            }
        }
        navigation<Route.InboxGraph>(startDestination = Route.Inbox) {
            composable<Route.Inbox> { InboxScreen() }
        }
        navigation<Route.ExploreGraph>(startDestination = Route.Explore) {
            composable<Route.Explore> { ExploreScreen() }
        }
        navigation<Route.CopilotGraph>(startDestination = Route.Copilot) {
            composable<Route.Copilot> { CopilotScreen() }
        }
    }
}