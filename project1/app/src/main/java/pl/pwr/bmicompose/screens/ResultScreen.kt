package pl.pwr.bmicompose.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.pwr.bmicompose.BmiCategory
import pl.pwr.bmicompose.calculateBmi
import pl.pwr.bmicompose.ui.theme.BmiComposeTheme
import java.util.Locale

/** Ekran 3: wynik. Otrzymuje dane z formularza (imię, wzrost, waga) jako parametry. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    name: String,
    heightCm: Int,
    weightKg: Int,
    onShowTips: (bmi: Float) -> Unit,
    onBack: () -> Unit
) {
    val bmi = calculateBmi(heightCm, weightKg)
    val category = BmiCategory.from(bmi)

    // prosta animacja wskaźnika na skali
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val markerPos by animateFloatAsState(
        targetValue = if (started) ((bmi - 15f) / 25f).coerceIn(0f, 1f) else 0f,
        animationSpec = tween(900),
        label = "bmiMarker"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Wynik") },
                navigationIcon = { TextButton(onClick = onBack) { Text("← Wstecz") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Cześć, $name!", style = MaterialTheme.typography.headlineSmall)
            Text("Wzrost: $heightCm cm   •   Waga: $weightKg kg", style = MaterialTheme.typography.bodyLarge)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = category.color.copy(alpha = 0.15f))
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Twoje BMI", style = MaterialTheme.typography.titleMedium)
                    Text(
                        String.format(Locale.US, "%.1f", bmi),
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Bold,
                        color = category.color
                    )
                    Text(category.label, style = MaterialTheme.typography.titleLarge, color = category.color)
                }
            }

            BmiScale(markerPos)

            Button(onClick = { onShowTips(bmi) }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Pokaż porady")
            }
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Popraw dane")
            }
        }
    }
}

/** Kolorowa skala BMI (15–40) narysowana na Canvas z markerem wyniku. */
@Composable
private fun BmiScale(position: Float) {
    val markerColor = MaterialTheme.colorScheme.onSurface
    Column(Modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(36.dp)) {
            // granice kategorii przeliczone na zakres 15–40
            val parts = listOf(
                (18.5f - 15f) / 25f to BmiCategory.UNDERWEIGHT.color,
                (25f - 18.5f) / 25f to BmiCategory.NORMAL.color,
                (30f - 25f) / 25f to BmiCategory.OVERWEIGHT.color,
                (40f - 30f) / 25f to BmiCategory.OBESITY.color,
            )
            var x = 0f
            val barTop = 12.dp.toPx()
            val barH = 14.dp.toPx()
            parts.forEach { (fraction, color) ->
                val w = fraction * size.width
                drawRoundRect(color, Offset(x, barTop), Size(w, barH), CornerRadius(4f))
                x += w
            }
            val mx = position * size.width
            drawLine(markerColor, Offset(mx, 0f), Offset(mx, size.height), strokeWidth = 4.dp.toPx())
            drawCircle(markerColor, 6.dp.toPx(), Offset(mx, 4.dp.toPx()))
        }
        // podpisy ustawione dokładnie pod granicami kategorii
        BoxWithConstraints(Modifier.fillMaxWidth().height(20.dp)) {
            val labelWidth = 36.dp
            listOf(15f, 18.5f, 25f, 30f, 40f).forEach { v ->
                val fraction = (v - 15f) / 25f
                val x = (maxWidth * fraction - labelWidth / 2).coerceIn(0.dp, maxWidth - labelWidth)
                Text(
                    if (v % 1f == 0f) v.toInt().toString() else v.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(labelWidth).offset(x = x)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ResultScreenPreview() {
    BmiComposeTheme { ResultScreen("Jan", 180, 75, onShowTips = {}, onBack = {}) }
}
