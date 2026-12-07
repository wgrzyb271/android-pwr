package pl.pwr.krokiwoda.reminder

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import pl.pwr.krokiwoda.MainActivity
import pl.pwr.krokiwoda.R
import pl.pwr.krokiwoda.data.getReminderEveryHours
import pl.pwr.krokiwoda.data.getWater
import pl.pwr.krokiwoda.data.getWaterGoalMl
import pl.pwr.krokiwoda.data.today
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

// since Android 13 the user has to allow notifications, and can take it away later in the phone settings
fun canNotify(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

private fun showReminder(context: Context, leftMl: Int) {
    // no permission - the reminder is just skipped
    if (!canNotify(context)) return

    val manager = context.getSystemService(NotificationManager::class.java)
    // does nothing if the channel already exists
    manager.createNotificationChannel(
        NotificationChannel("reminders", "Reminders", NotificationManager.IMPORTANCE_DEFAULT)
    )

    val notification = Notification.Builder(context, "reminders")
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle("Time to drink water")
        .setContentText("$leftMl ml left today")
        .setContentIntent(openAppIntent(context))
        .setAutoCancel(true)
        .build()
    // always id 1, so a new reminder replaces the old one
    manager.notify(1, notification)
}

private fun openAppIntent(context: Context): PendingIntent {
    // reuse the open app instead of starting a second copy on top of it
    val intent = Intent(context, MainActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
}

// the system may delay periodic work to save battery, so the times are only approximate
// UPDATE changes the interval of the existing work instead of adding a second one,
// KEEP leaves the existing work alone (used at app start)
fun scheduleReminder(context: Context, policy: ExistingPeriodicWorkPolicy = ExistingPeriodicWorkPolicy.UPDATE) {
    val hours = getReminderEveryHours(context).toLong()
    // first reminder after one interval, not right after switching on
    val request = PeriodicWorkRequestBuilder<WaterReminderWorker>(hours, TimeUnit.HOURS)
        .setInitialDelay(hours, TimeUnit.HOURS)
        .build()
    WorkManager.getInstance(context).enqueueUniquePeriodicWork("water_reminder", policy, request)
}

fun cancelReminder(context: Context) {
    WorkManager.getInstance(context).cancelUniqueWork("water_reminder")
}

// runs the worker once right away - periodic work can't repeat more often than every 15 minutes
fun sendTestReminder(context: Context) {
    WorkManager.getInstance(context).enqueue(OneTimeWorkRequestBuilder<WaterReminderWorker>().build())
}
