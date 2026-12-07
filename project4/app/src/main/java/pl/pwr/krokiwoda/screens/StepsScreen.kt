package pl.pwr.krokiwoda.screens

import android.hardware.Sensor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import pl.pwr.krokiwoda.data.getStepGoal
import pl.pwr.krokiwoda.sensors.rememberSteps
import pl.pwr.krokiwoda.ui.theme.LightGray
import pl.pwr.krokiwoda.ui.theme.Orange

@Composable
fun StepsScreen(onBack: () -> Unit) {
    val reading = rememberSteps()
    val goal = getStepGoal(LocalContext.current).coerceAtLeast(1)
    val source = when (reading.sensorType) {
        Sensor.TYPE_STEP_COUNTER -> "step sensor"
        Sensor.TYPE_ACCELEROMETER -> "accelerometer – estimate"
        else -> "no sensor available"
    }

    ScreenLayout(
        title = "Steps",
        subtitle = "today's steps and the daily goal",
        onBack = onBack
    ) {
        Text("${reading.steps} steps", style = MaterialTheme.typography.headlineLarge)
        StepGoalRing(
            progress = reading.steps.toFloat() / goal,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        ReadoutRow("Goal", "$goal steps")
        ReadoutRow("Source", source)
        HorizontalDivider()

        if (reading.requestPermission != null) {
            Spacer(Modifier.height(12.dp))
            HintText("Allow physical activity access to use the step sensor.")
            Button(onClick = reading.requestPermission, shape = MaterialTheme.shapes.small) {
                Text("Grant")
            }
        }

        Spacer(Modifier.height(12.dp))
        // the accelerometer is only read while this screen is open
        if (reading.sensorType == Sensor.TYPE_ACCELEROMETER) {
            HintText("Keep the Steps screen open to count accelerometer steps.")
        } else {
            HintText("Steps only count while the app can read the sensor.")
        }
    }
}

@Composable
private fun StepGoalRing(progress: Float, modifier: Modifier) {
    Box(modifier = modifier.size(184.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize().padding(6.dp)) {
            val stroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(LightGray, radius = size.minDimension / 2, style = stroke)
            drawArc(
                color = Orange,
                startAngle = -90f,
                sweepAngle = progress.coerceIn(0f, 1f) * 360f,
                useCenter = false,
                style = stroke
            )
        }
        Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleLarge)
    }
}
