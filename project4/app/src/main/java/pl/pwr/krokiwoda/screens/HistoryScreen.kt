package pl.pwr.krokiwoda.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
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
    val todayIndex = days.lastIndex // the list ends with today
    Canvas(Modifier.fillMaxWidth().height(100.dp)) {
        val columnWidth = size.width / days.size
        val baseline = size.height - 1.dp.toPx()
        val chartHeight = baseline - 8.dp.toPx()

        // light background behind today's column
        drawRect(Orange.copy(alpha = 0.12f), Offset(columnWidth * todayIndex, 0f), Size(columnWidth, baseline))
        for ((index, value) in values.withIndex()) {
            val barHeight = chartHeight * value / maximum
            val color = if (index == todayIndex) Orange else Gray.copy(alpha = 0.75f)
            drawRect(color, Offset(columnWidth * (index + 0.2f), baseline - barHeight), Size(columnWidth * 0.6f, barHeight))
        }
        drawLine(LightGray, Offset(0f, baseline), Offset(size.width, baseline), 1.dp.toPx())

        val goalY = baseline - chartHeight * goal / maximum
        val dashes = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))
        drawLine(Black, Offset(0f, goalY), Offset(size.width, goalY), 1.dp.toPx(), pathEffect = dashes)
    }
    Row(Modifier.fillMaxWidth()) {
        for ((index, day) in days.withIndex()) {
            Text(
                LocalDate.parse(day.date).format(DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH)),
                modifier = Modifier.weight(1f).padding(top = 4.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (index == todayIndex) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}
