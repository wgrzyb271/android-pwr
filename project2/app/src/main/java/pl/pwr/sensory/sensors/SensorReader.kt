package pl.pwr.sensory.sensors

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect

// Returns the latest sensor values (event.values) or null if nothing has arrived yet
// or the phone doesn't have that sensor.
@Composable
fun rememberSensorValues(sensorType: Int): FloatArray? {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(SensorManager::class.java) }
    var values by remember { mutableStateOf<FloatArray?>(null) }

    // the listener only runs while the screen is visible: register in onResume, unregister in onPause
    LifecycleResumeEffect(sensorType) {
        val sensor = sensorManager.getDefaultSensor(sensorType)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                // clone(), because the system reuses the same array for later events
                values = event.values.clone()
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (sensor != null) {
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        }

        onPauseOrDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    return values
}
