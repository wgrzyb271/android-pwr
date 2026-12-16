package pl.pwr.krokiwoda.screens

import android.hardware.Sensor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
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
    val goal = getStepGoal(LocalContext.current)
    val progress = reading.steps.toFloat() / goal
    val source = when (reading.sensorType) {
        Sensor.TYPE_STEP_COUNTER -> "step sensor"
        Sensor.TYPE_ACCELEROMETER -> "accelerometer – estimate"
        else -> "no sensor available"
    }

    ScreenLayout(title = "Steps", subtitle = "today's steps and the daily goal", onBack = onBack) {
        Text("${reading.steps} steps", style = MaterialTheme.typography.headlineLarge)

        ProgressRing(progress, Modifier.align(Alignment.CenterHorizontally))

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        ReadoutRow("Goal", "$goal steps")
        ReadoutRow("Source", source)
        HorizontalDivider()

        if (reading.needsPermission) {
            Spacer(Modifier.height(12.dp))
            HintText("Allow physical activity access to use the step sensor.")
            Button(onClick = reading.requestPermission, shape = MaterialTheme.shapes.small) {
                Text("Grant")
            }
        }
    }
}

// ring: gray full circle, orange arc for the part of the goal already done
@Composable
private fun ProgressRing(progress: Float, modifier: Modifier) {
    Box(modifier.size(184.dp), contentAlignment = Alignment.Center) {
        // padding = half of the line width, so the ring isn't cut off
        Canvas(Modifier.matchParentSize().padding(6.dp)) {
            val stroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(LightGray, style = stroke)
            // -90 = start at the top
            drawArc(Orange, startAngle = -90f, sweepAngle = progress.coerceAtMost(1f) * 360f, useCenter = false, style = stroke)
        }
        Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleLarge)
    }
}
