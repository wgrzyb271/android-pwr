package pl.pwr.krokiwoda.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import pl.pwr.krokiwoda.data.*
import pl.pwr.krokiwoda.ui.theme.Black
import pl.pwr.krokiwoda.ui.theme.Orange

@Composable
fun WaterScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val goal = getWaterGoalMl(context)
    var water by remember { mutableStateOf(getWater(context, today())) }
    var canUndo by remember { mutableStateOf(canUndoWater(context)) }

    fun refresh() {
        water = getWater(context, today())
        canUndo = canUndoWater(context)
    }

    ScreenLayout(title = "Water", subtitle = "mark what you drank today", onBack = onBack) {
        Text("$water / $goal ml", style = MaterialTheme.typography.headlineLarge)
        if (water >= goal) {
            HintText("Daily goal reached!")
        }

        Spacer(Modifier.height(16.dp))
        WaterGlass(
            fill = (water.toFloat() / goal).coerceAtMost(1f),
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

// glass = a trapezoid outline, the water = an orange rectangle cut to the glass shape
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
