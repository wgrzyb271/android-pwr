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
    val prefs = days(context)
    prefs.edit()
        .putInt("water_$date", getWater(context, date) + ml)
        .putInt("lastPortionMl", ml)
        .putString("lastPortionDate", date)
        .apply()
}

// only one undo - after it there is no saved portion left
fun undoWater(context: Context) {
    val date = today()
    val prefs = days(context)
    if (prefs.getString("lastPortionDate", null) != date) return

    val ml = prefs.getInt("lastPortionMl", 0)
    prefs.edit()
        .putInt("water_$date", getWater(context, date) - ml)
        .remove("lastPortionMl")
        .remove("lastPortionDate")
        .apply()
}

// true while today has a portion that can still be undone
fun canUndoWater(context: Context): Boolean = days(context).getString("lastPortionDate", null) == today()

fun lastDays(context: Context, count: Int = 7): List<Day> {
    val date = LocalDate.now()
    return List(count.coerceAtLeast(0)) { index ->
        val day = date.minusDays((count - 1 - index).toLong()).toString()
        Day(day, getSteps(context, day), getWater(context, day))
    }
}
