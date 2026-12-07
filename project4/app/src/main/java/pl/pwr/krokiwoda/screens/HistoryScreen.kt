package pl.pwr.krokiwoda.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import pl.pwr.krokiwoda.data.Day
import pl.pwr.krokiwoda.data.getStepGoal
import pl.pwr.krokiwoda.data.getWaterGoalMl
import pl.pwr.krokiwoda.data.lastDays
import pl.pwr.krokiwoda.ui.theme.Black
import pl.pwr.krokiwoda.ui.theme.Gray
import pl.pwr.krokiwoda.ui.theme.LightGray
import pl.pwr.krokiwoda.ui.theme.Orange
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val historyDate = DateTimeFormatter.ofPattern("dd.MM")
private val chartDay = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH)

@Composable
fun HistoryScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var days by remember { mutableStateOf(lastDays(context)) }
    var stepGoal by remember { mutableStateOf(getStepGoal(context)) }
    var waterGoal by remember { mutableStateOf(getWaterGoalMl(context)) }

    // read again on every resume - new day, new goals
    LifecycleResumeEffect(context) {
        days = lastDays(context)
        stepGoal = getStepGoal(context)
        waterGoal = getWaterGoalMl(context)
        onPauseOrDispose {}
    }

    ScreenLayout(
        title = "History",
        subtitle = "last 7 days",
        onBack = onBack
    ) {
        if (days.all { it.steps == 0 && it.waterMl == 0 }) {
            NoDataMessage("History is empty", "Walk with your phone or log a drink to see it here. Keep the Steps screen open to count accelerometer steps.")
            return@ScreenLayout
        }

        HistoryChart("Steps", days, days.map { it.steps }, stepGoal)
        Spacer(Modifier.height(20.dp))
        HistoryChart("Water (ml)", days, days.map { it.waterMl }, waterGoal)
        Spacer(Modifier.height(20.dp))

        HorizontalDivider()
        for (day in days.asReversed()) {
            val date = LocalDate.parse(day.date).format(historyDate)
            ReadoutRow(date, "${day.steps} steps · ${day.waterMl} ml")
            HorizontalDivider()
        }
    }
}

@Composable
private fun HistoryChart(title: String, days: List<Day>, values: List<Int>, goal: Int) {
    Text(title, style = MaterialTheme.typography.titleLarge)
    HintText("Daily goal $goal")

    val maximum = maxOf(1, goal, values.max())
    // lastDays ends with today, even when today's totals are zero
    val todayIndex = days.lastIndex
    Canvas(Modifier.fillMaxWidth().height(100.dp)) {
        val columnWidth = size.width / days.size
        val baseline = size.height - 1.dp.toPx()
        val chartHeight = baseline - 8.dp.toPx()

        drawRect(
            color = Orange.copy(alpha = 0.12f),
            topLeft = Offset(columnWidth * todayIndex, 0f),
            size = Size(columnWidth, baseline)
        )
        for ((index, value) in values.withIndex()) {
            val barHeight = chartHeight * value / maximum
            drawRect(
                color = if (index == todayIndex) Orange else Gray.copy(alpha = 0.75f),
                topLeft = Offset(columnWidth * (index + 0.2f), baseline - barHeight),
                size = Size(columnWidth * 0.6f, barHeight)
            )
        }
        drawLine(LightGray, Offset(0f, baseline), Offset(size.width, baseline), 1.dp.toPx())

        val goalY = baseline - chartHeight * goal / maximum
        drawLine(
            color = Black,
            start = Offset(0f, goalY),
            end = Offset(size.width, goalY),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))
        )
    }
    Row(Modifier.fillMaxWidth()) {
        for ((index, day) in days.withIndex()) {
            val isToday = index == todayIndex
            Text(
                LocalDate.parse(day.date).format(chartDay),
                modifier = Modifier.weight(1f).padding(top = 4.dp).semantics {
                    if (isToday) stateDescription = "Today"
                },
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}
