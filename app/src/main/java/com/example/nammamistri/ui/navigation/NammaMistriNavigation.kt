package com.example.nammamistri.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nammamistri.ui.site.SiteDashboardScreen
import com.example.nammamistri.ui.site.SiteListScreen

object Routes {
    const val SITE_LIST = "sites"
    const val SITE_DASHBOARD = "dashboard/{siteId}"

    fun siteDashboard(siteId: Long) = "dashboard/$siteId"
}

@Composable
fun NammaMistriNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.SITE_LIST
    ) {
        composable(Routes.SITE_LIST) {
            SiteListScreen(
                onSiteClick = { siteId ->
                    navController.navigate(Routes.siteDashboard(siteId))
                }
            )
        }

        composable(
            route = Routes.SITE_DASHBOARD,
            arguments = listOf(navArgument("siteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val siteId = backStackEntry.arguments?.getLong("siteId") ?: return@composable
            SiteDashboardScreen(
                siteId = siteId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
