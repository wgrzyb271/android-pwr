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
import com.google.firebase.Firebase
import com.google.firebase.database.database
import pl.pwr.dioda.firebase.rememberConnected
import pl.pwr.dioda.ui.theme.Black
import pl.pwr.dioda.ui.theme.Gray
import pl.pwr.dioda.ui.theme.Orange

@Composable
fun ConnectionScreen(onBack: () -> Unit) {
    val connected = rememberConnected()
    // adres bazy z google-services.json (firebase_url)
    val databaseUrl = Firebase.database.reference.toString()

    ScreenLayout(
        title = "Połączenie",
        subtitle = "Firebase Realtime Database, /.info/connected",
        onBack = onBack
    ) {
        val (status, color) = when (connected) {
            null -> "sprawdzam…" to Gray
            true -> "połączono" to Black
            false -> "brak połączenia" to Orange
        }
        Text(status, style = MaterialTheme.typography.headlineLarge, color = color)
        Spacer(Modifier.height(16.dp))

        HorizontalDivider()
        Text("Adres bazy", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 6.dp))
        // adres jest dlugi, wiec osobna linia zamiast ReadoutRow
        Text(
            databaseUrl,
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier.padding(bottom = 6.dp)
        )
        HorizontalDivider()
        ReadoutRow("Telefon", Build.MODEL)
        HorizontalDivider()

        Spacer(Modifier.height(12.dp))
        HintText(
            "Klient Firebase sam utrzymuje połączenie z bazą i zapisuje jego stan pod specjalną ścieżką /.info/connected. " +
                "Włącz tryb samolotowy, a po kilku sekundach pojawi się „brak połączenia”."
        )
    }
}
