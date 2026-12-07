package pl.pwr.krokiwoda.reminder

import android.app.*
import android.content.Context
import android.content.Intent
import androidx.work.*
import pl.pwr.krokiwoda.MainActivity
import pl.pwr.krokiwoda.R
import pl.pwr.krokiwoda.data.*
import java.util.concurrent.TimeUnit

// WorkManager runs this in the background, also when the app is closed
class WaterReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val leftMl = getWaterGoalMl(applicationContext) - getWater(applicationContext, today())
        // no reminder when today's goal is already reached
        if (leftMl > 0) showReminder(applicationContext, leftMl)
        return Result.success()
    }
}

// without the notification permission the system simply doesn't show it
private fun showReminder(context: Context, leftMl: Int) {
    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(
        NotificationChannel("reminders", "Reminders", NotificationManager.IMPORTANCE_DEFAULT)
    )
    val intent = Intent(context, MainActivity::class.java)
    val openApp = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)

    val notification = Notification.Builder(context, "reminders")
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle("Time to drink water")
        .setContentText("$leftMl ml left today")
        .setContentIntent(openApp)
        .setAutoCancel(true)
        .build()
    // always id 1, so a new reminder replaces the old one
    manager.notify(1, notification)
}

// UPDATE replaces the existing work, so changing the interval doesn't add a second one
fun scheduleReminder(context: Context) {
    val hours = getReminderEveryHours(context).toLong()
    val request = PeriodicWorkRequestBuilder<WaterReminderWorker>(hours, TimeUnit.HOURS)
        .setInitialDelay(hours, TimeUnit.HOURS)
        .build()
    WorkManager.getInstance(context)
        .enqueueUniquePeriodicWork("water_reminder", ExistingPeriodicWorkPolicy.UPDATE, request)
}

fun cancelReminder(context: Context) {
    WorkManager.getInstance(context).cancelUniqueWork("water_reminder")
}

// runs the worker once right away, because periodic work can't repeat faster than every 15 min
fun sendTestReminder(context: Context) {
    WorkManager.getInstance(context).enqueue(OneTimeWorkRequestBuilder<WaterReminderWorker>().build())
}
