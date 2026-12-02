package pl.pwr.dioda.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import pl.pwr.dioda.firebase.rememberLed
import pl.pwr.dioda.torch.rememberTorch
import pl.pwr.dioda.ui.theme.Black
import pl.pwr.dioda.ui.theme.Gray
import pl.pwr.dioda.ui.theme.LedOn
import pl.pwr.dioda.ui.theme.LightGray

@Composable
fun LampScreen(onBack: () -> Unit) {
    val led = rememberLed()
    val torch = rememberTorch()

    // the torch follows the database state; key led?.on - the effect runs only when the state changes
    LaunchedEffect(led?.on) {
        if (led != null) torch?.set(led.on)
    }

    ScreenLayout(
        title = "Lamp",
        subtitle = "reads /led, drives the flashlight",
        onBack = onBack
    ) {
        if (led == null) {
            NoDataMessage(
                "No data from the database yet",
                "Check the Connection screen or turn the LED on in the Remote screen. Until someone toggles it, /led is empty."
            )
            return@ScreenLayout
        }

        Text(if (led.on) "on" else "off", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))

        Diode(
            on = led.on,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 48.dp)
                .aspectRatio(1f)
        )

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        ReadoutRow("Who", led.by)
        ReadoutRow("When", formatTime(led.at))
        ReadoutRow("Flashlight", if (torch == null) "none" else if (led.on) "on" else "off")
        HorizontalDivider()

        if (torch == null) {
            NoDataMessage(
                "This phone has no flash",
                "The LED lights up only on the screen. On a phone with a flash, the flashlight turns on too."
            )
        } else {
            Spacer(Modifier.height(12.dp))
            HintText("The flashlight turns off when you leave this screen, even if the LED in the database is on.")
        }
    }
}

// led seen from above: circle with an outline, when on it has a few fading circles around it as a glow
@Composable
private fun Diode(on: Boolean, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 4

        if (on) {
            // from the largest and faintest, each next one covers the previous one
            drawCircle(LedOn.copy(alpha = 0.10f), radius * 2.0f, center)
            drawCircle(LedOn.copy(alpha = 0.15f), radius * 1.6f, center)
            drawCircle(LedOn.copy(alpha = 0.25f), radius * 1.25f, center)
        }

        drawCircle(if (on) LedOn else LightGray, radius, center)
        drawCircle(if (on) Black else Gray, radius, center, style = Stroke(1.5.dp.toPx()))
    }
}
