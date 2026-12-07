package pl.pwr.dioda

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import pl.pwr.dioda.screens.ConnectionScreen
import pl.pwr.dioda.screens.HistoryScreen
import pl.pwr.dioda.screens.LampScreen
import pl.pwr.dioda.screens.MenuScreen
import pl.pwr.dioda.screens.RemoteScreen
import pl.pwr.dioda.screens.StartScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backToMenu: () -> Unit = { navController.popBackStack("menu", inclusive = false) }

    NavHost(navController = navController, startDestination = "start") {
        composable("start") {
            StartScreen {
                navController.navigate("menu") { launchSingleTop = true }
            }
        }
        composable("menu") {
            MenuScreen { route ->
                if (navController.currentDestination?.route == "menu") {
                    navController.navigate(route)
                }
            }
        }
        composable("connection") { ConnectionScreen(onBack = backToMenu) }
        composable("remote") { RemoteScreen(onBack = backToMenu) }
        composable("lamp") { LampScreen(onBack = backToMenu) }
        composable("history") { HistoryScreen(onBack = backToMenu) }
    }
}
