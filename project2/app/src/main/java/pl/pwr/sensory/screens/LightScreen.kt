package pl.pwr.sensory.screens

import android.hardware.Sensor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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

private const val MAX_DECADES = 5 // scale from 1 lx to 100000 lx = 5 times 10x
private val SCALE_PADDING = 14.dp // space above and below the scale for the end tick labels

// example light levels, one per scale tick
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

    SensorScreenLayout(
        title = "Light",
        sensorName = "Sensor.TYPE_LIGHT, lx",
        values = values,
        onBack = onBack
    ) { v ->
        // this sensor returns only one value: illuminance in lux
        val lux = v[0]

        Row {
            Text("%.0f".format(lux), style = MaterialTheme.typography.displayMedium, modifier = Modifier.alignByBaseline())
            Text(" lx", style = MaterialTheme.typography.titleLarge, color = Gray, modifier = Modifier.alignByBaseline())
        }
        Text(describeLight(lux), style = MaterialTheme.typography.titleMedium, color = Gray)
        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
        ) {
            LuxMeter(
                lux = lux,
                modifier = Modifier
                    .width(64.dp)
                    .fillMaxHeight()
                    .padding(vertical = SCALE_PADDING)
            )
            Spacer(Modifier.width(8.dp))
            ReferenceScale(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(vertical = SCALE_PADDING)
            )
        }

        Spacer(Modifier.height(32.dp))
        HintText("The scale is logarithmic, each tick is 10 times more light. Cover the top of the phone (next to the camera) with a finger and the value drops.")
    }
}

// position 0..1 on the log scale: 1 lx -> 0, 10 lx -> 0.2, 100 lx -> 0.4 ...
private fun luxToFraction(lux: Float): Float =
    (log10(lux.coerceAtLeast(1f)) / MAX_DECADES).coerceIn(0f, 1f)

private fun describeLight(lux: Float): String = when {
    lux < 10 -> "almost dark"
    lux < 200 -> "dim indoors"
    lux < 1_000 -> "bright indoors"
    lux < 20_000 -> "daylight"
    else -> "direct sunlight"
}

// vertical bar filled from the bottom like a thermometer + orange pointer at the reading level
@Composable
private fun LuxMeter(lux: Float, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val barWidth = size.width - 12.dp.toPx() // room for the pointer on the right
        val levelY = size.height - luxToFraction(lux) * size.height

        drawRect(Black.copy(alpha = 0.12f), topLeft = Offset(0f, levelY), size = Size(barWidth, size.height - levelY))
        drawRect(Black, size = Size(barWidth, size.height), style = Stroke(1.5.dp.toPx()))

        // ticks every 10x (10, 100, 1000 ...)
        for (decade in 1 until MAX_DECADES) {
            val y = size.height - decade.toFloat() / MAX_DECADES * size.height
            drawLine(Black, Offset(0f, y), Offset(barWidth * 0.3f, y), 1.dp.toPx())
        }

        drawLine(Orange, Offset(0f, levelY), Offset(barWidth, levelY), 2.dp.toPx())
        val pointer = Path().apply {
            moveTo(barWidth, levelY)
            lineTo(size.width, levelY - 7.dp.toPx())
            lineTo(size.width, levelY + 7.dp.toPx())
            close()
        }
        drawPath(pointer, Orange)
    }
}

// labels next to the bar, level with their tick
@Composable
private fun ReferenceScale(modifier: Modifier) {
    val textMeasurer = rememberTextMeasurer()
    val valueStyle = MaterialTheme.typography.labelSmall.copy(color = Black)
    val nameStyle = TextStyle(fontSize = 13.sp, color = Gray)

    Canvas(modifier = modifier) {
        references.forEachIndexed { i, (value, name) ->
            val y = size.height - i.toFloat() / MAX_DECADES * size.height
            drawLine(Black, Offset(0f, y), Offset(12.dp.toPx(), y), 1.dp.toPx())

            // value level with the tick, description below it
            val valueLayout = textMeasurer.measure("$value lx", valueStyle)
            val top = y - valueLayout.size.height / 2f
            drawText(valueLayout, topLeft = Offset(18.dp.toPx(), top))
            drawText(textMeasurer.measure(name, nameStyle), topLeft = Offset(18.dp.toPx(), top + valueLayout.size.height))
        }
    }
}
