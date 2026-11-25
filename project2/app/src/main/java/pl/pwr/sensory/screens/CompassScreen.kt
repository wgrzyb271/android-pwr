package pl.pwr.sensory.screens

import android.hardware.Sensor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.pwr.sensory.sensors.hasSensor
import pl.pwr.sensory.sensors.rememberSensorValues
import pl.pwr.sensory.ui.theme.AxisX
import pl.pwr.sensory.ui.theme.AxisY
import pl.pwr.sensory.ui.theme.AxisZ
import pl.pwr.sensory.ui.theme.Ink
import pl.pwr.sensory.ui.theme.InkMuted
import pl.pwr.sensory.ui.theme.Signal
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun CompassScreen(onBack: () -> Unit) {
    val values = rememberSensorValues(Sensor.TYPE_MAGNETIC_FIELD)
    val available = hasSensor(LocalContext.current, Sensor.TYPE_MAGNETIC_FIELD)

    // wygladzony kierunek, zeby tarcza nie drgala przy kazdej probce
    var heading by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(values) {
        if (values != null) {
            val target = headingFromMagnet(values[0], values[1])
            // roznica w zakresie -180..180, zeby przy przejsciu 359 -> 0 nie krecilo sie dookola
            val diff = ((target - heading + 540f) % 360f) - 180f
            heading = (heading + diff * 0.15f + 360f) % 360f
        }
    }

    SensorScreenLayout(
        number = "02 / 04",
        title = "Kompas",
        sensorName = "Sensor.TYPE_MAGNETIC_FIELD · µT",
        onBack = onBack
    ) {
        if (values == null) {
            NoDataMessage(hasSensor = available)
            return@SensorScreenLayout
        }

        Row(verticalAlignment = Alignment.Bottom) {
            Text("%03d°".format(heading.toInt()), style = MaterialTheme.typography.displayMedium)
            Text(
                directionName(heading),
                style = MaterialTheme.typography.titleMedium,
                color = InkMuted,
                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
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
        ReadoutRow("POLE X", values[0], "µT", AxisX)
        ReadoutRow("POLE Y", values[1], "µT", AxisY)
        ReadoutRow("POLE Z", values[2], "µT", AxisZ)
        val strength = sqrt(values[0] * values[0] + values[1] * values[1] + values[2] * values[2])
        ReadoutRow("SIŁA POLA", strength, "µT")
        Spacer(Modifier.height(4.dp))
        Text(
            "Działa poprawnie, gdy telefon leży płasko. Głośnik albo magnes obok zaburza odczyt.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted
        )
    }
}

/**
 * Kierunek (0 = polnoc) liczony tylko z magnetometru, dla telefonu lezacego plasko.
 * Os Y telefonu to gora ekranu, os X to prawa strona.
 */
fun headingFromMagnet(x: Float, y: Float): Float {
    val degrees = Math.toDegrees(atan2(-x, y).toDouble()).toFloat()
    return (degrees + 360f) % 360f
}

fun directionName(heading: Float): String {
    val names = listOf(
        "północ", "pn.-wsch.", "wschód", "pd.-wsch.",
        "południe", "pd.-zach.", "zachód", "pn.-zach."
    )
    val index = ((heading + 22.5f) / 45f).toInt() % 8
    return names[index]
}

@Composable
private fun CompassDial(heading: Float, modifier: Modifier) {
    val textMeasurer = rememberTextMeasurer()
    val letterStyle = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
    val numberStyle = TextStyle(fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = InkMuted)

    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2 - 14.dp.toPx() // miejsce na wskazowke nad tarcza
        val c = center

        drawCircle(Ink, radius, c, style = Stroke(1.5.dp.toPx()))

        // cala tarcza obraca sie o -heading, wiec "N" zawsze wskazuje polnoc
        rotate(-heading, c) {
            for (deg in 0 until 360 step 5) {
                val length = when {
                    deg % 90 == 0 -> 22.dp.toPx()
                    deg % 30 == 0 -> 14.dp.toPx()
                    else -> 7.dp.toPx()
                }
                val angle = Math.toRadians(deg.toDouble() - 90)
                val outer = Offset(c.x + radius * cos(angle).toFloat(), c.y + radius * sin(angle).toFloat())
                val inner = Offset(
                    c.x + (radius - length) * cos(angle).toFloat(),
                    c.y + (radius - length) * sin(angle).toFloat()
                )
                drawLine(
                    color = if (deg == 0) Signal else Ink,
                    start = outer,
                    end = inner,
                    strokeWidth = if (deg % 30 == 0) 2.dp.toPx() else 1.dp.toPx()
                )

                if (deg % 30 == 0) {
                    val text = when (deg) {
                        0 -> "N"
                        90 -> "E"
                        180 -> "S"
                        270 -> "W"
                        else -> deg.toString()
                    }
                    val style = if (deg % 90 == 0) {
                        letterStyle.copy(color = if (deg == 0) Signal else Ink)
                    } else {
                        numberStyle
                    }
                    val layout = textMeasurer.measure(text, style)
                    val textRadius = radius - 40.dp.toPx()
                    val pos = Offset(
                        c.x + textRadius * cos(angle).toFloat() - layout.size.width / 2,
                        c.y + textRadius * sin(angle).toFloat() - layout.size.height / 2
                    )
                    drawText(layout, topLeft = pos)
                }
            }
        }

        // stala wskazowka na gorze = kierunek, w ktory patrzy telefon
        val pointer = Path().apply {
            moveTo(c.x, c.y - radius + 2.dp.toPx())
            lineTo(c.x - 8.dp.toPx(), c.y - radius - 12.dp.toPx())
            lineTo(c.x + 8.dp.toPx(), c.y - radius - 12.dp.toPx())
            close()
        }
        drawPath(pointer, Signal)

        // krzyzyk na srodku
        val cross = 10.dp.toPx()
        drawLine(Ink, Offset(c.x - cross, c.y), Offset(c.x + cross, c.y), 1.dp.toPx())
        drawLine(Ink, Offset(c.x, c.y - cross), Offset(c.x, c.y + cross), 1.dp.toPx())
    }
}
