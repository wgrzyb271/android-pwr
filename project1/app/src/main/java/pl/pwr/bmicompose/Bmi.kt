package pl.pwr.bmicompose

import androidx.compose.ui.graphics.Color

fun calculateBmi(heightCm: Int, weightKg: Int): Float {
    val heightM = heightCm / 100f
    // standard formula: kg / m^2
    return weightKg / (heightM * heightM)
}

fun bmiCategory(bmi: Float): String = when {
    bmi < 18.5f -> "Underweight"
    bmi < 25f -> "Normal weight"
    bmi < 30f -> "Overweight"
    else -> "Obesity"
}

fun bmiColor(bmi: Float): Color = when {
    bmi < 18.5f -> Color(0xFF2196F3)
    bmi < 25f -> Color(0xFF4CAF50)
    bmi < 30f -> Color(0xFFFF9800)
    else -> Color(0xFFF44336)
}

fun bmiTips(bmi: Float): List<String> = when {
    bmi < 18.5f -> listOf(
        "Eat 5 regular meals a day.",
        "Choose foods rich in protein and healthy fats.",
        "Add strength training to build muscle.",
        "Talk to a dietitian."
    )
    bmi < 25f -> listOf(
        "Keep your current eating habits.",
        "Stay active for at least 150 minutes a week.",
        "Drink about 2 liters of water a day.",
        "Get 7–8 hours of sleep."
    )
    bmi < 30f -> listOf(
        "Cut down on sweets and sugary drinks.",
        "Walk at least 30 minutes every day.",
        "Eat more vegetables and whole grains.",
        "Watch your portion sizes."
    )
    else -> listOf(
        "Talk to a doctor or dietitian.",
        "Make changes gradually, in small steps.",
        "Pick low-impact activities (swimming, cycling).",
        "Keep a food diary."
    )
}
