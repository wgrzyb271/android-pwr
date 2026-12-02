package pl.pwr.sensory.screens

import android.hardware.Sensor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import pl.pwr.sensory.ui.theme.Black
import pl.pwr.sensory.ui.theme.ColorX
import pl.pwr.sensory.ui.theme.ColorY
import pl.pwr.sensory.ui.theme.ColorZ
import pl.pwr.sensory.ui.theme.Gray
import pl.pwr.sensory.ui.theme.Orange
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private val directionNames = listOf(
    "north", "northeast", "east", "southeast",
    "south", "southwest", "west", "northwest"
)

@Composable
fun CompassScreen(onBack: () -> Unit) {
    val values = rememberSensorValues(Sensor.TYPE_MAGNETIC_FIELD)

    // smoothed heading, so the dial doesn't jitter on every sample
    var heading by remember { mutableFloatStateOf(0f) }
    var firstSample by remember { mutableStateOf(true) }
    LaunchedEffect(values) {
        if (values != null) {
            val target = headingFromMagnet(values[0], values[1])
            // first sample right away, then smoothly
            heading = if (firstSample) target else smooth(heading, target)
            firstSample = false
        }
    }

    SensorScreenLayout(
        title = "Compass",
        sensorName = "Sensor.TYPE_MAGNETIC_FIELD, µT",
        values = values,
        onBack = onBack
    ) { v ->
        Row {
            Text(
                "%03d°".format(heading.toInt()),
                style = MaterialTheme.typography.displayMedium,
                modifier = Modifier.alignByBaseline()
            )
            Text(
                directionNames[((heading + 22.5f) / 45f).toInt() % 8],
                style = MaterialTheme.typography.titleMedium,
                color = Gray,
                modifier = Modifier
                    .alignByBaseline()
                    .padding(start = 12.dp)
            )
        }
        Spacer(Modifier.height(8.dp))

        CompassDial(
            heading = heading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .aspectRatio(1f)
        )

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

// Heading in degrees (0 = north, 90 = east), computed only from the magnetometer for a phone lying flat.
// The phone's Y axis points to the top of the screen, the X axis to the right.
// Top of the phone facing north: the field is along +Y (x=0, y>0) -> atan2(0, y) = 0 degrees.
// Top of the phone facing east: north is on the left, so the field is along -X (x<0) -> atan2(-x, 0) = 90 degrees.
private fun headingFromMagnet(x: Float, y: Float): Float {
    val degrees = Math.toDegrees(atan2(-x, y).toDouble()).toFloat()
    return degrees.mod(360f) // -90 -> 270
}

// Moves the reading only 15% towards the new heading - the dial rotates smoothly.
private fun smooth(old: Float, target: Float): Float {
    // difference in -180..180, so going from 359 -> 0 doesn't spin all the way around
    var diff = target - old
    if (diff > 180) diff -= 360
    if (diff < -180) diff += 360
    return (old + diff * 0.15f).mod(360f)
}

@Composable
private fun CompassDial(heading: Float, modifier: Modifier) {
    val textMeasurer = rememberTextMeasurer()
    val letterStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Monospace)

    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2 - 14.dp.toPx() // room for the pointer above the dial

        drawCircle(Black, radius, center, style = Stroke(1.5.dp.toPx()))

        // the whole dial rotates by -heading, so "N" always points north
        rotate(-heading) {
            for (deg in 0 until 360 step 5) {
                // direction from the center to a point on the circle (0 degrees = top)
                val angle = Math.toRadians(deg - 90.0)
                val dir = Offset(cos(angle).toFloat(), sin(angle).toFloat())

                val length = when {
                    deg % 90 == 0 -> 22.dp.toPx()
                    deg % 30 == 0 -> 14.dp.toPx()
                    else -> 7.dp.toPx()
                }
                drawLine(
                    color = if (deg == 0) Orange else Black,
                    start = center + dir * radius,
                    end = center + dir * (radius - length),
                    strokeWidth = if (deg % 30 == 0) 2.dp.toPx() else 1.dp.toPx()
                )

                // letters N, E, S, W every 90 degrees
                if (deg % 90 == 0) {
                    val letter = listOf("N", "E", "S", "W")[deg / 90]
                    val layout = textMeasurer.measure(letter, letterStyle.copy(color = if (deg == 0) Orange else Black))
                    val pos = center + dir * (radius - 40.dp.toPx())
                    drawText(layout, topLeft = pos - Offset(layout.size.width / 2f, layout.size.height / 2f))
                }
            }
        }

        // fixed pointer at the top = the direction the phone is facing
        val top = center.y - radius
        val pointer = Path().apply {
            moveTo(center.x, top + 2.dp.toPx())
            lineTo(center.x - 8.dp.toPx(), top - 12.dp.toPx())
            lineTo(center.x + 8.dp.toPx(), top - 12.dp.toPx())
            close()
        }
        drawPath(pointer, Orange)

        val cross = 10.dp.toPx()
        drawLine(Black, Offset(center.x - cross, center.y), Offset(center.x + cross, center.y), 1.dp.toPx())
        drawLine(Black, Offset(center.x, center.y - cross), Offset(center.x, center.y + cross), 1.dp.toPx())
    }
}
