package pl.pwr.sensory.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// bez dynamic color i bez trybu ciemnego - ma wygladac jak przyrzad pomiarowy na papierze
private val ColorScheme = lightColorScheme(
    primary = Black,
    onPrimary = Beige,
    secondary = Orange,
    onSecondary = Beige,
    background = Beige,
    onBackground = Black,
    surface = Beige,
    onSurface = Black,
    onSurfaceVariant = Gray,
    outline = LightGray,
    outlineVariant = LightGray
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(2.dp),
    large = RoundedCornerShape(2.dp)
)

@Composable
fun SensoryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
