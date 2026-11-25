package pl.pwr.sensory.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pl.pwr.sensory.ui.theme.Gray
import pl.pwr.sensory.ui.theme.Orange
import pl.pwr.sensory.ui.theme.SensoryTheme

const val AUTHOR_FIRST_NAME = "Wojciech"
const val AUTHOR_LAST_NAME = "Grzybowski"
const val PROJECT_TITLE = "Projekt 2: Sensory"

@Composable
fun StartScreen(onStartClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(24.dp)
    ) {
        Text("Programowanie mobilne - Android, PWr", style = MaterialTheme.typography.labelMedium, color = Gray)

        Spacer(Modifier.height(64.dp))

        Text(PROJECT_TITLE, style = MaterialTheme.typography.titleMedium, color = Orange)
        Spacer(Modifier.height(4.dp))
        Text("Czujniki w telefonie", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(16.dp))
        Text(
            "Aplikacja pokazuje dane z akcelerometru, magnetometru, czujnika światła i żyroskopu. " +
                "Każdy sensor ma osobny ekran.",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(Modifier.height(32.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.onBackground, thickness = 1.dp)
        Spacer(Modifier.height(12.dp))
        Text("AUTOR", style = MaterialTheme.typography.labelMedium, color = Gray)
        Text("$AUTHOR_FIRST_NAME $AUTHOR_LAST_NAME", style = MaterialTheme.typography.titleLarge)

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onStartClick,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("DALEJ", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StartScreenPreview() {
    SensoryTheme { StartScreen(onStartClick = {}) }
}
