package com.yagizhan.agricoop.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.yagizhan.agricoop.ui.screens.dashboard.DashboardScreen
import com.yagizhan.agricoop.ui.screens.settings.SettingsScreen
import kotlinx.serialization.Serializable

@Serializable
object DashboardRoute

@Serializable
object SettingsRoute

@Composable
fun AgriNavHost(
    navController: NavHostController,
    startDestination: Any,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable<DashboardRoute> {
            DashboardScreen(
                onNavigateToSettings = {
                    navController.navigate(SettingsRoute)
                }
            )
        }
        composable<SettingsRoute> {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
