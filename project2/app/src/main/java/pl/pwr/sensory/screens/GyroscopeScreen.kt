package pl.pwr.sensory.screens

import android.hardware.Sensor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pl.pwr.sensory.sensors.rememberSensorValues
import pl.pwr.sensory.ui.theme.*
import kotlin.math.abs

private const val MAX_SPEED = 5f

@Composable
fun GyroscopeScreen(onBack: () -> Unit) {
    val values = rememberSensorValues(Sensor.TYPE_GYROSCOPE)

    val peaks = remember { mutableStateListOf(0f, 0f, 0f) }
    LaunchedEffect(values) {
        if (values != null) {
            for (i in peaks.indices) {
                if (abs(values[i]) > abs(peaks[i])) peaks[i] = values[i]
            }
        }
    }

    SensorScreenLayout("Gyroscope", "Sensor.TYPE_GYROSCOPE, rad/s", values, onBack) { v ->
        HintText("Rotation speed around each axis. The black line sticking out of the frame is the highest value since the last reset.")
        Spacer(Modifier.height(24.dp))

        AxisBar("X: tilt forward/back", v[0], peaks[0], ColorX)
        AxisBar("Y: tilt sideways", v[1], peaks[1], ColorY)
        AxisBar("Z: turn while flat", v[2], peaks[2], ColorZ)

        OutlinedButton(
            onClick = { peaks.fill(0f) },
            shape = MaterialTheme.shapes.small,
            border = BorderStroke(1.dp, Black),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Black)
        ) {
            Text("Reset peaks")
        }
    }
}

@Composable
private fun AxisBar(label: String, value: Float, peak: Float, color: Color) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.titleMedium)
        ReadoutRow("Now", value, "rad/s")
        ReadoutRow("Peak", peak, "rad/s")
        Spacer(Modifier.height(4.dp))
        Canvas(Modifier.fillMaxWidth().height(28.dp)) {
            val middle = size.width / 2
            fun toX(speed: Float) = middle + speed.coerceIn(-MAX_SPEED, MAX_SPEED) / MAX_SPEED * middle

            for (step in -MAX_SPEED.toInt()..MAX_SPEED.toInt()) {
                val x = toX(step.toFloat())
                drawLine(Gray, Offset(x, size.height), Offset(x, size.height * 0.7f), 1.dp.toPx())
            }
            drawLine(Gray, Offset(middle, 0f), Offset(middle, size.height), 1.dp.toPx())

            val barEnd = toX(value)
            drawRect(
                color = color,
                topLeft = Offset(minOf(middle, barEnd), size.height * 0.25f),
                size = Size(abs(barEnd - middle), size.height * 0.5f)
            )

            drawRect(Black, style = Stroke(1.dp.toPx()))

            val peakX = toX(peak)
            drawLine(Black, Offset(peakX, -4.dp.toPx()), Offset(peakX, size.height + 4.dp.toPx()), 2.dp.toPx())
        }
        Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
            Text("-${MAX_SPEED.toInt()}", style = MaterialTheme.typography.labelSmall, color = Gray, modifier = Modifier.weight(1f))
            Text("0", style = MaterialTheme.typography.labelSmall, color = Gray, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Text("+${MAX_SPEED.toInt()}", style = MaterialTheme.typography.labelSmall, color = Gray, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
        }
        Spacer(Modifier.height(20.dp))
    }
}
