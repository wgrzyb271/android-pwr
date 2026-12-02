package pl.pwr.sensory.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import pl.pwr.sensory.ui.theme.Gray

// Shared layout for the 4 sensor screens.
// While values == null, it shows a "no data" message.
// Once data arrives, it calls content(values) - the screen always gets a non-null array.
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
        // scrolling, because on smaller phones everything won't fit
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

// e.g. "X axis   +9.81 m/s2" - numbers in a monospace font, so they don't jump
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
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text("%+8.2f".format(value), style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace))
        Spacer(Modifier.width(8.dp))
        Text(unit, style = MaterialTheme.typography.bodyMedium, color = Gray, modifier = Modifier.width(48.dp))
    }
}

// gray description text under the chart
@Composable
fun HintText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = Gray)
}

@Composable
private fun NoDataMessage() {
    Column(modifier = Modifier.padding(vertical = 48.dp)) {
        Text("No sensor data", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        HintText("The phone may not have this sensor (check the list). The light sensor only sends data once the brightness changes.")
    }
}
