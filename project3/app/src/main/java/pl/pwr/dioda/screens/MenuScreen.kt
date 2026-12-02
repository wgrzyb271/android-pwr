package pl.pwr.dioda.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pl.pwr.dioda.ui.theme.Gray

// one entry = one screen in the app
data class MenuEntry(
    val name: String,
    val description: String,
    val route: String
)

val menuEntries = listOf(
    MenuEntry("Connection", "whether the app can reach Firebase", "connection"),
    MenuEntry("Remote", "turns the LED on and off", "remote"),
    MenuEntry("Lamp", "shows the LED and turns on the flashlight", "lamp"),
    MenuEntry("History", "who toggled the LED and when", "history"),
)

@Composable
fun MenuScreen(onOpen: (route: String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Text("Choose a screen", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(24.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.onBackground)

        for (entry in menuEntries) {
            MenuRow(entry = entry, onClick = { onOpen(entry.route) })
            HorizontalDivider()
        }

        Spacer(Modifier.height(16.dp))
        HintText("The remote and the lamp can run on two different phones. The LED state is stored in the database, not on the phone.")
    }
}

@Composable
private fun MenuRow(entry: MenuEntry, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(entry.name, style = MaterialTheme.typography.titleLarge)
            Text(entry.description, style = MaterialTheme.typography.bodyMedium, color = Gray)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Gray)
    }
}
