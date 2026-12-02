package pl.pwr.dioda.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pl.pwr.dioda.firebase.rememberLed
import pl.pwr.dioda.firebase.setLed
import pl.pwr.dioda.ui.theme.Background
import pl.pwr.dioda.ui.theme.Black
import pl.pwr.dioda.ui.theme.Orange

@Composable
fun RemoteScreen(onBack: () -> Unit) {
    val led = rememberLed()
    // przycisk przelacza stan odczytany z bazy, a nie zapamietany w telefonie -
    // dzieki temu dwa piloty nie rozjada sie ze soba
    val on = led?.on ?: false

    ScreenLayout(
        title = "Pilot",
        subtitle = "zapis stanu diody do /led",
        onBack = onBack
    ) {
        Button(
            onClick = { setLed(!on) },
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (on) Black else Orange,
                contentColor = Background
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
        ) {
            Text(if (on) "Wyłącz" else "Włącz", style = MaterialTheme.typography.headlineLarge)
        }

        Spacer(Modifier.height(24.dp))
        Text("Stan w bazie", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        HorizontalDivider()
        ReadoutRow("Dioda", if (led == null) "–" else if (led.on) "włączona" else "wyłączona")
        ReadoutRow("Kto", led?.by ?: "–")
        ReadoutRow("Kiedy", if (led == null) "–" else formatTime(led.at))
        HorizontalDivider()

        Spacer(Modifier.height(12.dp))
        HintText(
            "Stan pod przyciskiem jest odczytany z powrotem z bazy, więc widać, że zapis doszedł. " +
                "Ekran Lampa może być otwarty na innym telefonie - zmieni się w tej samej chwili."
        )
    }
}
