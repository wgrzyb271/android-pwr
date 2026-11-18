package pl.pwr.bmicompose.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pl.pwr.bmicompose.ui.theme.BmiComposeTheme
import kotlin.math.roundToInt

/**
 * Ekran 2: formularz. Stan pól trzymany w rememberSaveable – przetrwa obrót ekranu.
 * Kliknięcie "Oblicz BMI" przekazuje dane dalej przez onCalculate(...).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    onCalculate: (name: String, heightCm: Int, weightKg: Int) -> Unit,
    onBack: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var height by rememberSaveable { mutableFloatStateOf(175f) }
    var weight by rememberSaveable { mutableFloatStateOf(70f) }
    var showError by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Twoje dane") },
                navigationIcon = { TextButton(onClick = onBack) { Text("← Wstecz") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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

            ValueSlider(
                label = "Wzrost",
                value = height,
                unit = "cm",
                range = 120f..220f,
                onChange = { height = it },
                onMinus = { height = (height - 1).coerceAtLeast(120f) },
                onPlus = { height = (height + 1).coerceAtMost(220f) }
            )

            ValueSlider(
                label = "Waga",
                value = weight,
                unit = "kg",
                range = 30f..200f,
                onChange = { weight = it },
                onMinus = { weight = (weight - 1).coerceAtLeast(30f) },
                onPlus = { weight = (weight + 1).coerceAtMost(200f) }
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    // reakcja na przycisk: walidacja + przejście do wyniku
                    if (name.isBlank()) {
                        showError = true
                    } else {
                        onCalculate(name.trim(), height.roundToInt(), weight.roundToInt())
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Oblicz BMI")
            }
        }
    }
}

/** Karta z suwakiem oraz przyciskami − / + do zmiany wartości. */
@Composable
private fun ValueSlider(
    label: String,
    value: Float,
    unit: String,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                FilledTonalButton(onClick = onMinus) { Text("−") }
                Text(
                    "${value.roundToInt()} $unit",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                FilledTonalButton(onClick = onPlus) { Text("+") }
            }
            Slider(value = value, onValueChange = { onChange(it.roundToInt().toFloat()) }, valueRange = range)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FormScreenPreview() {
    BmiComposeTheme { FormScreen(onCalculate = { _, _, _ -> }, onBack = {}) }
}
