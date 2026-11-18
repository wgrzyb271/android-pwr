package pl.pwr.bmicompose.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pl.pwr.bmicompose.BmiCategory
import pl.pwr.bmicompose.ui.theme.BmiComposeTheme
import java.util.Locale

/**
 * Ekran 4: porady dopasowane do kategorii BMI otrzymanej z ekranu wyniku.
 * Kliknięcie porady oznacza ją jako wykonaną (stan w mutableStateListOf).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipsScreen(
    name: String,
    bmi: Float,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val category = BmiCategory.from(bmi)
    val done = remember { mutableStateListOf<Int>() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Porady") },
                navigationIcon = { TextButton(onClick = onBack) { Text("← Wstecz") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "$name, Twoje BMI to ${String.format(Locale.US, "%.1f", bmi)} (${category.label.lowercase()}).",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                "Wykonane: ${done.size} / ${category.tips.size}  — dotknij porady, aby ją odhaczyć",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(category.tips) { index, tip ->
                    val isDone = index in done
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { if (isDone) done.remove(index) else done.add(index) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDone) category.color.copy(alpha = 0.2f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(28.dp)
                                    .background(category.color, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(if (isDone) "✓" else "${index + 1}", color = Color.White)
                            }
                            Text(
                                tip,
                                modifier = Modifier.padding(start = 12.dp),
                                textDecoration = if (isDone) TextDecoration.LineThrough else null
                            )
                        }
                    }
                }
            }

            Button(onClick = onHome, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Wróć do ekranu startowego")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TipsScreenPreview() {
    BmiComposeTheme { TipsScreen("Jan", 23.1f, onBack = {}, onHome = {}) }
}
