package pl.pwr.sensory.screens

import android.hardware.Sensor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.pwr.sensory.sensors.rememberSensorValues
import pl.pwr.sensory.ui.theme.Black
import pl.pwr.sensory.ui.theme.Gray
import pl.pwr.sensory.ui.theme.Orange
import kotlin.math.log10

private const val SCALE_STEPS = 5 // each step is 10 times brighter
private val references = listOf(
    "1" to "candle up close",
    "10" to "dusk",
    "100" to "room at night",
    "1 000" to "office",
    "10 000" to "overcast day",
    "100 000" to "full sun"
)

@Composable
fun LightScreen(onBack: () -> Unit) {
    val values = rememberSensorValues(Sensor.TYPE_LIGHT)

    SensorScreenLayout("Light", "Sensor.TYPE_LIGHT, lx", values, onBack) { v ->
        val lux = v[0]

        Row {
            Text("%.0f".format(lux), style = MaterialTheme.typography.displayMedium, modifier = Modifier.alignByBaseline())
            Text(" lx", style = MaterialTheme.typography.titleLarge, color = Gray, modifier = Modifier.alignByBaseline())
        }
        val description = when {
            lux < 10 -> "almost dark"
            lux < 200 -> "dim indoors"
            lux < 1_000 -> "bright indoors"
            lux < 20_000 -> "daylight"
            else -> "direct sunlight"
        }
        Text(description, style = MaterialTheme.typography.titleMedium, color = Gray)
        Spacer(Modifier.height(24.dp))
        LightMeter(lux)
        Spacer(Modifier.height(32.dp))
        HintText("The scale is logarithmic, each tick is 10 times more light. Cover the top of the phone (next to the camera) with a finger and the value drops.")
    }
}

@Composable
private fun LightMeter(lux: Float) {
    val textMeasurer = rememberTextMeasurer()
    val valueStyle = MaterialTheme.typography.labelSmall.copy(color = Black)
    val nameStyle = TextStyle(fontSize = 13.sp, color = Gray)
    Canvas(Modifier.fillMaxWidth().height(360.dp).padding(vertical = 14.dp)) {
        val meterWidth = minOf(size.width, 64.dp.roundToPx().toFloat())
        val barWidth = meterWidth - 12.dp.toPx()
        val scaleLeft = minOf(size.width, meterWidth + 8.dp.roundToPx())
        val fraction = (log10(lux.coerceAtLeast(1f)) / SCALE_STEPS).coerceIn(0f, 1f)
        val levelY = size.height - fraction * size.height

        drawRect(Black.copy(alpha = 0.12f), topLeft = Offset(0f, levelY), size = Size(barWidth, size.height - levelY))
        drawRect(Black, size = Size(barWidth, size.height), style = Stroke(1.5.dp.toPx()))

        for (step in 1 until SCALE_STEPS) {
            val y = size.height - step.toFloat() / SCALE_STEPS * size.height
            drawLine(Black, Offset(0f, y), Offset(barWidth * 0.3f, y), 1.dp.toPx())
        }

        drawLine(Orange, Offset(0f, levelY), Offset(barWidth, levelY), 2.dp.toPx())
        val pointer = Path().apply {
            moveTo(barWidth, levelY)
            lineTo(meterWidth, levelY - 7.dp.toPx())
            lineTo(meterWidth, levelY + 7.dp.toPx())
            close()
        }
        drawPath(pointer, Orange)

        for (step in references.indices) {
            val (value, name) = references[step]
            val y = size.height - step.toFloat() / SCALE_STEPS * size.height
            drawLine(Black, Offset(scaleLeft, y), Offset(scaleLeft + 12.dp.toPx(), y), 1.dp.toPx())
            val valueLayout = textMeasurer.measure("$value lx", valueStyle)
            val x = scaleLeft + 18.dp.toPx()
            val top = y - valueLayout.size.height / 2f
            drawText(valueLayout, topLeft = Offset(x, top))
            drawText(textMeasurer.measure(name, nameStyle), topLeft = Offset(x, top + valueLayout.size.height))
        }
    }
}
