package pl.pwr.dioda.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// fixed colors (no dynamic color or dark mode), so the led always looks the same
private val ColorScheme = lightColorScheme(
    primary = Black,
    onPrimary = Background,
    secondary = Orange,
    onSecondary = Background,
    background = Background,
    onBackground = Black,
    surface = Background,
    onSurface = Black,
    onSurfaceVariant = Gray,
    outline = LightGray,
    outlineVariant = LightGray
)

private val Corner = RoundedCornerShape(8.dp)
private val AppShapes = Shapes(small = Corner, medium = Corner, large = Corner)

@Composable
fun DiodaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
