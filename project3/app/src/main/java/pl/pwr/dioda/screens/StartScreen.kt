package pl.pwr.dioda.screens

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
import pl.pwr.dioda.ui.theme.Gray
import pl.pwr.dioda.ui.theme.DiodaTheme

const val AUTHOR_FIRST_NAME = "Wojciech"
const val AUTHOR_LAST_NAME = "Grzybowski"
const val PROJECT_TITLE = "Project 3: Network transfer"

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
            "A remote and a lamp connected through Firebase Realtime Database. " +
                "One phone turns the LED on and off, the other reads its state from the database and turns on the flashlight.",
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
    DiodaTheme { StartScreen(onStartClick = {}) }
}
