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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.pwr.sensory.sensors.hasSensor
import pl.pwr.sensory.sensors.rememberSensorValues
import pl.pwr.sensory.ui.theme.Black
import pl.pwr.sensory.ui.theme.Gray
import pl.pwr.sensory.ui.theme.Orange
import kotlin.math.log10

private const val MAX_DECADES = 5 // skala od 1 lx do 100000 lx = 5 razy po 10

// przykladowe poziomy oswietlenia, po jednym na kazda kreske skali
private val references = listOf(
    "1" to "świeca z bliska",
    "10" to "zmierzch",
    "100" to "pokój wieczorem",
    "1 000" to "biuro",
    "10 000" to "pochmurny dzień",
    "100 000" to "pełne słońce"
)

@Composable
fun LightScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val available = remember { hasSensor(context, Sensor.TYPE_LIGHT) }
    val values = rememberSensorValues(Sensor.TYPE_LIGHT)

    SensorScreenLayout(
        title = "Światło",
        sensorName = "Sensor.TYPE_LIGHT, lx",
        onBack = onBack
    ) {
        if (values == null) {
            NoDataMessage(hasSensor = available)
            return@SensorScreenLayout
        }

        // ten sensor zwraca tylko jedna wartosc: natezenie swiatla w luksach
        val lux = values[0]

        Text(
            buildAnnotatedString {
                append("%.0f".format(lux))
                withStyle(SpanStyle(fontSize = 20.sp, color = Gray)) { append(" lx") }
            },
            style = MaterialTheme.typography.displayMedium
        )
        Text(describeLight(lux), style = MaterialTheme.typography.titleMedium, color = Gray)
        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
        ) {
            // padding, zeby podpisy najwyzszej i najnizszej kreski zmiescily sie nad/pod skala
            LuxMeter(
                lux = lux,
                modifier = Modifier
                    .width(64.dp)
                    .fillMaxHeight()
                    .padding(vertical = 14.dp)
            )
            Spacer(Modifier.width(8.dp))
            ReferenceScale(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(vertical = 14.dp)
            )
        }

        Spacer(Modifier.height(32.dp))
        Text(
            "Skala jest logarytmiczna, każda kreska to 10 razy więcej światła. " +
                "Zakryj palcem górę telefonu (obok aparatu), a wartość spadnie.",
            style = MaterialTheme.typography.bodyMedium,
            color = Gray
        )
    }
}

// pozycja 0..1 na skali logarytmicznej: 1 lx -> 0, 10 lx -> 0.2, 100 lx -> 0.4 ...
private fun luxToFraction(lux: Float): Float =
    (log10(lux.coerceAtLeast(1f)) / MAX_DECADES).coerceIn(0f, 1f)

private fun describeLight(lux: Float): String = when {
    lux < 10 -> "prawie ciemno"
    lux < 200 -> "przyciemnione wnętrze"
    lux < 1_000 -> "jasne wnętrze"
    lux < 20_000 -> "światło dzienne"
    else -> "bezpośrednie słońce"
}

// pionowy slupek wypelniony od dolu jak termometr + pomaranczowa wskazowka na poziomie odczytu
@Composable
private fun LuxMeter(lux: Float, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val barWidth = size.width - 12.dp.toPx() // po prawej miejsce na wskazowke
        val levelY = size.height - luxToFraction(lux) * size.height

        drawRect(Black.copy(alpha = 0.12f), topLeft = Offset(0f, levelY), size = Size(barWidth, size.height - levelY))
        drawRect(Black, size = Size(barWidth, size.height), style = Stroke(1.5.dp.toPx()))

        // kreski co 10x (1, 10, 100 ...)
        for (decade in 1 until MAX_DECADES) {
            val y = size.height - decade.toFloat() / MAX_DECADES * size.height
            drawLine(Black, Offset(0f, y), Offset(barWidth * 0.3f, y), 1.dp.toPx())
        }

        // linia poziomu i trojkat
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

// opisy obok slupka, na wysokosci odpowiedniej kreski
@Composable
private fun ReferenceScale(modifier: Modifier) {
    val textMeasurer = rememberTextMeasurer()
    val valueStyle = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Black)
    val nameStyle = TextStyle(fontSize = 13.sp, color = Gray)

    Canvas(modifier = modifier) {
        references.forEachIndexed { i, (value, name) ->
            val y = size.height - i.toFloat() / MAX_DECADES * size.height
            drawLine(Black, Offset(0f, y), Offset(12.dp.toPx(), y), 1.dp.toPx())

            val valueLayout = textMeasurer.measure("$value lx", valueStyle)
            val nameLayout = textMeasurer.measure(name, nameStyle)
            // wartosc na wysokosci kreski, opis pod nia
            val top = y - valueLayout.size.height / 2f
            drawText(valueLayout, topLeft = Offset(18.dp.toPx(), top))
            drawText(nameLayout, topLeft = Offset(18.dp.toPx(), top + valueLayout.size.height))
        }
    }
}
