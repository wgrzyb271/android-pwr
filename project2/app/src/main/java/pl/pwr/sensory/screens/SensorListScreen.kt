package pl.pwr.sensory.screens

import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import pl.pwr.sensory.ui.theme.Gray
import pl.pwr.sensory.ui.theme.Orange

private data class SensorEntry(
    val name: String,
    val sensorType: Int,
    val visualization: String,
    val route: String
)

private val sensorEntries = listOf(
    SensorEntry("Accelerometer", Sensor.TYPE_ACCELEROMETER, "X/Y/Z line chart", "accelerometer"),
    SensorEntry("Magnetometer", Sensor.TYPE_MAGNETIC_FIELD, "compass", "compass"),
    SensorEntry("Light sensor", Sensor.TYPE_LIGHT, "logarithmic scale meter", "light"),
    SensorEntry("Gyroscope", Sensor.TYPE_GYROSCOPE, "rotation speed bars", "gyroscope"),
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
        Text("Choose a sensor", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(24.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.onBackground)

        for (entry in sensorEntries) {
            val available = sensorManager.getDefaultSensor(entry.sensorType) != null
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onOpen(entry.route) }.padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(entry.name, style = MaterialTheme.typography.titleLarge)
                    Text(entry.visualization, style = MaterialTheme.typography.bodyMedium, color = Gray)
                    if (!available) {
                        Text("Not available on this phone", style = MaterialTheme.typography.bodyMedium, color = Orange)
                    }
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Gray)
            }
            HorizontalDivider()
        }

        Spacer(Modifier.height(16.dp))
        HintText("Availability is checked with SensorManager.getDefaultSensor(). A missing sensor's screen only shows a message.")
    }
}
