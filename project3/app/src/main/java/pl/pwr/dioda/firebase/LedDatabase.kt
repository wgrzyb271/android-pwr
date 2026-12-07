package pl.pwr.dioda.firebase

import android.os.Build
import androidx.compose.runtime.*
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database

data class Led(val on: Boolean, val by: String, val at: Long)

@Composable
fun rememberLed(): Led? = toLed(rememberSnapshot("led"))

@Composable
fun rememberConnected(): Boolean? =
    rememberSnapshot(".info/connected")?.getValue(Boolean::class.java)

@Composable
fun rememberHistory(): List<Led> {
    val snapshot = rememberSnapshot("history", limit = 20) ?: return emptyList()
    // firebase sends the oldest entry first
    return snapshot.children.mapNotNull { toLed(it) }.reversed()
}

@Composable
private fun rememberSnapshot(path: String, limit: Int? = null): DataSnapshot? {
    var data by remember(path, limit) { mutableStateOf<DataSnapshot?>(null) }
    DisposableEffect(path, limit) {
        val ref = Firebase.database.getReference(path)
        val query = if (limit == null) ref else ref.limitToLast(limit)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                data = snapshot
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        query.addValueEventListener(listener)
        onDispose { query.removeEventListener(listener) }
    }
    return data
}

fun getDatabaseUrl(): String = Firebase.database.reference.toString()

fun setLed(on: Boolean) {
    val entry = mapOf("on" to on, "by" to Build.MODEL, "at" to ServerValue.TIMESTAMP)
    val database = Firebase.database
    database.getReference("led").setValue(entry)
    database.getReference("history").push().setValue(entry)
}

private fun toLed(snapshot: DataSnapshot?): Led? {
    if (snapshot == null || !snapshot.exists()) return null
    return Led(
        on = snapshot.child("on").getValue(Boolean::class.java) ?: false,
        by = snapshot.child("by").getValue(String::class.java) ?: "",
        at = snapshot.child("at").getValue(Long::class.java) ?: 0L
    )
}
