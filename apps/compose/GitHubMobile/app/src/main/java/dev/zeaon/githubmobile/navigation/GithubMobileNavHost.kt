package dev.zeaon.githubmobile.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.zeaon.githubmobile.ui.search.SearchResultsCategoryRoute
import dev.zeaon.githubmobile.ui.search.SearchRoute

/**
 * Application navigation graph.
 *
 * Starts at the search page; the category results page is pushed on top.
 */
@Composable
fun GithubMobileNavHost(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Route.Search,
    ) {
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
}