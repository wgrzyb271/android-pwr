package pl.pwr.krokiwoda

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.work.ExistingPeriodicWorkPolicy
import pl.pwr.krokiwoda.data.getRemindersOn
import pl.pwr.krokiwoda.reminder.scheduleReminder
import pl.pwr.krokiwoda.ui.theme.KrokiWodaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // the app always has a light background, so status bar icons are always dark
        // (without it, in the phone's dark mode the icons were white and disappeared)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        // backup can restore "reminders on" on a new phone, but not the scheduled work
        // KEEP - if the work is already there, its timer isn't restarted
        if (getRemindersOn(this)) scheduleReminder(this, ExistingPeriodicWorkPolicy.KEEP)

        setContent {
            KrokiWodaTheme {
                AppNavigation()
            }
        }
    }
}
