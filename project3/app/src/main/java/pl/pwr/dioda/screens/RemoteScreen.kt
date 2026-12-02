package pl.pwr.dioda.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pl.pwr.dioda.firebase.rememberLed
import pl.pwr.dioda.firebase.setLed
import pl.pwr.dioda.ui.theme.Background
import pl.pwr.dioda.ui.theme.Black
import pl.pwr.dioda.ui.theme.Orange

@Composable
fun RemoteScreen(onBack: () -> Unit) {
    val led = rememberLed()
    // the button toggles the state read from the database, not one kept on the phone -
    // this way two remotes don't get out of sync
    val on = led?.on ?: false

    ScreenLayout(
        title = "Remote",
        subtitle = "writes the LED state to /led",
        onBack = onBack
    ) {
        Button(
            onClick = { setLed(!on) },
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (on) Black else Orange,
                contentColor = Background
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
        ) {
            Text(if (on) "Turn off" else "Turn on", style = MaterialTheme.typography.headlineLarge)
        }

        Spacer(Modifier.height(24.dp))
        Text("Database state", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        HorizontalDivider()
        ReadoutRow("LED", if (led == null) "–" else if (led.on) "on" else "off")
        ReadoutRow("Who", led?.by ?: "–")
        ReadoutRow("When", if (led == null) "–" else formatTime(led.at))
        HorizontalDivider()

        Spacer(Modifier.height(12.dp))
        HintText(
            "The state below the button is read back from the database, so you can see the write went through. " +
                "The Lamp screen can be open on another phone - it changes at the same moment."
        )
    }
}
