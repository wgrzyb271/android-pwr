package pl.pwr.krokiwoda.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import pl.pwr.krokiwoda.data.addWater
import pl.pwr.krokiwoda.data.canUndoWater
import pl.pwr.krokiwoda.data.getWater
import pl.pwr.krokiwoda.data.getWaterGoalMl
import pl.pwr.krokiwoda.data.today
import pl.pwr.krokiwoda.data.undoWater
import pl.pwr.krokiwoda.ui.theme.Black
import pl.pwr.krokiwoda.ui.theme.Orange

@Composable
fun WaterScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var water by remember { mutableStateOf(getWater(context, today())) }
    var goal by remember { mutableStateOf(getWaterGoalMl(context)) }
    var canUndo by remember { mutableStateOf(canUndoWater(context)) }

    // today() is read again every time, so after midnight the screen shows the new day
    fun refresh() {
        water = getWater(context, today())
        goal = getWaterGoalMl(context)
        canUndo = canUndoWater(context)
    }

    // the goal could have been changed in Settings
    LifecycleResumeEffect(context) {
        refresh()
        onPauseOrDispose {}
    }

    ScreenLayout(
        title = "Water",
        subtitle = "mark what you drank today",
        onBack = onBack
    ) {
        Text("$water / $goal ml", style = MaterialTheme.typography.headlineLarge)
        if (goal > 0 && water >= goal) {
            HintText("Daily goal reached!")
        }

        Spacer(Modifier.height(16.dp))
        WaterGlass(
            fill = (water.toFloat() / goal.coerceAtLeast(1)).coerceIn(0f, 1f),
            modifier = Modifier.align(Alignment.CenterHorizontally).width(160.dp).height(180.dp)
        )
        Spacer(Modifier.height(16.dp))

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (portion in listOf(150, 250, 500)) {
                Button(shape = MaterialTheme.shapes.small, onClick = {
                    addWater(context, portion)
                    refresh()
                }) {
                    Text("+$portion ml")
                }
            }
        }
        OutlinedButton(shape = MaterialTheme.shapes.small, enabled = canUndo, onClick = {
            undoWater(context)
            refresh()
        }) {
            Text("Undo")
        }
    }
}

@Composable
private fun WaterGlass(fill: Float, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val top = 8.dp.toPx()
        val bottom = size.height - top
        val waterHeight = (bottom - top) * fill
        val glass = Path().apply {
            moveTo(size.width * 0.1f, top)
            lineTo(size.width * 0.22f, bottom)
            lineTo(size.width * 0.78f, bottom)
            lineTo(size.width * 0.9f, top)
        }

        clipPath(glass) {
            drawRect(Orange, Offset(0f, bottom - waterHeight), Size(size.width, waterHeight))
        }
        drawPath(glass, Black, style = Stroke(2.dp.toPx()))
    }
}
