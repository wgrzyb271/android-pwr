package pl.pwr.sensory.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect

fun getSensorManager(context: Context): SensorManager =
    context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

fun hasSensor(context: Context, sensorType: Int): Boolean =
    getSensorManager(context).getDefaultSensor(sensorType) != null

/**
 * Zwraca ostatnie wartosci z sensora (event.values) albo null, jesli jeszcze nic nie przyszlo.
 * Listener jest rejestrowany gdy ekran jest widoczny (onResume)
 * i wyrejestrowany przy onPause albo po wyjsciu z ekranu - zeby nie zjadac baterii.
 */
@Composable
fun rememberSensorValues(sensorType: Int): FloatArray? {
    val context = LocalContext.current
    val sensorManager = remember { getSensorManager(context) }
    val sensor = remember(sensorType) { sensorManager.getDefaultSensor(sensorType) }

    var values by remember { mutableStateOf<FloatArray?>(null) }

    LifecycleResumeEffect(sensor) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                // clone(), bo system uzywa tej samej tablicy przy kolejnych zdarzeniach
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
