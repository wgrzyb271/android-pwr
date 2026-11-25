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

// Wspolny uklad dla 4 ekranow z sensorami.
// Dopoki values == null, pokazuje komunikat "brak danych".
// Gdy dane sa, wywoluje content(values) - ekran dostaje juz na pewno nie-nullowa tablice.
@Composable
fun SensorScreenLayout(
    title: String,
    sensorName: String,
    values: FloatArray?,
    onBack: () -> Unit,
    content: @Composable ColumnScope.(values: FloatArray) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        // min. 48dp wysokosci, zeby latwo trafic palcem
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
            HorizontalDivider(color = MaterialTheme.colorScheme.onBackground)
        }
        // przewijanie, bo na mniejszych telefonach wszystko sie nie zmiesci
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            if (values == null) {
                NoDataMessage()
            } else {
                content(values)
            }
        }
    }
}

// np. "OS X   +9,81 m/s2"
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
        Text("%+8.2f".format(value), style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace))
        Spacer(Modifier.width(8.dp))
        Text(unit, style = MaterialTheme.typography.labelSmall, color = Gray, modifier = Modifier.width(44.dp))
    }
}

// szary tekst z opisem pod wykresem
@Composable
fun HintText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = Gray)
}

@Composable
private fun NoDataMessage() {
    Column(modifier = Modifier.padding(vertical = 48.dp)) {
        Text("Brak danych z sensora", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        HintText("Telefon może nie mieć tego sensora (sprawdź na liście). Czujnik światła wysyła dane dopiero, gdy jasność się zmieni.")
    }
}
