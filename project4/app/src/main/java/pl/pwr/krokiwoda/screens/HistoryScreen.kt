package pl.pwr.krokiwoda.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pl.pwr.krokiwoda.data.*
import pl.pwr.krokiwoda.ui.theme.Black
import pl.pwr.krokiwoda.ui.theme.Gray
import pl.pwr.krokiwoda.ui.theme.LightGray
import pl.pwr.krokiwoda.ui.theme.Orange
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HistoryScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val days = lastDays(context)

    ScreenLayout(title = "History", subtitle = "last 7 days", onBack = onBack) {
        if (days.all { it.steps == 0 && it.waterMl == 0 }) {
            Spacer(Modifier.height(24.dp))
            Text("History is empty", style = MaterialTheme.typography.titleMedium)
            HintText("Walk with your phone or log a drink to see it here.")
            return@ScreenLayout
        }

        HistoryChart("Steps", days, days.map { it.steps }, getStepGoal(context))
        Spacer(Modifier.height(20.dp))
        HistoryChart("Water (ml)", days, days.map { it.waterMl }, getWaterGoalMl(context))
        Spacer(Modifier.height(20.dp))

        HorizontalDivider()
        for (day in days.reversed()) {
            val date = LocalDate.parse(day.date).format(DateTimeFormatter.ofPattern("dd.MM"))
            ReadoutRow(date, "${day.steps} steps · ${day.waterMl} ml")
            HorizontalDivider()
        }
    }
}

// bar chart: one bar per day, today in orange, dashed line = the daily goal
@Composable
private fun HistoryChart(title: String, days: List<Day>, values: List<Int>, goal: Int) {
    Text(title, style = MaterialTheme.typography.titleLarge)
    HintText("Daily goal $goal")

    val maximum = maxOf(goal, values.max())
    Canvas(Modifier.fillMaxWidth().height(100.dp)) {
        val baseline = size.height - 1.dp.toPx()
        // 8 dp of free space at the top
        val chartHeight = baseline - 8.dp.toPx()
        drawBars(values, maximum, baseline, chartHeight)
        drawGoalLine(baseline - chartHeight * goal / maximum)
    }
    DayLabels(days)
}

// today's background, the bars and the bottom line
private fun DrawScope.drawBars(values: List<Int>, maximum: Int, baseline: Float, chartHeight: Float) {
    val columnWidth = size.width / values.size
    val todayIndex = values.lastIndex // the list ends with today
    // light background behind today's column
    drawRect(Orange.copy(alpha = 0.12f), Offset(columnWidth * todayIndex, 0f), Size(columnWidth, baseline))
    for ((index, value) in values.withIndex()) {
        val barHeight = chartHeight * value / maximum
        val color = if (index == todayIndex) Orange else Gray.copy(alpha = 0.75f)
        // a bar takes 60% of the column, 20% is free on each side
        drawRect(color, Offset(columnWidth * (index + 0.2f), baseline - barHeight), Size(columnWidth * 0.6f, barHeight))
    }
    drawLine(LightGray, Offset(0f, baseline), Offset(size.width, baseline), 1.dp.toPx())
}

private fun DrawScope.drawGoalLine(goalY: Float) {
    val dashes = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))
    drawLine(Black, Offset(0f, goalY), Offset(size.width, goalY), 1.dp.toPx(), pathEffect = dashes)
}

@Composable
private fun DayLabels(days: List<Day>) {
    Row(Modifier.fillMaxWidth()) {
        for ((index, day) in days.withIndex()) {
            Text(
                LocalDate.parse(day.date).format(DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH)),
                modifier = Modifier.weight(1f).padding(top = 4.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (index == days.lastIndex) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}
