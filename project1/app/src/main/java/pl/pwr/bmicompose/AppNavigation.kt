package pl.pwr.bmicompose

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import pl.pwr.bmicompose.screens.FormScreen
import pl.pwr.bmicompose.screens.ResultScreen
import pl.pwr.bmicompose.screens.StartScreen
import pl.pwr.bmicompose.screens.TipsScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "start") {
        composable("start") {
            StartScreen(onStartClick = { navController.navigate("form") })
        }

        composable("form") {
            FormScreen(
                onCalculate = { name, height, weight ->
                    // pass the form data to the result screen
                    navController.navigate("result/$name/$height/$weight")
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "result/{name}/{height}/{weight}",
            arguments = listOf(
                navArgument("name") { type = NavType.StringType },
                navArgument("height") { type = NavType.IntType },
                navArgument("weight") { type = NavType.IntType },
            )
        ) { backStackEntry ->
            val args = backStackEntry.arguments
            val name = args?.getString("name") ?: ""
            val height = args?.getInt("height") ?: 0
            val weight = args?.getInt("weight") ?: 0

            ResultScreen(
                name = name,
                heightCm = height,
                weightKg = weight,
                onShowTips = { bmi -> navController.navigate("tips/$name/$bmi") },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "tips/{name}/{bmi}",
            arguments = listOf(
                navArgument("name") { type = NavType.StringType },
                navArgument("bmi") { type = NavType.FloatType },
            )
        ) { backStackEntry ->
            val name = backStackEntry.arguments?.getString("name") ?: ""
            val bmi = backStackEntry.arguments?.getFloat("bmi") ?: 0f

            TipsScreen(
                name = name,
                bmi = bmi,
                onBack = { navController.popBackStack() },
                onHome = {
                    navController.popBackStack("start", inclusive = false)
                }
            )
        }
    }
}
