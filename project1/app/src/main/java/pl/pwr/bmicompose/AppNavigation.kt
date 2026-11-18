package pl.pwr.bmicompose

import android.net.Uri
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

/** Nazwy tras (ekranów) używane przez NavController. */
object Routes {
    const val START = "start"
    const val FORM = "form"
    const val RESULT = "result/{name}/{height}/{weight}"
    const val TIPS = "tips/{name}/{bmi}"

    // Funkcje budujące trasę z konkretnymi wartościami argumentów
    // (Uri.encode – żeby znaki typu "/" lub spacja w imieniu nie psuły trasy)
    fun result(name: String, height: Int, weight: Int) = "result/${Uri.encode(name)}/$height/$weight"
    fun tips(name: String, bmi: Float) = "tips/${Uri.encode(name)}/$bmi"
}

/**
 * Graf nawigacji: Start -> Formularz -> Wynik -> Porady.
 * Dane pomiędzy ekranami są przekazywane jako argumenty trasy (navArgument).
 */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.START) {

        // Ekran 1 – ekran startowy (autor + tytuł projektu)
        composable(Routes.START) {
            StartScreen(onStartClick = { navController.navigate(Routes.FORM) })
        }

        // Ekran 2 – formularz: imię, wzrost, waga
        composable(Routes.FORM) {
            FormScreen(
                onCalculate = { name, height, weight ->
                    // przekazanie danych do ekranu wyniku
                    navController.navigate(Routes.result(name, height, weight))
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Ekran 3 – wynik: odbiera imię, wzrost i wagę
        composable(
            route = Routes.RESULT,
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
                onShowTips = { bmi -> navController.navigate(Routes.tips(name, bmi)) },
                onBack = { navController.popBackStack() }
            )
        }

        // Ekran 4 – porady: odbiera imię i obliczone BMI
        composable(
            route = Routes.TIPS,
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
                    // powrót do ekranu startowego z wyczyszczeniem stosu
                    navController.popBackStack(Routes.START, inclusive = false)
                }
            )
        }
    }
}
