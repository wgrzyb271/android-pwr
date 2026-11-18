package pl.pwr.bmicompose.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pl.pwr.bmicompose.ui.theme.BmiComposeTheme

@Composable
fun FormScreen(
    onCalculate: (name: String, heightCm: Int, weightKg: Int) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var height by remember { mutableStateOf(175) }
    var weight by remember { mutableStateOf(70) }
    var showError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("Wstecz") }
            Text("Twoje dane", style = MaterialTheme.typography.headlineSmall)
        }

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                showError = false
            },
            label = { Text("Imię") },
            singleLine = true,
            isError = showError,
            supportingText = { if (showError) Text("Podaj imię") },
            modifier = Modifier.fillMaxWidth()
        )

        NumberPicker("Wzrost", height, "cm", 120, 220) { height = it }
        NumberPicker("Waga", weight, "kg", 30, 200) { weight = it }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                if (name.isBlank()) {
                    showError = true
                } else {
                    onCalculate(name.trim(), height, weight)
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("Oblicz BMI")
        }
    }
}

@Composable
private fun NumberPicker(
    label: String,
    value: Int,
    unit: String,
    min: Int,
    max: Int,
    onChange: (Int) -> Unit
) {
    Text(label, style = MaterialTheme.typography.titleMedium)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(onClick = { onChange((value - 1).coerceAtLeast(min)) }) { Text("-") }
        Text("$value $unit", fontWeight = FontWeight.Bold)
        Button(onClick = { onChange((value + 1).coerceAtMost(max)) }) { Text("+") }
    }
}

@Preview(showBackground = true)
@Composable
private fun FormScreenPreview() {
    BmiComposeTheme { FormScreen(onCalculate = { _, _, _ -> }, onBack = {}) }
}
