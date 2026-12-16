package pl.pwr.krokiwoda.data

import android.content.Context
import java.time.LocalDate

data class Day(val date: String, val steps: Int, val waterMl: Int)

private fun days(context: Context) = context.getSharedPreferences("days", Context.MODE_PRIVATE)

fun today(): String = LocalDate.now().toString()

fun getSteps(context: Context, date: String): Int = days(context).getInt("steps_$date", 0)

fun saveSteps(context: Context, date: String, steps: Int) {
    days(context).edit().putInt("steps_$date", steps).apply()
}

fun getWater(context: Context, date: String): Int = days(context).getInt("water_$date", 0)

// the last portion is saved, so "Undo" knows how much to take back
fun addWater(context: Context, ml: Int) {
    val date = today()
    days(context).edit()
        .putInt("water_$date", getWater(context, date) + ml)
        .putInt("lastPortionMl", ml)
        .putString("lastPortionDate", date)
        .apply()
}

// only one undo - after it there is no saved portion left (the button is disabled)
fun undoWater(context: Context) {
    val date = today()
    val prefs = days(context)
    val ml = prefs.getInt("lastPortionMl", 0)
    prefs.edit()
        .putInt("water_$date", getWater(context, date) - ml)
        .remove("lastPortionMl")
        .remove("lastPortionDate")
        .apply()
}

// true while today has a portion that can still be undone
fun canUndoWater(context: Context): Boolean = days(context).getString("lastPortionDate", null) == today()

// 7 days, the oldest first and today last
fun lastDays(context: Context): List<Day> {
    return (6L downTo 0L).map { daysAgo ->
        val day = LocalDate.now().minusDays(daysAgo).toString()
        Day(day, getSteps(context, day), getWater(context, day))
    }
}
