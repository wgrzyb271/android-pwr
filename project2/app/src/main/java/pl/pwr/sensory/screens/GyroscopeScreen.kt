package pl.pwr.sensory.screens

import android.hardware.Sensor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import pl.pwr.sensory.ui.theme.Black
import pl.pwr.sensory.ui.theme.ColorX
import pl.pwr.sensory.ui.theme.ColorY
import pl.pwr.sensory.ui.theme.ColorZ
import pl.pwr.sensory.ui.theme.Gray
import kotlin.math.abs

private const val MAX_SPEED = 5f // bar range: -5 to +5 rad/s

@Composable
fun GyroscopeScreen(onBack: () -> Unit) {
    val values = rememberSensorValues(Sensor.TYPE_GYROSCOPE)

    // highest measured speed (by absolute value) for the X, Y, Z axes
    val peaks = remember { mutableStateListOf(0f, 0f, 0f) }
    LaunchedEffect(values) {
        if (values != null) {
            for (i in 0..2) {
                if (abs(values[i]) > abs(peaks[i])) peaks[i] = values[i]
            }
        }
    }

    SensorScreenLayout(
        title = "Gyroscope",
        sensorName = "Sensor.TYPE_GYROSCOPE, rad/s",
        values = values,
        onBack = onBack
    ) { v ->
        HintText("Rotation speed around each axis. The black line sticking out of the frame is the highest value since the last reset.")
        Spacer(Modifier.height(24.dp))

        AxisBar("X: tilt forward/back", v[0], peaks[0], ColorX)
        AxisBar("Y: tilt sideways", v[1], peaks[1], ColorY)
        AxisBar("Z: turn while flat", v[2], peaks[2], ColorZ)

        OutlinedButton(
            onClick = { for (i in 0..2) peaks[i] = 0f },
            shape = MaterialTheme.shapes.small,
            border = BorderStroke(1.dp, Black),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Black)
        ) {
            Text("Reset peaks")
        }
    }
}

// horizontal bar: zero in the middle, positive rotation to the right, negative to the left
@Composable
private fun AxisBar(label: String, value: Float, peak: Float, color: Color) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.titleMedium)
        ReadoutRow("Now", value, "rad/s")
        ReadoutRow("Peak", peak, "rad/s")
        Spacer(Modifier.height(4.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
        ) {
            val middle = size.width / 2 // zero is here

            // maps speed to an x coordinate: -MAX_SPEED -> left edge, +MAX_SPEED -> right
            fun toX(speed: Float) = middle + speed.coerceIn(-MAX_SPEED, MAX_SPEED) / MAX_SPEED * middle

            // tick every 1 rad/s
            for (step in -MAX_SPEED.toInt()..MAX_SPEED.toInt()) {
                val x = toX(step.toFloat())
                drawLine(Gray, Offset(x, size.height), Offset(x, size.height * 0.7f), 1.dp.toPx())
            }
            drawLine(Gray, Offset(middle, 0f), Offset(middle, size.height), 1.dp.toPx())

            // bar from zero to the current value
            val barEnd = toX(value)
            drawRect(
                color = color,
                topLeft = Offset(minOf(middle, barEnd), size.height * 0.25f),
                size = Size(abs(barEnd - middle), size.height * 0.5f)
            )

            drawRect(Black, style = Stroke(1.dp.toPx()))

            // peak - a thick line sticking 4dp out of the frame
            val peakX = toX(peak)
            drawLine(Black, Offset(peakX, -4.dp.toPx()), Offset(peakX, size.height + 4.dp.toPx()), 2.dp.toPx())
        }
        // scale labels under the bar
        Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
            Text("-${MAX_SPEED.toInt()}", style = MaterialTheme.typography.labelSmall, color = Gray, modifier = Modifier.weight(1f))
            Text("0", style = MaterialTheme.typography.labelSmall, color = Gray, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Text("+${MAX_SPEED.toInt()}", style = MaterialTheme.typography.labelSmall, color = Gray, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
        }
        Spacer(Modifier.height(20.dp))
    }
}
