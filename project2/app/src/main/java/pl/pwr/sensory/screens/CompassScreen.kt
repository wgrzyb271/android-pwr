package pl.pwr.sensory.screens

import android.hardware.Sensor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.pwr.sensory.sensors.rememberSensorValues
import pl.pwr.sensory.ui.theme.*
import kotlin.math.*

private val directionNames = listOf("north", "northeast", "east", "southeast", "south", "southwest", "west", "northwest")

@Composable
fun CompassScreen(onBack: () -> Unit) {
    val values = rememberSensorValues(Sensor.TYPE_MAGNETIC_FIELD)

    SensorScreenLayout("Compass", "Sensor.TYPE_MAGNETIC_FIELD, µT", values, onBack) { v ->
        var lastHeading by remember { mutableStateOf<Float?>(null) }
        LaunchedEffect(v) {
            val target = Math.toDegrees(atan2(-v[0], v[1]).toDouble()).toFloat().mod(360f)
            val previous = lastHeading
            lastHeading = if (previous == null) target else {
                // take the shorter turn across north and move 15% to reduce jitter
                var turn = target - previous
                if (turn > 180f) turn -= 360f
                if (turn < -180f) turn += 360f
                (previous + turn * 0.15f).mod(360f)
            }
        }
        val heading = lastHeading ?: 0f
        val directionIndex = ((heading + 22.5f) / 45f).toInt() % directionNames.size
        Row {
            Text("%03d°".format(heading.toInt()), Modifier.alignByBaseline(), style = MaterialTheme.typography.displayMedium)
            Text(
                directionNames[directionIndex],
                style = MaterialTheme.typography.titleMedium,
                color = Gray,
                modifier = Modifier.alignByBaseline().padding(start = 12.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        CompassDial(heading)
        Spacer(Modifier.height(16.dp))
        ReadoutRow("Field X", v[0], "µT", ColorX)
        ReadoutRow("Field Y", v[1], "µT", ColorY)
        ReadoutRow("Field Z", v[2], "µT", ColorZ)
        HorizontalDivider()
        ReadoutRow("Field strength", sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]), "µT")
        Spacer(Modifier.height(12.dp))
        HintText("Shows magnetic north and only works well when the phone lies flat. A speaker or magnet nearby disturbs the reading.")
    }
}

@Composable
private fun CompassDial(heading: Float) {
    val textMeasurer = rememberTextMeasurer()
    val letterStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Monospace)

    Canvas(Modifier.fillMaxWidth().padding(horizontal = 16.dp).aspectRatio(1f)) {
        val radius = size.minDimension / 2 - 14.dp.toPx()
        drawCircle(Black, radius, center, style = Stroke(1.5.dp.toPx()))

        // the whole dial rotates by -heading, so "N" always points north
        rotate(-heading) {
            for (deg in 0 until 360 step 5) {
                val angle = Math.toRadians(deg - 90.0)
                val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                val color = if (deg == 0) Orange else Black

                val length = when {
                    deg % 90 == 0 -> 22.dp.toPx()
                    deg % 30 == 0 -> 14.dp.toPx()
                    else -> 7.dp.toPx()
                }
                val start = center + direction * radius
                val end = center + direction * (radius - length)
                val width = if (deg % 30 == 0) 2.dp.toPx() else 1.dp.toPx()
                drawLine(color, start, end, width)

                if (deg % 90 == 0) {
                    val letter = "NESW"[deg / 90].toString()
                    val layout = textMeasurer.measure(letter, letterStyle.copy(color = color))
                    val pos = center + direction * (radius - 40.dp.toPx())
                    drawText(layout, topLeft = pos - Offset(layout.size.width / 2f, layout.size.height / 2f))
                }
            }
        }

        val top = center.y - radius
        val pointer = Path().apply {
            moveTo(center.x, top + 2.dp.toPx())
            lineTo(center.x - 8.dp.toPx(), top - 12.dp.toPx())
            lineTo(center.x + 8.dp.toPx(), top - 12.dp.toPx())
            close()
        }
        drawPath(pointer, Orange)

        val crossX = Offset(10.dp.toPx(), 0f)
        val crossY = Offset(0f, 10.dp.toPx())
        drawLine(Black, center - crossX, center + crossX, 1.dp.toPx())
        drawLine(Black, center - crossY, center + crossY, 1.dp.toPx())
    }
}
