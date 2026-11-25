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
import pl.pwr.sensory.ui.theme.InkMuted
import pl.pwr.sensory.ui.theme.SensoryTheme
import pl.pwr.sensory.ui.theme.Signal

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
        Text(
            "PROGRAMOWANIE MOBILNE – ANDROID",
            style = MaterialTheme.typography.labelMedium,
            color = InkMuted
        )
        Text("Politechnika Wrocławska", style = MaterialTheme.typography.labelSmall, color = InkMuted)

        Spacer(Modifier.weight(1f))

        Text(PROJECT_TITLE.uppercase(), style = MaterialTheme.typography.labelMedium, color = Signal)
        Spacer(Modifier.height(8.dp))
        Text(
            "Czujniki\nw telefonie",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = MaterialTheme.typography.headlineLarge.fontSize * 1.3f,
                lineHeight = MaterialTheme.typography.headlineLarge.lineHeight * 1.25f
            )
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Cztery ekrany, cztery sensory: akcelerometr, magnetometr, czujnik światła i żyroskop. " +
                "Każdy pokazany inaczej – wykres, kompas, miernik i słupki.",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(Modifier.height(32.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.onBackground, thickness = 1.dp)
        Spacer(Modifier.height(12.dp))
        Text("AUTOR", style = MaterialTheme.typography.labelMedium, color = InkMuted)
        Text("$AUTHOR_FIRST_NAME $AUTHOR_LAST_NAME", style = MaterialTheme.typography.titleLarge)

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onStartClick,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Przejdź do czujników  →", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StartScreenPreview() {
    SensoryTheme { StartScreen(onStartClick = {}) }
}
