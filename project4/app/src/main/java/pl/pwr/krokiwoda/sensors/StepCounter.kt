package pl.pwr.krokiwoda.sensors

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.*
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import pl.pwr.krokiwoda.data.*
import kotlin.math.sqrt

// m/s², a bit more than gravity (9.8)
private const val STEP_THRESHOLD = 11.5f
// 0.3 s, so one shake doesn't count twice
private const val MIN_STEP_GAP_NS = 300_000_000L

// sensorType is null when the phone has no usable sensor
data class StepReading(
    val steps: Int,
    val sensorType: Int?,
    val needsPermission: Boolean,
    val requestPermission: () -> Unit
)

@Composable
fun rememberSteps(): StepReading {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(SensorManager::class.java) }
    val stepSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) }
    val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    var steps by remember { mutableStateOf(getSteps(context, today())) }
    var permissionGranted by remember { mutableStateOf(hasStepPermission(context)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionGranted = granted
    }
    val needsPermission = stepSensor != null && !permissionGranted
    val requestPermission = { launcher.launch(Manifest.permission.ACTIVITY_RECOGNITION) }

    // ask right away, so the user doesn't have to find the button
    LaunchedEffect(Unit) {
        if (needsPermission) requestPermission()
    }

    // without the permission the step sensor sends nothing, so the accelerometer is used instead
    val sensor = if (stepSensor != null && permissionGranted) stepSensor else accelerometer
    val detector = remember { StepDetector() }
    if (sensor != null) {
        ListenToSensor(sensor) { event ->
            if (sensor.type == Sensor.TYPE_STEP_COUNTER) {
                steps = addCounterReading(context, event.values[0])
            } else if (detector.isStep(event)) {
                steps = getSteps(context, today()) + 1
                saveSteps(context, today(), steps)
            }
        }
    }

    return StepReading(steps, sensor?.type, needsPermission, requestPermission)
}

// listens only while the screen is active, to save the battery
@Composable
private fun ListenToSensor(sensor: Sensor, onReading: (SensorEvent) -> Unit) {
    val sensorManager = LocalContext.current.getSystemService(SensorManager::class.java)
    LifecycleResumeEffect(sensor) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) = onReading(event)
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        onPauseOrDispose { sensorManager.unregisterListener(listener) }
    }
}

private class StepDetector {
    private var wasAbove = false
    private var lastStepTime = 0L

    // a step = the moment when the acceleration goes above the threshold
    fun isStep(event: SensorEvent): Boolean {
        val (x, y, z) = event.values
        val above = sqrt(x * x + y * y + z * z) > STEP_THRESHOLD
        val step = above && !wasAbove && event.timestamp - lastStepTime > MIN_STEP_GAP_NS
        if (step) lastStepTime = event.timestamp
        wasAbove = above
        return step
    }
}

// the permission exists only since Android 10
private fun hasStepPermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return true
    return context.checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED
}

// the step sensor gives a running total, so only the difference to the last reading is added
private fun addCounterReading(context: Context, raw: Float): Int {
    val date = today()
    val prefs = context.getSharedPreferences("step_sensor", Context.MODE_PRIVATE)
    val lastRaw = prefs.getFloat("lastRaw", 0f)

    val newSteps = when {
        // first reading or a new day: only the starting point
        prefs.getString("lastRawDate", null) != date -> 0
        raw < lastRaw -> raw.toInt() // the phone was restarted, the sensor started again from 0
        else -> (raw - lastRaw).toInt()
    }

    val total = getSteps(context, date) + newSteps
    saveSteps(context, date, total)
    prefs.edit().putFloat("lastRaw", raw).putString("lastRawDate", date).apply()
    return total
}
