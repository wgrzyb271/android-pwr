package pl.pwr.sensory

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import pl.pwr.sensory.screens.AccelerometerScreen
import pl.pwr.sensory.screens.CompassScreen
import pl.pwr.sensory.screens.GyroscopeScreen
import pl.pwr.sensory.screens.LightScreen
import pl.pwr.sensory.screens.SensorListScreen
import pl.pwr.sensory.screens.StartScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // dropUnlessResumed - klikniecie dziala tylko, gdy ekran jest aktywny
    // (bez tego szybkie podwojne "Wroc" cofalo o dwa ekrany)
    NavHost(navController = navController, startDestination = "start") {
        composable("start") {
            StartScreen(onStartClick = dropUnlessResumed { navController.navigate("list") })
        }
        composable("list") {
            // route kazdego ekranu jest zapisana w liscie sensorow (SensorListScreen.kt)
            // sprawdzenie trasy - szybkie podwojne klikniecie nie otworzy dwoch ekranow naraz
            SensorListScreen(onOpen = { route ->
                if (navController.currentDestination?.route == "list") navController.navigate(route)
            })
        }
        composable("accelerometer") {
            AccelerometerScreen(onBack = dropUnlessResumed { navController.popBackStack() })
        }
        composable("compass") {
            CompassScreen(onBack = dropUnlessResumed { navController.popBackStack() })
        }
        composable("light") {
            LightScreen(onBack = dropUnlessResumed { navController.popBackStack() })
        }
        composable("gyroscope") {
            GyroscopeScreen(onBack = dropUnlessResumed { navController.popBackStack() })
        }
    }
}
