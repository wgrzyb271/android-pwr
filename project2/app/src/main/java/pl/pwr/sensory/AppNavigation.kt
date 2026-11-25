package pl.pwr.sensory

import androidx.compose.runtime.Composable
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
    val goBack: () -> Unit = { navController.popBackStack() }

    NavHost(navController = navController, startDestination = "start") {
        composable("start") {
            StartScreen(onStartClick = { navController.navigate("list") })
        }
        composable("list") {
            // route ekranu jest zapisana w liscie sensorow (SensorListScreen.kt)
            SensorListScreen(onOpen = { route -> navController.navigate(route) })
        }
        composable("accelerometer") { AccelerometerScreen(onBack = goBack) }
        composable("compass") { CompassScreen(onBack = goBack) }
        composable("light") { LightScreen(onBack = goBack) }
        composable("gyroscope") { GyroscopeScreen(onBack = goBack) }
    }
}
