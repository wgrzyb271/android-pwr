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

    // dropUnlessResumed - a click only works while the screen is active
    // (without it a quick double "Back" went back two screens)
    NavHost(navController = navController, startDestination = "start") {
        composable("start") {
            StartScreen(onStartClick = dropUnlessResumed { navController.navigate("list") })
        }
        composable("list") {
            // each screen's route is stored in the sensor list (SensorListScreen.kt)
            // route check - a quick double click won't open two screens at once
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
