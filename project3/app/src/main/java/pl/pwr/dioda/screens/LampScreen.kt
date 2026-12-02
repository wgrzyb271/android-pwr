package pl.pwr.dioda.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import pl.pwr.dioda.firebase.rememberLed
import pl.pwr.dioda.torch.rememberTorch
import pl.pwr.dioda.ui.theme.Black
import pl.pwr.dioda.ui.theme.Gray
import pl.pwr.dioda.ui.theme.LedOn
import pl.pwr.dioda.ui.theme.LightGray

@Composable
fun LampScreen(onBack: () -> Unit) {
    val led = rememberLed()
    val torch = rememberTorch()

    // latarka idzie za stanem z bazy; klucz led?.on - efekt rusza tylko przy zmianie stanu
    LaunchedEffect(led?.on) {
        if (led != null) torch?.set(led.on)
    }

    ScreenLayout(
        title = "Lampa",
        subtitle = "odczyt /led i latarka telefonu",
        onBack = onBack
    ) {
        if (led == null) {
            NoDataMessage(
                "Baza jeszcze nic nie przysłała",
                "Sprawdź ekran Połączenie albo włącz diodę na ekranie Pilot. Dopóki nikt jej nie przełączył, w /led nic nie ma."
            )
            return@ScreenLayout
        }

        Text(if (led.on) "świeci" else "zgaszona", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))

        Diode(
            on = led.on,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 48.dp)
                .aspectRatio(1f)
        )

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        ReadoutRow("Kto", led.by)
        ReadoutRow("Kiedy", formatTime(led.at))
        ReadoutRow("Latarka", if (torch == null) "brak" else if (led.on) "włączona" else "wyłączona")
        HorizontalDivider()

        if (torch == null) {
            NoDataMessage(
                "Ten telefon nie ma lampy błyskowej",
                "Dioda świeci tylko na ekranie. Na telefonie z lampą błyskową zapali się też latarka."
            )
        } else {
            Spacer(Modifier.height(12.dp))
            HintText("Latarka gaśnie po wyjściu z tego ekranu, nawet gdy dioda w bazie jest włączona.")
        }
    }
}

// dioda z gory: kolo z obwodka, zapalona ma wokol kilka coraz slabszych kol jako poswiate
@Composable
private fun Diode(on: Boolean, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 4

        if (on) {
            // od najwiekszego i najslabszego, kazde kolejne przykrywa poprzednie
            drawCircle(LedOn.copy(alpha = 0.10f), radius * 2.0f, center)
            drawCircle(LedOn.copy(alpha = 0.15f), radius * 1.6f, center)
            drawCircle(LedOn.copy(alpha = 0.25f), radius * 1.25f, center)
        }

        drawCircle(if (on) LedOn else LightGray, radius, center)
        drawCircle(if (on) Black else Gray, radius, center, style = Stroke(1.5.dp.toPx()))
    }
}
