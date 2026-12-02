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
import androidx.compose.material3.Slider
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
import kotlin.math.roundToInt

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
            TextButton(onClick = onBack) { Text("Back") }
            Text("Your details", style = MaterialTheme.typography.headlineSmall)
        }

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                showError = false
            },
            label = { Text("Name") },
            singleLine = true,
            isError = showError,
            supportingText = { if (showError) Text("Enter your name") },
            modifier = Modifier.fillMaxWidth()
        )

        NumberPicker("Height", height, "cm", 120, 220) { height = it }
        NumberPicker("Weight", weight, "kg", 30, 200) { weight = it }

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
            Text("Calculate BMI")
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
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Text("$value $unit", fontWeight = FontWeight.Bold)
    }
    Slider(
        value = value.toFloat(),
        onValueChange = { onChange(it.roundToInt()) },
        valueRange = min.toFloat()..max.toFloat()
    )
}

@Preview(showBackground = true)
@Composable
private fun FormScreenPreview() {
    BmiComposeTheme { FormScreen(onCalculate = { _, _, _ -> }, onBack = {}) }
}
