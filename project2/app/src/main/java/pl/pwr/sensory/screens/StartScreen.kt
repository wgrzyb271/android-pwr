package pl.pwr.sensory.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pl.pwr.sensory.ui.theme.Gray
import pl.pwr.sensory.ui.theme.SensoryTheme

@Composable
fun StartScreen(onStartClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(24.dp)
    ) {
        Spacer(Modifier.height(48.dp))

        Text("Project 2: Sensors", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(16.dp))
        Text(
            "The app shows data from the accelerometer, magnetometer, light sensor and gyroscope. " +
                "Each sensor has its own screen and a different way of showing the data.",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(Modifier.height(32.dp))
        Text("Author: Wojciech Grzybowski", style = MaterialTheme.typography.titleMedium)
        Text("Mobile programming - Android, Wrocław University of Science and Technology", style = MaterialTheme.typography.bodyMedium, color = Gray)

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onStartClick,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("Next", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StartScreenPreview() {
    SensoryTheme { StartScreen(onStartClick = {}) }
}
