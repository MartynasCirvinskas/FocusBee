package com.focusbee.app

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.focusbee.app.about.AboutScreen
import com.focusbee.app.settings.SettingsScreen
import com.focusbee.app.timer.TimerScreen
import com.focusbee.app.ui.theme.FocusBeeTheme

@Composable
fun FocusBeeApp() {
    val navController = rememberNavController()
    FocusBeeTheme {
        NavHost(navController = navController, startDestination = "timer") {
            composable("timer") {
                TimerScreen(
                    onNavigateToSettings = { navController.navigate("settings") },
                    onNavigateToAbout = { navController.navigate("about") }
                )
            }
            composable("settings") {
                SettingsScreen(onBack = { navController.popBackStack() })
            }
            composable("about") {
                AboutScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
