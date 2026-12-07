package pl.pwr.dioda.screens

import android.os.Build
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import pl.pwr.dioda.firebase.getDatabaseUrl
import pl.pwr.dioda.firebase.rememberConnected
import pl.pwr.dioda.ui.theme.Black
import pl.pwr.dioda.ui.theme.Gray
import pl.pwr.dioda.ui.theme.Orange

@Composable
fun ConnectionScreen(onBack: () -> Unit) {
    val connected = rememberConnected()
    val databaseUrl = getDatabaseUrl()

    ScreenLayout(
        title = "Connection",
        subtitle = "Firebase Realtime Database, /.info/connected",
        onBack = onBack
    ) {
        val status = when (connected) {
            null -> "checking…"
            true -> "connected"
            false -> "no connection"
        }
        val color = if (connected == null) Gray else if (connected) Black else Orange
        Text(status, style = MaterialTheme.typography.headlineLarge, color = color)
        Spacer(Modifier.height(16.dp))

        HorizontalDivider()
        Text("Database URL", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 6.dp))
        Text(
            databaseUrl,
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier.padding(bottom = 6.dp)
        )
        HorizontalDivider()
        ReadoutRow("Phone", Build.MODEL)
        HorizontalDivider()

        Spacer(Modifier.height(12.dp))
        HintText(
            "The Firebase client keeps the connection to the database by itself and stores its state under the special path /.info/connected. " +
                "Turn on airplane mode and after a few seconds you will see “no connection”."
        )
    }
}
