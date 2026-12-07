package pl.pwr.krokiwoda.data

import android.content.Context

private fun settings(context: Context) = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

fun getStepGoal(context: Context): Int = settings(context).getInt("stepGoal", 6000)

fun setStepGoal(context: Context, value: Int) {
    settings(context).edit().putInt("stepGoal", value).apply()
}

fun getWaterGoalMl(context: Context): Int = settings(context).getInt("waterGoalMl", 2000)

fun setWaterGoalMl(context: Context, value: Int) {
    settings(context).edit().putInt("waterGoalMl", value).apply()
}

fun getRemindersOn(context: Context): Boolean = settings(context).getBoolean("remindersOn", false)

fun setRemindersOn(context: Context, value: Boolean) {
    settings(context).edit().putBoolean("remindersOn", value).apply()
}

fun getReminderEveryHours(context: Context): Int = settings(context).getInt("reminderEveryHours", 2)

fun setReminderEveryHours(context: Context, value: Int) {
    settings(context).edit().putInt("reminderEveryHours", value).apply()
}
