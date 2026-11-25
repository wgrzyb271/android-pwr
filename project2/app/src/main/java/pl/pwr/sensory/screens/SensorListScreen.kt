package pl.pwr.sensory.screens

import android.hardware.Sensor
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
import pl.pwr.sensory.sensors.hasSensor
import pl.pwr.sensory.ui.theme.InkMuted
import pl.pwr.sensory.ui.theme.Signal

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
    SensorEntry("03", "Czujnik światła", Sensor.TYPE_LIGHT, "TYPE_LIGHT", "miernik w skali log", "light"),
    SensorEntry("04", "Żyroskop", Sensor.TYPE_GYROSCOPE, "TYPE_GYROSCOPE", "słupki prędkości obrotu", "gyroscope"),
)

@Composable
fun SensorListScreen(onOpen: (route: String) -> Unit) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Text("CZUJNIKI", style = MaterialTheme.typography.labelMedium, color = InkMuted)
        Text("Wybierz sensor", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(24.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.onBackground, thickness = 1.dp)

        for (entry in sensorEntries) {
            SensorRow(
                entry = entry,
                available = hasSensor(context, entry.sensorType),
                onClick = { onOpen(entry.route) }
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Lista pochodzi z SensorManager.getDefaultSensor(). Ekrany bez sensora też się otworzą, ale pokażą komunikat.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted
        )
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
            color = Signal,
            modifier = Modifier
                .width(36.dp)
                .padding(top = 4.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(entry.name, style = MaterialTheme.typography.titleLarge)
            Text(entry.visualization, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
            Spacer(Modifier.height(6.dp))
            Text(entry.typeName, style = MaterialTheme.typography.labelSmall, color = InkMuted)
        }
        Text(
            text = if (available) "jest" else "brak",
            style = MaterialTheme.typography.labelMedium,
            color = if (available) MaterialTheme.colorScheme.onBackground else Signal,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
