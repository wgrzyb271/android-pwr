package pl.pwr.dioda.screens

import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import pl.pwr.dioda.firebase.rememberLed
import pl.pwr.dioda.ui.theme.Black
import pl.pwr.dioda.ui.theme.Gray
import pl.pwr.dioda.ui.theme.LedOn
import pl.pwr.dioda.ui.theme.LightGray

@Composable
fun LampScreen(onBack: () -> Unit) {
    val led = rememberLed()
    val cameraManager = LocalContext.current.getSystemService(CameraManager::class.java)
    val cameraId = remember {
        cameraManager.cameraIdList.firstOrNull { id ->
            val camera = cameraManager.getCameraCharacteristics(id)
            camera.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
    }

    LaunchedEffect(led?.on) {
        if (cameraId != null && led != null) cameraManager.setTorchMode(cameraId, led.on)
    }
    DisposableEffect(cameraId) {
        onDispose {
            if (cameraId != null) cameraManager.setTorchMode(cameraId, false)
        }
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

        Diode(led.on, Modifier.fillMaxWidth().padding(horizontal = 48.dp).aspectRatio(1f))

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        ReadoutRow("Who", led.by)
        ReadoutRow("When", formatTime(led.at))
        ReadoutRow("Flashlight", if (cameraId == null) "none" else if (led.on) "on" else "off")
        HorizontalDivider()

        if (cameraId == null) {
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

@Composable
private fun Diode(on: Boolean, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 4

        if (on) {
            // draw the glow from the outside in
            drawCircle(LedOn.copy(alpha = 0.10f), radius * 2.0f, center)
            drawCircle(LedOn.copy(alpha = 0.15f), radius * 1.6f, center)
            drawCircle(LedOn.copy(alpha = 0.25f), radius * 1.25f, center)
        }

        drawCircle(if (on) LedOn else LightGray, radius, center)
        drawCircle(if (on) Black else Gray, radius, center, style = Stroke(1.5.dp.toPx()))
    }
}
