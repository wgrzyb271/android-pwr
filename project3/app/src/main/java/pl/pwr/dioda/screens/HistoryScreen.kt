package pl.pwr.dioda.screens

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pl.pwr.dioda.firebase.Led
import pl.pwr.dioda.firebase.rememberHistory
import pl.pwr.dioda.ui.theme.Gray
import pl.pwr.dioda.ui.theme.Orange

@Composable
fun HistoryScreen(onBack: () -> Unit) {
    val history = rememberHistory()

    ScreenLayout(
        title = "History",
        subtitle = "last 20 entries from /history",
        onBack = onBack
    ) {
        if (history.isEmpty()) {
            NoDataMessage(
                "History is empty",
                "Each press of the button on the Remote screen adds a new entry here."
            )
            return@ScreenLayout
        }

        for (entry in history) {
            HistoryRow(entry)
            HorizontalDivider()
        }
    }
}

@Composable
private fun HistoryRow(entry: Led) {
    val monospace = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(formatTime(entry.at), style = monospace)
        // fixed width, so the model column starts at the same place in every row
        Text(
            if (entry.on) "ON" else "OFF",
            style = monospace,
            color = if (entry.on) Orange else Gray,
            modifier = Modifier
                .padding(start = 16.dp)
                .width(48.dp)
        )
        Text(
            entry.by,
            style = MaterialTheme.typography.bodyMedium,
            color = Gray,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}
