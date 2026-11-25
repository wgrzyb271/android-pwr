package pl.pwr.sensory.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import pl.pwr.sensory.ui.theme.Gray

// wspolny uklad ekranu z sensorem: powrot, tytul, nazwa sensora z API i zawartosc pod spodem
@Composable
fun SensorScreenLayout(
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
        // przycisk powrotu - min. 48dp wysokosci, zeby latwo bylo trafic palcem
        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clickable(onClick = onBack)
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("< WRÓĆ DO LISTY", style = MaterialTheme.typography.labelMedium, color = Gray)
        }
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(title, style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(4.dp))
            Text(sensorName, style = MaterialTheme.typography.labelSmall, color = Gray)
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onBackground, thickness = 1.dp)
        }
        // przewijanie, bo na mniejszych telefonach wszystko sie nie zmiesci
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            content = content
        )
    }
}

// jeden wiersz z odczytem, np. "OS X   +9,81 m/s2"
@Composable
fun ReadoutRow(label: String, value: Float, unit: String, color: Color? = null, small: Boolean = false) {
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
        // small = mniej wazna wartosc (np. maksimum), mniejsza i szara
        Text(
            text = "%+8.2f".format(value),
            style = if (small) {
                MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
            } else {
                MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace)
            },
            color = if (small) Gray else MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.width(8.dp))
        Text(unit, style = MaterialTheme.typography.labelSmall, color = Gray, modifier = Modifier.width(44.dp))
    }
}

// komunikat, gdy telefon nie ma sensora albo dane jeszcze nie przyszly
@Composable
fun NoDataMessage(hasSensor: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp)
    ) {
        if (hasSensor) {
            Text("Czekam na dane z sensora...", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                "Niektóre sensory (np. światła) wysyłają dane dopiero, gdy wartość się zmieni.",
                style = MaterialTheme.typography.bodyMedium,
                color = Gray
            )
        } else {
            Text("Ten telefon nie ma tego sensora.", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                "getDefaultSensor() zwrócił null. Wróć do listy i wybierz inny.",
                style = MaterialTheme.typography.bodyMedium,
                color = Gray
            )
        }
    }
}
