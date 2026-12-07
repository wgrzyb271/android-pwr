package pl.pwr.krokiwoda

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import pl.pwr.krokiwoda.screens.HistoryScreen
import pl.pwr.krokiwoda.screens.MenuScreen
import pl.pwr.krokiwoda.screens.SettingsScreen
import pl.pwr.krokiwoda.screens.StartScreen
import pl.pwr.krokiwoda.screens.StepsScreen
import pl.pwr.krokiwoda.screens.WaterScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val goBack: () -> Unit = { navController.popBackStack() }

    NavHost(navController = navController, startDestination = "start") {
        composable("start") { StartScreen(onStartClick = { navController.navigate("menu") }) }
        composable("menu") { MenuScreen(onOpen = { route -> navController.navigate(route) }) }
        composable("steps") { StepsScreen(onBack = goBack) }
        composable("water") { WaterScreen(onBack = goBack) }
        composable("history") { HistoryScreen(onBack = goBack) }
        composable("settings") { SettingsScreen(onBack = goBack) }
    }
}
