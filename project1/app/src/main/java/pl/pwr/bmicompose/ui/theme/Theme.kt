package pl.pwr.bmicompose.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF00696E),
    secondary = Color(0xFF4A6365),
    tertiary = Color(0xFF4F5F7D),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF80D4DA),
    secondary = Color(0xFFB1CBCE),
    tertiary = Color(0xFFB7C7EA),
)

@Composable
fun BmiComposeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
