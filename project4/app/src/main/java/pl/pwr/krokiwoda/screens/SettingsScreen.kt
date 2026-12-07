package pl.pwr.krokiwoda.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import pl.pwr.krokiwoda.data.*
import pl.pwr.krokiwoda.reminder.*
import pl.pwr.krokiwoda.ui.theme.Background
import pl.pwr.krokiwoda.ui.theme.Gray
import pl.pwr.krokiwoda.ui.theme.LightGray
import pl.pwr.krokiwoda.ui.theme.Orange
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var stepGoal by remember { mutableStateOf(getStepGoal(context)) }
    var waterGoal by remember { mutableStateOf(getWaterGoalMl(context)) }
    var remindersOn by remember { mutableStateOf(getRemindersOn(context)) }
    var everyHours by remember { mutableStateOf(getReminderEveryHours(context)) }
    var denied by remember { mutableStateOf(false) }

    fun switchReminders(on: Boolean) {
        remindersOn = on
        setRemindersOn(context, on)
        if (on) scheduleReminder(context) else cancelReminder(context)
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        denied = !granted
        if (granted) switchReminders(true)
    }

    ScreenLayout(title = "Settings", subtitle = "goals and reminders", onBack = onBack) {
        GoalSlider("Step goal", stepGoal, "steps", 1000, 20000, 500) {
            stepGoal = it
            setStepGoal(context, it)
        }
        GoalSlider("Water goal", waterGoal, "ml", 500, 4000, 250) {
            waterGoal = it
            setWaterGoalMl(context, it)
        }
        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Reminders", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            Switch(
                checked = remindersOn,
                onCheckedChange = { on ->
                    // since Android 13 the user has to allow notifications first
                    if (on && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        switchReminders(on)
                    }
                },
                // the default "off" colors are so pale the switch is hard to see
                colors = SwitchDefaults.colors(uncheckedThumbColor = Gray, uncheckedTrackColor = Background, uncheckedBorderColor = Gray)
            )
        }
        if (denied) {
            Text("Allow notifications in the phone settings to get reminders.", color = Orange)
        }

        Spacer(Modifier.height(8.dp))
        Text("Every $everyHours ${if (everyHours == 1) "hour" else "hours"}", style = MaterialTheme.typography.bodyLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (hours in 1..4) {
                FilterChip(
                    selected = hours == everyHours,
                    onClick = {
                        everyHours = hours
                        setReminderEveryHours(context, hours)
                        if (remindersOn) scheduleReminder(context)
                    },
                    label = { Text("$hours h") },
                    // without it the selected chip would be purple
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(onClick = { sendTestReminder(context) }, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
            Text("Send test reminder")
        }
    }
}

@Composable
private fun GoalSlider(label: String, value: Int, unit: String, min: Int, max: Int, step: Int, onChange: (Int) -> Unit) {
    ReadoutRow(label, "$value $unit")
    Slider(
        value = value.toFloat(),
        onValueChange = { onChange(it.roundToInt()) },
        valueRange = min.toFloat()..max.toFloat(),
        // steps = number of stops between min and max, e.g. 6000, 6500, 7000
        steps = (max - min) / step - 1,
        colors = SliderDefaults.colors(inactiveTrackColor = LightGray)
    )
}
