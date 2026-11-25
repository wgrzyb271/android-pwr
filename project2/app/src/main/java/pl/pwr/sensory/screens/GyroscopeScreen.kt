package pl.pwr.sensory.screens

import android.hardware.Sensor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import pl.pwr.sensory.sensors.hasSensor
import pl.pwr.sensory.sensors.rememberSensorValues
import pl.pwr.sensory.ui.theme.AxisX
import pl.pwr.sensory.ui.theme.AxisY
import pl.pwr.sensory.ui.theme.AxisZ
import pl.pwr.sensory.ui.theme.Ink
import pl.pwr.sensory.ui.theme.InkMuted
import pl.pwr.sensory.ui.theme.Rule
import kotlin.math.abs

private const val MAX_SPEED = 5f // zakres slupka: od -5 do +5 rad/s

@Composable
fun GyroscopeScreen(onBack: () -> Unit) {
    val values = rememberSensorValues(Sensor.TYPE_GYROSCOPE)
    val available = hasSensor(LocalContext.current, Sensor.TYPE_GYROSCOPE)

    // najwieksza zmierzona predkosc (co do wartosci bezwzglednej) dla kazdej osi
    val peaks = remember { mutableStateListOf(0f, 0f, 0f) }
    LaunchedEffect(values) {
        if (values != null) {
            for (i in 0..2) {
                if (abs(values[i]) > abs(peaks[i])) peaks[i] = values[i]
            }
        }
    }

    SensorScreenLayout(
        number = "04 / 04",
        title = "Żyroskop",
        sensorName = "Sensor.TYPE_GYROSCOPE · rad/s",
        onBack = onBack
    ) {
        if (values == null) {
            NoDataMessage(hasSensor = available)
            return@SensorScreenLayout
        }

        Text(
            "Prędkość obrotu wokół każdej osi. Kreska pokazuje największą wartość od ostatniego zerowania.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted
        )
        Spacer(Modifier.height(24.dp))

        AxisBar("X – pochylenie przód / tył", values[0], peaks[0], AxisX)
        AxisBar("Y – przechył na boki", values[1], peaks[1], AxisY)
        AxisBar("Z – obrót na płasko", values[2], peaks[2], AxisZ)

        Spacer(Modifier.height(16.dp))
        OutlinedButton(
            onClick = { for (i in 0..2) peaks[i] = 0f },
            shape = MaterialTheme.shapes.small
        ) {
            Text("Zeruj maksima")
        }
    }
}

/** Poziomy slupek: zero na srodku, w prawo obrot dodatni, w lewo ujemny. */
@Composable
private fun AxisBar(label: String, value: Float, peak: Float, color: Color) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.titleMedium)
        ReadoutRow("TERAZ", value, "rad/s")
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
        ) {
            val middle = size.width / 2
            val half = size.width / 2

            // podzialka co 1 rad/s
            for (step in -MAX_SPEED.toInt()..MAX_SPEED.toInt()) {
                val x = middle + step / MAX_SPEED * half
                val tick = if (step == 0) size.height else size.height * 0.3f
                drawLine(if (step == 0) Ink else Rule, Offset(x, size.height), Offset(x, size.height - tick), 1.dp.toPx())
            }

            // slupek od srodka do aktualnej wartosci
            val barEnd = middle + value.coerceIn(-MAX_SPEED, MAX_SPEED) / MAX_SPEED * half
            val left = minOf(middle, barEnd)
            drawRect(
                color = color,
                topLeft = Offset(left, size.height * 0.25f),
                size = Size(abs(barEnd - middle), size.height * 0.5f)
            )

            // kreska z maksimum
            val peakX = middle + peak.coerceIn(-MAX_SPEED, MAX_SPEED) / MAX_SPEED * half
            drawLine(Ink, Offset(peakX, 0f), Offset(peakX, size.height), 2.dp.toPx())

            drawRect(Ink, style = Stroke(1.dp.toPx()))
        }
        Spacer(Modifier.height(24.dp))
    }
}
