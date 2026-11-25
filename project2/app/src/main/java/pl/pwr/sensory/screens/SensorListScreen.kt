package pl.pwr.sensory.screens

import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import pl.pwr.sensory.ui.theme.Gray
import pl.pwr.sensory.ui.theme.Orange

// jeden wpis = jeden ekran w aplikacji
data class SensorEntry(
    val number: String,
    val name: String,
    val sensorType: Int,
    val typeName: String,
    val visualization: String,
    val route: String
)

val sensorEntries = listOf(
    SensorEntry("01", "Akcelerometr", Sensor.TYPE_ACCELEROMETER, "TYPE_ACCELEROMETER", "wykres przebiegu X/Y/Z", "accelerometer"),
    SensorEntry("02", "Magnetometr", Sensor.TYPE_MAGNETIC_FIELD, "TYPE_MAGNETIC_FIELD", "kompas", "compass"),
    SensorEntry("03", "Czujnik światła", Sensor.TYPE_LIGHT, "TYPE_LIGHT", "miernik w skali logarytmicznej", "light"),
    SensorEntry("04", "Żyroskop", Sensor.TYPE_GYROSCOPE, "TYPE_GYROSCOPE", "słupki prędkości obrotu", "gyroscope"),
)

@Composable
fun SensorListScreen(onOpen: (route: String) -> Unit) {
    val sensorManager = LocalContext.current.getSystemService(SensorManager::class.java)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Text("Wybierz sensor", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(24.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.onBackground)

        for (entry in sensorEntries) {
            SensorRow(
                entry = entry,
                // getDefaultSensor zwraca null, jesli telefon nie ma takiego sensora
                available = sensorManager.getDefaultSensor(entry.sensorType) != null,
                onClick = { onOpen(entry.route) }
            )
            HorizontalDivider()
        }

        Spacer(Modifier.height(16.dp))
        HintText("Dostępność sprawdzam przez SensorManager.getDefaultSensor(). Ekran sensora, którego brakuje, pokaże tylko komunikat.")
    }
}

@Composable
private fun SensorRow(entry: SensorEntry, available: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            entry.number,
            style = MaterialTheme.typography.labelMedium,
            color = Orange,
            modifier = Modifier
                .width(36.dp)
                .padding(top = 6.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(entry.name, style = MaterialTheme.typography.titleLarge)
            Text(entry.visualization, style = MaterialTheme.typography.bodyMedium, color = Gray)
            Spacer(Modifier.height(6.dp))
            Row {
                Text(entry.typeName, style = MaterialTheme.typography.labelSmall, color = Gray)
                Text(
                    text = if (available) "  (ok)" else "  (brak w telefonie)",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (available) Gray else Orange
                )
            }
        }
        Text(">", style = MaterialTheme.typography.labelMedium, color = Gray, modifier = Modifier.padding(top = 6.dp))
    }
}
