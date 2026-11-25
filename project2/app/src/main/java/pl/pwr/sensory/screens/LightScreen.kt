package pl.pwr.sensory.screens

import android.hardware.Sensor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.pwr.sensory.sensors.hasSensor
import pl.pwr.sensory.sensors.rememberSensorValues
import pl.pwr.sensory.ui.theme.Ink
import pl.pwr.sensory.ui.theme.InkMuted
import pl.pwr.sensory.ui.theme.Rule
import pl.pwr.sensory.ui.theme.Signal
import kotlin.math.log10

private const val MAX_DECADES = 5f // skala od 1 lx do 100 000 lx = 5 dekad

// przykladowe poziomy oswietlenia (lx) do porownania
private val references = listOf(
    1f to "świeca z bliska",
    50f to "pokój wieczorem",
    500f to "biuro",
    10_000f to "pochmurny dzień",
    100_000f to "pełne słońce"
)

@Composable
fun LightScreen(onBack: () -> Unit) {
    val values = rememberSensorValues(Sensor.TYPE_LIGHT)
    val available = hasSensor(LocalContext.current, Sensor.TYPE_LIGHT)

    SensorScreenLayout(
        number = "03 / 04",
        title = "Światło",
        sensorName = "Sensor.TYPE_LIGHT · lx",
        onBack = onBack
    ) {
        if (values == null) {
            NoDataMessage(hasSensor = available)
            return@SensorScreenLayout
        }

        // ten sensor zwraca tylko jedna wartosc: natezenie swiatla w luksach
        val lux = values[0]

        Text("%,.0f lx".format(lux).replace(',', ' '), style = MaterialTheme.typography.displayMedium)
        Text(describeLight(lux), style = MaterialTheme.typography.titleMedium, color = InkMuted)
        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
        ) {
            LuxMeter(
                lux = lux,
                modifier = Modifier
                    .width(56.dp)
                    .fillMaxHeight()
            )
            Spacer(Modifier.width(12.dp))
            ReferenceScale(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Skala jest logarytmiczna: każda kreska to 10 razy więcej światła. " +
                "Zakryj palcem górę telefonu (obok aparatu), żeby zobaczyć spadek.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted
        )
    }
}

// pozycja 0..1 na skali logarytmicznej
private fun luxToFraction(lux: Float): Float =
    (log10(lux.coerceAtLeast(1f)) / MAX_DECADES).coerceIn(0f, 1f)

private fun describeLight(lux: Float): String = when {
    lux < 10 -> "prawie ciemno"
    lux < 200 -> "przyciemnione wnętrze"
    lux < 1_000 -> "jasne wnętrze"
    lux < 20_000 -> "światło dzienne"
    else -> "bezpośrednie słońce"
}

/** Pionowy slupek wypelniony od dolu jak termometr. */
@Composable
private fun LuxMeter(lux: Float, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val fill = luxToFraction(lux) * size.height
        drawRect(Signal, topLeft = Offset(0f, size.height - fill), size = Size(size.width, fill))
        drawRect(Ink, style = Stroke(1.5.dp.toPx()))

        // kreski co jedna dekade (1, 10, 100 ...)
        for (decade in 1 until MAX_DECADES.toInt()) {
            val y = size.height - decade / MAX_DECADES * size.height
            drawLine(Ink, Offset(0f, y), Offset(size.width * 0.3f, y), 1.dp.toPx())
        }
    }
}

/** Opisy po prawej stronie slupka, na tej samej wysokosci co wartosc w luksach. */
@Composable
private fun ReferenceScale(modifier: Modifier) {
    val textMeasurer = rememberTextMeasurer()
    val valueStyle = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Ink)
    val nameStyle = TextStyle(fontSize = 13.sp, color = InkMuted)

    Canvas(modifier = modifier) {
        for ((lux, name) in references) {
            val y = size.height - luxToFraction(lux) * size.height
            drawLine(Rule, Offset(0f, y), Offset(16.dp.toPx(), y), 1.dp.toPx())

            val value = textMeasurer.measure("%,.0f".format(lux).replace(',', ' '), valueStyle)
            val label = textMeasurer.measure(name, nameStyle)
            // tekst przesuniety tak, zeby nie wychodzil poza gore i dol canvasu
            val top = (y - value.size.height / 2f).coerceIn(0f, size.height - value.size.height - label.size.height)
            drawText(value, topLeft = Offset(22.dp.toPx(), top))
            drawText(label, topLeft = Offset(22.dp.toPx(), top + value.size.height))
        }
    }
}
