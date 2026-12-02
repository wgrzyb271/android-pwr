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

// jeden wpis = jeden ekran w aplikacji
data class MenuEntry(
    val name: String,
    val description: String,
    val route: String
)

val menuEntries = listOf(
    MenuEntry("Połączenie", "czy aplikacja widzi bazę Firebase", "connection"),
    MenuEntry("Pilot", "zapala i gasi diodę", "remote"),
    MenuEntry("Lampa", "pokazuje diodę i włącza latarkę", "lamp"),
    MenuEntry("Historia", "kto i kiedy przełączył diodę", "history"),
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
        Text("Wybierz ekran", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(24.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.onBackground)

        for (entry in menuEntries) {
            MenuRow(entry = entry, onClick = { onOpen(entry.route) })
            HorizontalDivider()
        }

        Spacer(Modifier.height(16.dp))
        HintText("Pilot i lampa mogą działać na dwóch różnych telefonach. Stan diody jest zapisany w bazie, a nie w telefonie.")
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
