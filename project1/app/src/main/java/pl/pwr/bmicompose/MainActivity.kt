package pl.pwr.bmicompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import pl.pwr.bmicompose.ui.theme.BmiComposeTheme

/**
 * Jedyna aktywność aplikacji. Cały interfejs jest zbudowany w Jetpack Compose,
 * a przełączanie ekranów obsługuje NavHost (plik AppNavigation.kt).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BmiComposeTheme {
                AppNavigation()
            }
        }
    }
}
