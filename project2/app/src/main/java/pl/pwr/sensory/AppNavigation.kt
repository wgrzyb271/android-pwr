package pl.pwr.sensory

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import pl.pwr.sensory.screens.*

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val onBack: () -> Unit = { navController.popBackStack() }

    NavHost(navController = navController, startDestination = "start") {
        composable("start") {
            StartScreen(onStartClick = { navController.navigate("list") })
        }
        composable("list") {
            SensorListScreen(onOpen = { route -> navController.navigate(route) })
        }
        composable("accelerometer") { AccelerometerScreen(onBack) }
        composable("compass") { CompassScreen(onBack) }
        composable("light") { LightScreen(onBack) }
        composable("gyroscope") { GyroscopeScreen(onBack) }
    }
}
