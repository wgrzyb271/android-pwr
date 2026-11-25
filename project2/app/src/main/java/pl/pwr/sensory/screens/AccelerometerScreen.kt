package pl.pwr.sensory.screens

import android.hardware.Sensor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.pwr.sensory.sensors.rememberSensorValues
import pl.pwr.sensory.ui.theme.ColorX
import pl.pwr.sensory.ui.theme.ColorY
import pl.pwr.sensory.ui.theme.ColorZ
import pl.pwr.sensory.ui.theme.Gray
import pl.pwr.sensory.ui.theme.LightGray
import kotlin.math.sqrt

private const val HISTORY_SIZE = 200 // ile ostatnich probek widac na wykresie
private const val RANGE = 20 // zakres osi Y: od -20 do +20 m/s^2
private val GUTTER = 28.dp // pasek po prawej na podpisy osi, zeby nie zaslanialy wykresu

private val axisLabelStyle = TextStyle(color = Gray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)

@Composable
fun AccelerometerScreen(onBack: () -> Unit) {
    val values = rememberSensorValues(Sensor.TYPE_ACCELEROMETER)

    // historia probek do wykresu, kazda probka to [x, y, z]
    val history = remember { mutableStateListOf<FloatArray>() }
    // wykonuje sie przy kazdej nowej probce (values to za kazdym razem nowa tablica)
    LaunchedEffect(values) {
        if (values != null) {
            history.add(values)
            if (history.size > HISTORY_SIZE) history.removeAt(0) // najstarsza wylatuje
        }
    }

    SensorScreenLayout(
        title = "Akcelerometr",
        sensorName = "Sensor.TYPE_ACCELEROMETER, m/s²",
        values = values,
        onBack = onBack
    ) { v ->
        val textMeasurer = rememberTextMeasurer()
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        ) {
            drawGrid(textMeasurer)
            drawHistory(history, 0, ColorX)
            drawHistory(history, 1, ColorY)
            drawHistory(history, 2, ColorZ)
        }

        Spacer(Modifier.height(16.dp))
        ReadoutRow("Oś X", v[0], "m/s²", ColorX)
        ReadoutRow("Oś Y", v[1], "m/s²", ColorY)
        ReadoutRow("Oś Z", v[2], "m/s²", ColorZ)
        HorizontalDivider()
        ReadoutRow("Wypadkowe", sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]), "m/s²")

        Spacer(Modifier.height(12.dp))
        HintText("Na płasko oś Z pokazuje ok. 9,81, czyli przyspieszenie ziemskie. Potrząśnij telefonem, żeby zobaczyć skoki.")
    }
}

// zamiana wartosci (-RANGE..+RANGE) na wspolrzedna y na canvasie
private fun DrawScope.valueToY(value: Float): Float {
    val clamped = value.coerceIn(-RANGE.toFloat(), RANGE.toFloat())
    return size.height / 2 - clamped / RANGE * (size.height / 2)
}

private fun DrawScope.drawGrid(textMeasurer: TextMeasurer) {
    val plotWidth = size.width - GUTTER.toPx()
    // pionowe linie co 50 probek, jak na papierze milimetrowym
    for (i in 0..HISTORY_SIZE step 50) {
        val x = i * plotWidth / HISTORY_SIZE
        drawLine(LightGray, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
    }
    // poziome linie co 10 m/s^2, linia zera ciemniejsza
    for (v in -RANGE..RANGE step 10) {
        val y = valueToY(v.toFloat())
        drawLine(if (v == 0) Gray else LightGray, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())

        // podpis w pasku po prawej (dla gornej linii pod linia, zeby nie wyszedl poza wykres)
        val label = textMeasurer.measure(if (v > 0) "+$v" else "$v", axisLabelStyle)
        val labelY = if (v == RANGE) y + 2.dp.toPx() else y - label.size.height - 2.dp.toPx()
        drawText(label, topLeft = Offset(size.width - label.size.width - 4.dp.toPx(), labelY))
    }
}

private fun DrawScope.drawHistory(history: List<FloatArray>, axis: Int, color: Color) {
    if (history.size < 2) return
    val plotWidth = size.width - GUTTER.toPx()
    val stepX = plotWidth / (HISTORY_SIZE - 1)
    val path = Path()
    history.forEachIndexed { i, sample ->
        // najnowsza probka zawsze przy prawej krawedzi, starsze uciekaja w lewo
        val x = plotWidth - (history.size - 1 - i) * stepX
        val y = valueToY(sample[axis])
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(path, color, style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round))
}
