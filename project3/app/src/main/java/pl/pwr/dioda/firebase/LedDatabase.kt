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

// stan diody: wlaczona/wylaczona, kto przelaczyl (model telefonu) i kiedy (ms od 1970, czas serwera)
data class Led(val on: Boolean, val by: String, val at: Long)

// Zwraca aktualny stan /led albo null, dopoki baza nic nie przyslala.
@Composable
fun rememberLed(): Led? {
    var led by remember { mutableStateOf<Led?>(null) }

    DisposableEffect(Unit) {
        val ref = Firebase.database.getReference("led")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                led = toLed(snapshot)
            }

            // odmowa dostepu wg regul bazy - zostaje ostatni znany stan
            override fun onCancelled(error: DatabaseError) {}
        }
        ref.addValueEventListener(listener)

        // bez tego listener dzialalby dalej po wyjsciu z ekranu
        onDispose {
            ref.removeEventListener(listener)
        }
    }

    return led
}

// true/false z /.info/connected - specjalna sciezka klienta Firebase, nie lezy w bazie.
// null, dopoki klient nie sprawdzil polaczenia.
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

// Ostatnie 20 przelaczen z /history, najnowsze na gorze.
@Composable
fun rememberHistory(): List<Led> {
    var history by remember { mutableStateOf(emptyList<Led>()) }

    DisposableEffect(Unit) {
        // klucze z push() rosna z czasem, wiec limitToLast bierze najnowsze wpisy
        val query = Firebase.database.getReference("history").limitToLast(20)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // baza zwraca od najstarszego, a na ekranie najnowsze ma byc u gory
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

// Zapisuje nowy stan do /led i dopisuje ten sam wpis do /history.
fun setLed(on: Boolean) {
    val entry = mapOf(
        "on" to on,
        "by" to Build.MODEL,
        // czas z serwera, bo zegary dwoch telefonow moga sie roznic
        "at" to ServerValue.TIMESTAMP
    )
    val database = Firebase.database
    database.getReference("led").setValue(entry)
    // push() tworzy nowy klucz, wiec wpisy w historii sie nie nadpisuja
    database.getReference("history").push().setValue(entry)
}

// null, gdy w bazie nie ma jeszcze takiego wpisu
private fun toLed(snapshot: DataSnapshot): Led? {
    if (!snapshot.exists()) return null
    return Led(
        on = snapshot.child("on").getValue(Boolean::class.java) ?: false,
        by = snapshot.child("by").getValue(String::class.java) ?: "",
        at = snapshot.child("at").getValue(Long::class.java) ?: 0L
    )
}
