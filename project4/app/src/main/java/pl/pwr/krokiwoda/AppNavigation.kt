package pl.pwr.krokiwoda

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.dropUnlessResumed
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

    // dropUnlessResumed - a click only works while the screen is active
    // (without it a quick double "Back" went back two screens)
    NavHost(navController = navController, startDestination = "start") {
        composable("start") {
            StartScreen(onStartClick = dropUnlessResumed { navController.navigate("menu") })
        }
        composable("menu") {
            // each screen's route is stored in the menuEntries list (MenuScreen.kt)
            // route check - a quick double click won't open two screens at once
            MenuScreen(onOpen = { route ->
                if (navController.currentDestination?.route == "menu") navController.navigate(route)
            })
        }
        composable("steps") {
            StepsScreen(onBack = dropUnlessResumed { navController.popBackStack() })
        }
        composable("water") {
            WaterScreen(onBack = dropUnlessResumed { navController.popBackStack() })
        }
        composable("history") {
            HistoryScreen(onBack = dropUnlessResumed { navController.popBackStack() })
        }
        composable("settings") {
            SettingsScreen(onBack = dropUnlessResumed { navController.popBackStack() })
        }
    }
}
