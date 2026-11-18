package pl.pwr.bmicompose.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import pl.pwr.bmicompose.bmiCategory
import pl.pwr.bmicompose.bmiTips

@Composable
fun TipsScreen(
    name: String,
    bmi: Float,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val tips = bmiTips(bmi)
    var done by remember { mutableStateOf(setOf<Int>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("Wstecz") }
            Text("Porady", style = MaterialTheme.typography.headlineSmall)
        }

        Text(
            "$name, Twoje BMI to ${"%.1f".format(bmi)} (${bmiCategory(bmi).lowercase()}).",
            style = MaterialTheme.typography.titleMedium
        )
        Text("Kliknij poradę, żeby ją odhaczyć.")

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            itemsIndexed(tips) { index, tip ->
                val checked = index in done
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            done = if (checked) done - index else done + index
                        }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = {
                            done = if (checked) done - index else done + index
                        }
                    )
                    Text(
                        tip,
                        textDecoration = if (checked) TextDecoration.LineThrough else null
                    )
                }
            }
        }

        Button(onClick = onHome, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("Wróć do ekranu startowego")
        }
    }
}
