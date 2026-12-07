package pl.pwr.krokiwoda.sensors

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import pl.pwr.krokiwoda.data.getSteps
import pl.pwr.krokiwoda.data.saveSteps
import pl.pwr.krokiwoda.data.today
import kotlin.math.sqrt

// at most one accelerometer step every 0.3 s, so one shake doesn't count twice
private const val STEP_INTERVAL_NANOS = 300_000_000L

// sensorType = the sensor that is really listening, null when none could be registered
data class StepReading(
    val steps: Int,
    val sensorType: Int?,
    val requestPermission: (() -> Unit)?
)

@Composable
fun rememberSteps(): StepReading {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(SensorManager::class.java) }
    val stepSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) }
    val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    var steps by remember { mutableStateOf(getSteps(context, today())) }
    var lastStepAt by remember { mutableStateOf(-STEP_INTERVAL_NANOS) }
    var usedSensorType by remember { mutableStateOf<Int?>(null) }
    var permissionGranted by remember { mutableStateOf(hasStepPermission(context)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permissionGranted = it
    }
    val requestPermission: (() -> Unit)? = if (stepSensor != null && !permissionGranted) {
        { launcher.launch(Manifest.permission.ACTIVITY_RECOGNITION) }
    } else null

    // ask right away, so the user doesn't have to find the button
    LaunchedEffect(Unit) {
        requestPermission?.invoke()
    }

    // without the permission the step sensor sends nothing, so the accelerometer is used instead
    val sensor = (if (permissionGranted) stepSensor else null) ?: accelerometer
    LifecycleResumeEffect(sensor) {
        permissionGranted = hasStepPermission(context)
        steps = getSteps(context, today())
        var wasAbove: Boolean? = null
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_STEP_COUNTER) {
                    steps = saveCounterReading(context, event.values[0])
                    return
                }

                // a step = the acceleration goes above 11.5 m/s² (a bit more than gravity)
                val (x, y, z) = event.values
                val above = sqrt(x * x + y * y + z * z) > 11.5f
                val crossedUp = wasAbove == false && above
                wasAbove = above

                // read today() every time, so after midnight the screen shows the new day
                val date = today()
                var total = getSteps(context, date)
                if (crossedUp && event.timestamp - lastStepAt >= STEP_INTERVAL_NANOS) {
                    total += 1
                    saveSteps(context, date, total)
                    lastStepAt = event.timestamp
                    // these steps are already counted, so the step sensor has to start from a new baseline
                    forgetCounterReading(context)
                }
                steps = total
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        // registerListener returns false when the sensor can't be used - then try the accelerometer
        usedSensorType = when {
            sensor != null && (sensor.type != Sensor.TYPE_STEP_COUNTER || permissionGranted) &&
                sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME) -> sensor.type
            accelerometer != null &&
                sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_GAME) -> accelerometer.type
            else -> null
        }

        onPauseOrDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    return StepReading(steps, usedSensorType, requestPermission)
}

private fun hasStepPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACTIVITY_RECOGNITION
    ) == PackageManager.PERMISSION_GRANTED

private fun stepSensorPrefs(context: Context) =
    context.getSharedPreferences("step_sensor", Context.MODE_PRIVATE)

// the step sensor counts from the last reboot, so only the difference to the last reading is added
private fun saveCounterReading(context: Context, raw: Float): Int {
    val date = today()
    val prefs = stepSensorPrefs(context)
    val lastRaw = prefs.getFloat("lastRaw", 0f)
    // number of phone starts - it changes after every reboot
    val bootCount = Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, 0)

    val delta = when {
        // first reading or a new day: this reading is only the baseline
        !prefs.contains("lastRaw") || prefs.getString("lastRawDate", null) != date -> 0
        // after a reboot the sensor starts from 0, so the whole reading is new steps
        // (no saved boot count = the same boot, so nothing is added twice)
        prefs.getInt("bootCount", bootCount) != bootCount -> raw.toInt()
        raw >= lastRaw -> (raw - lastRaw).toInt()
        // the sensor went back below the last reading, so it was reset anyway
        else -> raw.toInt()
    }
    val total = getSteps(context, date) + delta
    saveSteps(context, date, total)
    prefs.edit()
        .putFloat("lastRaw", raw)
        .putString("lastRawDate", date)
        .putInt("bootCount", bootCount)
        .apply()
    return total
}

private fun forgetCounterReading(context: Context) {
    stepSensorPrefs(context).edit().remove("lastRaw").apply()
}
