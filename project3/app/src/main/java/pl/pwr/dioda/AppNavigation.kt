package pl.pwr.dioda

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.dropUnlessResumed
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

    // dropUnlessResumed - klikniecie dziala tylko, gdy ekran jest aktywny
    // (bez tego szybkie podwojne "Wroc" cofalo o dwa ekrany)
    NavHost(navController = navController, startDestination = "start") {
        composable("start") {
            StartScreen(onStartClick = dropUnlessResumed { navController.navigate("menu") })
        }
        composable("menu") {
            // route kazdego ekranu jest zapisana w liscie menuEntries (MenuScreen.kt)
            // sprawdzenie trasy - szybkie podwojne klikniecie nie otworzy dwoch ekranow naraz
            MenuScreen(onOpen = { route ->
                if (navController.currentDestination?.route == "menu") navController.navigate(route)
            })
        }
        composable("connection") {
            ConnectionScreen(onBack = dropUnlessResumed { navController.popBackStack() })
        }
        composable("remote") {
            RemoteScreen(onBack = dropUnlessResumed { navController.popBackStack() })
        }
        composable("lamp") {
            LampScreen(onBack = dropUnlessResumed { navController.popBackStack() })
        }
        composable("history") {
            HistoryScreen(onBack = dropUnlessResumed { navController.popBackStack() })
        }
    }
}
