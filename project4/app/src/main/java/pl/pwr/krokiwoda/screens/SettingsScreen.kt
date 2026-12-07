package pl.pwr.krokiwoda.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import pl.pwr.krokiwoda.data.getReminderEveryHours
import pl.pwr.krokiwoda.data.getRemindersOn
import pl.pwr.krokiwoda.data.getStepGoal
import pl.pwr.krokiwoda.data.getWaterGoalMl
import pl.pwr.krokiwoda.data.setReminderEveryHours
import pl.pwr.krokiwoda.data.setRemindersOn
import pl.pwr.krokiwoda.data.setStepGoal
import pl.pwr.krokiwoda.data.setWaterGoalMl
import pl.pwr.krokiwoda.reminder.canNotify
import pl.pwr.krokiwoda.reminder.cancelReminder
import pl.pwr.krokiwoda.reminder.scheduleReminder
import pl.pwr.krokiwoda.reminder.sendTestReminder
import pl.pwr.krokiwoda.ui.theme.Background
import pl.pwr.krokiwoda.ui.theme.Gray
import pl.pwr.krokiwoda.ui.theme.LightGray
import pl.pwr.krokiwoda.ui.theme.Orange
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    ScreenLayout(
        title = "Settings",
        subtitle = "goals and reminders",
        onBack = onBack
    ) {
        GoalSettings()
        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))
        ReminderSettings()
    }
}

@Composable
private fun GoalSettings() {
    val context = LocalContext.current
    var stepGoal by remember { mutableStateOf(getStepGoal(context)) }
    var waterGoal by remember { mutableStateOf(getWaterGoalMl(context)) }

    GoalSlider("Step goal", stepGoal, "steps", 1000, 20000, 500) {
        stepGoal = it
        setStepGoal(context, it)
    }
    GoalSlider("Water goal", waterGoal, "ml", 500, 4000, 250) {
        waterGoal = it
        setWaterGoalMl(context, it)
    }
}

@Composable
private fun GoalSlider(
    label: String,
    value: Int,
    unit: String,
    min: Int,
    max: Int,
    step: Int,
    onChange: (Int) -> Unit
) {
    ReadoutRow(label, "$value $unit")
    Slider(
        value = value.toFloat(),
        // the slider itself stops only at whole steps, e.g. 6000, 6500
        // (steps = number of stops between min and max)
        onValueChange = { onChange(it.roundToInt()) },
        valueRange = min.toFloat()..max.toFloat(),
        steps = (max - min) / step - 1,
        colors = SliderDefaults.colors(inactiveTrackColor = LightGray)
    )
}

@Composable
private fun ReminderSettings() {
    val context = LocalContext.current
    var remindersOn by remember { mutableStateOf(getRemindersOn(context)) }
    var everyHours by remember { mutableStateOf(getReminderEveryHours(context)) }
    var denied by remember { mutableStateOf(false) }
    var allowed by remember { mutableStateOf(canNotify(context)) }

    // the permission can be changed in the phone settings while the app is in the background
    LifecycleResumeEffect(context) {
        allowed = canNotify(context)
        onPauseOrDispose {}
    }

    fun switchReminders(on: Boolean) {
        remindersOn = on
        setRemindersOn(context, on)
        if (on) scheduleReminder(context) else cancelReminder(context)
    }

    // if the permission is already granted, the answer comes back without a dialog
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        denied = !granted
        allowed = granted
        if (granted) switchReminders(true)
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Reminders", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        Switch(
            checked = remindersOn,
            onCheckedChange = { on ->
                if (on && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    switchReminders(on)
                }
            },
            // the default "off" colors are so pale the switch is hard to see
            colors = SwitchDefaults.colors(
                uncheckedThumbColor = Gray,
                uncheckedTrackColor = Background,
                uncheckedBorderColor = Gray
            )
        )
    }
    // the switch stays as the user set it, only the warning shows
    if (!allowed && (denied || remindersOn)) {
        Text("Allow notifications in the phone settings to get reminders.", color = Orange)
    }

    Spacer(Modifier.height(8.dp))
    HoursChoice(everyHours) { hours ->
        everyHours = hours
        setReminderEveryHours(context, hours)
        if (remindersOn) scheduleReminder(context)
    }

    Spacer(Modifier.height(16.dp))
    Button(
        onClick = { sendTestReminder(context) },
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Send test reminder")
    }
    HintText("Nothing is sent when today's water goal is already reached or notifications are not allowed.")
}

@Composable
private fun HoursChoice(selected: Int, onSelect: (Int) -> Unit) {
    Text("Every $selected ${if (selected == 1) "hour" else "hours"}", style = MaterialTheme.typography.bodyLarge)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (hours in 1..4) {
            FilterChip(
                selected = hours == selected,
                onClick = { onSelect(hours) },
                label = { Text("$hours h") },
                // the theme has no color for selected chips, so the default one would be purple
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}
