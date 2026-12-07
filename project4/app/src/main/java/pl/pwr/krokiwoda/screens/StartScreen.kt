package pl.pwr.krokiwoda.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pl.pwr.krokiwoda.ui.theme.Gray
import pl.pwr.krokiwoda.ui.theme.KrokiWodaTheme

const val AUTHOR_FIRST_NAME = "Wojciech"
const val AUTHOR_LAST_NAME = "Grzybowski"
const val PROJECT_TITLE = "Steps and water"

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

        Text(PROJECT_TITLE, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(16.dp))
        Text(
            "The app counts today's steps with the phone's step sensor and lets you mark every glass of water you drink. " +
                "It reminds you to drink if you are below your daily goal.",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(Modifier.height(32.dp))
        Text("Author: $AUTHOR_FIRST_NAME $AUTHOR_LAST_NAME", style = MaterialTheme.typography.titleMedium)
        Text("Mobile programming - Android, Wrocław University of Science and Technology", style = MaterialTheme.typography.bodyMedium, color = Gray)

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onStartClick,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Next", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StartScreenPreview() {
    KrokiWodaTheme { StartScreen(onStartClick = {}) }
}
