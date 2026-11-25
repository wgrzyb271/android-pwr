package pl.pwr.sensory.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import pl.pwr.sensory.ui.theme.InkMuted

/**
 * Wspolny uklad ekranu z sensorem: pasek z powrotem, tytul, nazwa sensora z API i zawartosc.
 */
@Composable
fun SensorScreenLayout(
    number: String,
    title: String,
    sensorName: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        Text(
            text = "← Wróć",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .clickable(onClick = onBack)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        )
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(number, style = MaterialTheme.typography.labelMedium, color = InkMuted)
            Text(title, style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(4.dp))
            Text(sensorName, style = MaterialTheme.typography.labelSmall, color = InkMuted)
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onBackground, thickness = 1.dp)
        }
        // przewijanie, bo na malych ekranach wykres + odczyty moga sie nie zmiescic
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            content = content
        )
    }
}

/** Jeden wiersz z odczytem: kolorowy znacznik, etykieta, wartosc i jednostka. */
@Composable
fun ReadoutRow(label: String, value: Float, unit: String, color: Color? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (color != null) {
            Spacer(
                Modifier
                    .size(width = 14.dp, height = 3.dp)
                    .background(color)
            )
            Spacer(Modifier.width(10.dp))
        }
        Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
        Text(
            text = "%+8.2f".format(value),
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = MaterialTheme.typography.labelMedium.fontFamily)
        )
        Spacer(Modifier.width(8.dp))
        Text(unit, style = MaterialTheme.typography.labelSmall, color = InkMuted, modifier = Modifier.width(44.dp))
    }
}

/** Komunikat, gdy telefon nie ma danego sensora albo dane jeszcze nie przyszly. */
@Composable
fun NoDataMessage(hasSensor: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (hasSensor) {
            Text("Czekam na dane z sensora…", style = MaterialTheme.typography.titleMedium)
        } else {
            Text("Ten telefon nie ma tego sensora.", style = MaterialTheme.typography.titleMedium)
            Text(
                "SensorManager.getDefaultSensor() zwrócił null. Wróć do listy i wybierz inny czujnik.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted
            )
        }
    }
}
