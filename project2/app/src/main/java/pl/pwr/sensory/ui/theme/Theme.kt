package pl.pwr.sensory.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// celowo bez dynamic color i bez trybu ciemnego - aplikacja ma wygladac jak przyrzad pomiarowy
private val ColorScheme = lightColorScheme(
    primary = Ink,
    onPrimary = Paper,
    secondary = Signal,
    onSecondary = Paper,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    onSurfaceVariant = InkMuted,
    outline = Rule,
    outlineVariant = Rule
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(2.dp),
    large = RoundedCornerShape(4.dp)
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
