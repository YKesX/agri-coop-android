package com.yagizhan.agricoop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.yagizhan.agricoop.di.ServiceLocator
import com.yagizhan.agricoop.ui.nav.AgriNavHost
import com.yagizhan.agricoop.ui.nav.DashboardRoute
import com.yagizhan.agricoop.ui.nav.SettingsRoute
import com.yagizhan.agricoop.ui.theme.AgriCoopTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settingsStore = ServiceLocator.settingsStore
            val backendUrlState = settingsStore.backendUrlFlow.collectAsState(initial = null)
            val themeModeState = settingsStore.themeModeFlow.collectAsState(initial = "system")

            val backendUrl = backendUrlState.value
            val themeMode = themeModeState.value

            AgriCoopTheme(themeMode = themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (backendUrl == null) {
                        // Loading initial settings state
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        val navController = rememberNavController()
                        // Route to settings directly if URL is not configured
                        val startDestination = if (backendUrl.isBlank()) SettingsRoute else DashboardRoute

                        AgriNavHost(
                            navController = navController,
                            startDestination = startDestination
                        )
                    }
                }
            }
        }
    }
}
