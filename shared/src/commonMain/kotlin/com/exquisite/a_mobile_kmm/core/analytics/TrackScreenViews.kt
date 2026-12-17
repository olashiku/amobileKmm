package com.exquisite.a_mobile_kmm.core.analytics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import org.koin.compose.koinInject

/**
 * Automatically records a screen view whenever [navController] changes destination.
 * Place once next to each NavHost (Auth, Customer dashboard, Employee dashboard).
 */
@Composable
fun TrackScreenViews(navController: NavHostController) {
    val tracker: AnalyticsTracker = koinInject()
    LaunchedEffect(navController) {
        navController.currentBackStackEntryFlow.collect { entry ->
            val route = entry.destination.route ?: return@collect
            tracker.screen(screenNameFromRoute(route))
        }
    }
}

/**
 * Type-safe routes look like `com.exquisite...nav.ProductDetails/{id}?tab={tab}`.
 * We keep just `ProductDetails` so screens group cleanly and no IDs/PII leak into names.
 */
internal fun screenNameFromRoute(route: String): String =
    route.substringBefore('/')
        .substringBefore('?')
        .substringAfterLast('.')
        .ifBlank { route }
