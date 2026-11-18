package pl.pwr.bmicompose.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.pwr.bmicompose.bmiCategory
import pl.pwr.bmicompose.bmiColor
import pl.pwr.bmicompose.calculateBmi

@Composable
fun ResultScreen(
    name: String,
    heightCm: Int,
    weightKg: Int,
    onShowTips: (bmi: Float) -> Unit,
    onBack: () -> Unit
) {
    val bmi = calculateBmi(heightCm, weightKg)
    val category = bmiCategory(bmi)
    val color = bmiColor(bmi)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("Wstecz") }
            Text("Wynik", style = MaterialTheme.typography.headlineSmall)
        }

        Text("Cześć, $name!", style = MaterialTheme.typography.headlineSmall)
        Text("Wzrost: $heightCm cm, waga: $weightKg kg")
        Text("Twoje BMI")
        Text(
            "%.1f".format(bmi),
            fontSize = 54.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(category, style = MaterialTheme.typography.titleLarge, color = color)

        Button(
            onClick = { onShowTips(bmi) },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("Pokaż porady")
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Popraw dane")
        }
    }
}
