package pl.pwr.sensory.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import pl.pwr.sensory.ui.theme.Gray

@Composable
fun SensorScreenLayout(
    title: String,
    sensorName: String,
    values: FloatArray?,
    onBack: () -> Unit,
    content: @Composable (FloatArray) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        IconButton(onClick = onBack, modifier = Modifier.padding(start = 8.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(title, style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(4.dp))
            Text(sensorName, style = MaterialTheme.typography.bodyMedium, color = Gray)
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onBackground)
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            if (values == null) {
                Column(modifier = Modifier.padding(vertical = 48.dp)) {
                    Text("No sensor data", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    HintText("The phone may not have this sensor (check the list). The light sensor only sends data once the brightness changes.")
                }
            } else {
                content(values)
            }
        }
    }
}

// monospace keeps changing digits aligned
@Composable
fun ReadoutRow(label: String, value: Float, unit: String, color: Color? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (color != null) {
            Spacer(Modifier.size(width = 14.dp, height = 3.dp).background(color))
            Spacer(Modifier.width(10.dp))
        }
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text("%+8.2f".format(value), style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace))
        Spacer(Modifier.width(8.dp))
        Text(unit, style = MaterialTheme.typography.bodyMedium, color = Gray, modifier = Modifier.width(48.dp))
    }
}

@Composable
fun HintText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = Gray)
}
