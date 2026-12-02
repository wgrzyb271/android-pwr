package pl.pwr.dioda.firebase

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database

// led state: on/off, who toggled it (phone model) and when (ms since 1970, server time)
data class Led(val on: Boolean, val by: String, val at: Long)

// returns the current /led state, or null until the database has sent anything
@Composable
fun rememberLed(): Led? {
    var led by remember { mutableStateOf<Led?>(null) }

    DisposableEffect(Unit) {
        val ref = Firebase.database.getReference("led")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                led = toLed(snapshot)
            }

            // access denied by the database rules - the last known state stays
            override fun onCancelled(error: DatabaseError) {}
        }
        ref.addValueEventListener(listener)

        // without it the listener would keep running after leaving the screen
        onDispose {
            ref.removeEventListener(listener)
        }
    }

    return led
}

// true/false from /.info/connected - a special Firebase client path, not stored in the database.
// null until the client has checked the connection.
@Composable
fun rememberConnected(): Boolean? {
    var connected by remember { mutableStateOf<Boolean?>(null) }

    DisposableEffect(Unit) {
        val ref = Firebase.database.getReference(".info/connected")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                connected = snapshot.getValue(Boolean::class.java)
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        ref.addValueEventListener(listener)

        onDispose {
            ref.removeEventListener(listener)
        }
    }

    return connected
}

// last 20 toggles from /history, newest on top
@Composable
fun rememberHistory(): List<Led> {
    var history by remember { mutableStateOf(emptyList<Led>()) }

    DisposableEffect(Unit) {
        // push() keys grow with time, so limitToLast takes the newest entries
        val query = Firebase.database.getReference("history").limitToLast(20)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // the database returns oldest first, but the screen shows newest on top
                history = snapshot.children.mapNotNull { toLed(it) }.reversed()
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        query.addValueEventListener(listener)

        onDispose {
            query.removeEventListener(listener)
        }
    }

    return history
}

// writes the new state to /led and appends the same entry to /history
fun setLed(on: Boolean) {
    val entry = mapOf(
        "on" to on,
        "by" to Build.MODEL,
        // server time, because the clocks of two phones can differ
        "at" to ServerValue.TIMESTAMP
    )
    val database = Firebase.database
    database.getReference("led").setValue(entry)
    // push() creates a new key, so history entries don't overwrite each other
    database.getReference("history").push().setValue(entry)
}

// null when the database has no such entry yet
private fun toLed(snapshot: DataSnapshot): Led? {
    if (!snapshot.exists()) return null
    return Led(
        on = snapshot.child("on").getValue(Boolean::class.java) ?: false,
        by = snapshot.child("by").getValue(String::class.java) ?: "",
        at = snapshot.child("at").getValue(Long::class.java) ?: 0L
    )
}
