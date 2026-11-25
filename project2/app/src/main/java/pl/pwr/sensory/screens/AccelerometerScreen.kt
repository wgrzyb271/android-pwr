package pl.pwr.sensory.screens

import android.hardware.Sensor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.pwr.sensory.sensors.hasSensor
import pl.pwr.sensory.sensors.rememberSensorValues
import pl.pwr.sensory.ui.theme.AxisX
import pl.pwr.sensory.ui.theme.AxisY
import pl.pwr.sensory.ui.theme.AxisZ
import pl.pwr.sensory.ui.theme.InkMuted
import pl.pwr.sensory.ui.theme.Rule
import kotlin.math.sqrt

private const val HISTORY_SIZE = 200 // ile ostatnich probek widac na wykresie
private const val RANGE = 20f // zakres osi Y: od -20 do +20 m/s^2

private val AxisLabelStyle = TextStyle(color = InkMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)

@Composable
fun AccelerometerScreen(onBack: () -> Unit) {
    val values = rememberSensorValues(Sensor.TYPE_ACCELEROMETER)
    val available = hasSensor(LocalContext.current, Sensor.TYPE_ACCELEROMETER)

    // historia probek do wykresu, kazda probka to [x, y, z]
    val history = remember { mutableStateListOf<FloatArray>() }
    LaunchedEffect(values) {
        if (values != null) {
            history.add(values)
            if (history.size > HISTORY_SIZE) history.removeAt(0)
        }
    }

    SensorScreenLayout(
        number = "01 / 04",
        title = "Akcelerometr",
        sensorName = "Sensor.TYPE_ACCELEROMETER · m/s²",
        onBack = onBack
    ) {
        if (values == null) {
            NoDataMessage(hasSensor = available)
            return@SensorScreenLayout
        }

        val textMeasurer = rememberTextMeasurer()
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        ) {
            drawGrid(textMeasurer)
            drawLine(history, 0, AxisX)
            drawLine(history, 1, AxisY)
            drawLine(history, 2, AxisZ)
        }

        Spacer(Modifier.height(16.dp))
        ReadoutRow("OŚ X", values[0], "m/s²", AxisX)
        ReadoutRow("OŚ Y", values[1], "m/s²", AxisY)
        ReadoutRow("OŚ Z", values[2], "m/s²", AxisZ)
        HorizontalDivider(color = Rule)
        val total = sqrt(values[0] * values[0] + values[1] * values[1] + values[2] * values[2])
        ReadoutRow("|a| WYPADKOWE", total, "m/s²")

        Spacer(Modifier.height(12.dp))
        Text(
            "Telefon leżący na stole pokazuje ok. 9,81 na osi Z – to przyspieszenie ziemskie. Potrząśnij telefonem, żeby zobaczyć skoki.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted
        )
    }
}

// zamiana wartosci (-RANGE..+RANGE) na wspolrzedna y na canvasie
private fun DrawScope.valueToY(value: Float): Float {
    val clamped = value.coerceIn(-RANGE, RANGE)
    return size.height / 2 - clamped / RANGE * (size.height / 2)
}

private fun DrawScope.drawGrid(textMeasurer: TextMeasurer) {
    // linie co 10 m/s^2, linia zera grubsza
    for (v in listOf(-20f, -10f, 0f, 10f, 20f)) {
        val y = valueToY(v)
        drawLine(
            color = if (v == 0f) InkMuted else Rule,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx()
        )
        val label = if (v > 0) "+${v.toInt()}" else "${v.toInt()}"
        val labelY = (y + 2.dp.toPx()).coerceAtMost(size.height - 14.dp.toPx())
        drawText(textMeasurer, label, topLeft = Offset(4.dp.toPx(), labelY), style = AxisLabelStyle)
    }
}

private fun DrawScope.drawLine(history: List<FloatArray>, axis: Int, color: Color) {
    if (history.size < 2) return
    val stepX = size.width / (HISTORY_SIZE - 1)
    val path = Path()
    history.forEachIndexed { i, sample ->
        val x = i * stepX
        val y = valueToY(sample[axis])
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(path, color, style = Stroke(width = 2.dp.toPx()))
}
